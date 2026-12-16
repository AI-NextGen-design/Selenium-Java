package com.avishek.evidence;

import org.jcodec.api.awt.AWTSequenceEncoder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.Command;
import org.openqa.selenium.devtools.Event;
import org.openqa.selenium.devtools.HasDevTools;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Selenium has no built-in video. This records the page through the Chrome DevTools screencast
 * (Chrome/Edge, headless or headed, no ffmpeg or screen access needed) and encodes an MP4.
 * One recorder per thread. Never throws: evidence capture must not fail a test.
 */
public final class VideoRecorder {
    private static final ThreadLocal<VideoRecorder> CURRENT = new ThreadLocal<>();
    private static final int FPS = 4;

    private final WebDriver driver;
    private final DevTools devTools;
    private final Path file;
    private final AtomicReference<byte[]> latestFrame = new AtomicReference<>();
    private final Queue<Integer> pendingAcks = new ConcurrentLinkedQueue<>();
    private volatile boolean running = true;
    private Thread worker;
    private AWTSequenceEncoder encoder;
    private int width;
    private int height;

    private VideoRecorder(WebDriver driver, DevTools devTools, Path file) {
        this.driver = driver;
        this.devTools = devTools;
        this.file = file;
    }

    /** Starts recording for the current thread. Silently does nothing for browsers without CDP. */
    public static void start(WebDriver driver) {
        try {
            if (!(driver instanceof HasDevTools hasDevTools)) {
                return;
            }
            Path dir = Files.createDirectories(Path.of("target", "videos"));
            Path file = Files.createTempFile(dir, "scenario-", ".mp4");
            DevTools devTools = hasDevTools.getDevTools();
            devTools.createSessionIfThereIsNotOne();
            VideoRecorder recorder = new VideoRecorder(driver, devTools, file);
            recorder.begin();
            CURRENT.set(recorder);
        } catch (Throwable t) {
            System.err.println("Video recording not started: " + t.getMessage());
        }
    }

    /**
     * Stops recording. When keep is true the video is saved as targetDir/name.mp4 and returned,
     * otherwise it is deleted and null is returned.
     */
    public static Path stop(boolean keep, Path targetDir, String name) {
        VideoRecorder recorder = CURRENT.get();
        CURRENT.remove();
        if (recorder == null) {
            return null;
        }
        try {
            recorder.finish();
            if (!keep || recorder.encoder == null) {
                Files.deleteIfExists(recorder.file);
                return null;
            }
            Files.createDirectories(targetDir);
            return Files.move(recorder.file, targetDir.resolve(name + ".mp4"));
        } catch (Throwable t) {
            System.err.println("Video recording failed: " + t.getMessage());
            return null;
        }
    }

    private void begin() {
        devTools.addListener(new Event<Map<String, Object>>("Page.screencastFrame",
                input -> input.read(Map.class)), params -> {
            latestFrame.set(Base64.getDecoder().decode((String) params.get("data")));
            pendingAcks.add(((Number) params.get("sessionId")).intValue());
        });
        devTools.send(new Command<Void>("Page.startScreencast", Map.of(
                "format", "jpeg", "quality", 60, "maxWidth", 1280, "maxHeight", 720, "everyNthFrame", 1)));
        worker = new Thread(this::encodeLoop, "video-recorder");
        worker.setDaemon(true);
        worker.start();
    }

    // Acks must be sent off the websocket thread; frames are only emitted on visual change,
    // so the latest frame is repeated at a constant FPS to keep the video's timing real.
    private void encodeLoop() {
        long interval = 1000L / FPS;
        try {
            while (running) {
                long started = System.currentTimeMillis();
                ackFrames();
                byte[] jpeg = latestFrame.get();
                if (jpeg != null) {
                    encode(jpeg);
                }
                long sleep = interval - (System.currentTimeMillis() - started);
                if (sleep > 0) {
                    Thread.sleep(sleep);
                }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Throwable t) {
            System.err.println("Video encoding stopped: " + t.getMessage());
        }
    }

    private void ackFrames() {
        Integer id;
        while ((id = pendingAcks.poll()) != null) {
            try {
                devTools.send(new Command<Void>("Page.screencastFrameAck", Map.of("sessionId", id)));
            } catch (Exception ignored) {
                // session may be closing
            }
        }
    }

    private void encode(byte[] jpeg) throws Exception {
        BufferedImage frame = ImageIO.read(new ByteArrayInputStream(jpeg));
        if (frame == null) {
            return;
        }
        if (encoder == null) {
            width = frame.getWidth() & ~1;   // H.264 needs even dimensions
            height = frame.getHeight() & ~1;
            encoder = AWTSequenceEncoder.createSequenceEncoder(file.toFile(), FPS);
        }
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = canvas.createGraphics();
        g.drawImage(frame, 0, 0, width, height, null);
        g.dispose();
        encoder.encodeImage(canvas);
    }

    private void finish() throws Exception {
        running = false;
        try {
            devTools.send(new Command<Void>("Page.stopScreencast", Map.of()));
        } catch (Exception ignored) {
            // browser may already be gone
        }
        if (worker != null) {
            worker.join(10_000);
        }
        if (encoder != null) {
            encoder.finish();
        }
    }
}
