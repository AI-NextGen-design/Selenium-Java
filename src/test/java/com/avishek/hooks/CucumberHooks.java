package com.avishek.hooks;

import com.avishek.context.TestContext;
import com.avishek.drivers.DriverManager;
import com.avishek.evidence.VideoRecorder;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.chromium.HasCdp;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

public class CucumberHooks {

    private final TestContext testContext;

    public CucumberHooks(TestContext testContext) {
        this.testContext = testContext;
    }

    // Playwright used setFullPage(true). Chromium: CDP capture of the whole document; Firefox: native; others: viewport
    @SuppressWarnings("unchecked")
    private static byte[] fullPageScreenshot(WebDriver driver) {
        try {
            if (driver instanceof HasCdp cdp) {
                Map<String, Object> size = (Map<String, Object>) cdp.executeCdpCommand("Page.getLayoutMetrics", Map.of())
                        .get("cssContentSize");
                Map<String, Object> clip = Map.of("x", 0, "y", 0, "scale", 1,
                        "width", ((Number) size.get("width")).doubleValue(),
                        "height", ((Number) size.get("height")).doubleValue());
                Map<String, Object> shot = cdp.executeCdpCommand("Page.captureScreenshot",
                        Map.of("format", "png", "captureBeyondViewport", true, "clip", clip));
                return Base64.getDecoder().decode((String) shot.get("data"));
            }
            if (driver instanceof FirefoxDriver firefox) {
                return firefox.getFullPageScreenshotAs(OutputType.BYTES);
            }
        } catch (Exception e) {
            System.err.println("Full-page screenshot failed, using viewport: " + e.getMessage());
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Before
    public void setup() {
        DriverManager.initialize();
        testContext.initializeDriver();
        VideoRecorder.start(DriverManager.getDriver());
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverManager.getDriver();
        String name = scenario.getName().replaceAll("[^a-zA-Z0-9.-]", "_") + "_" + UUID.randomUUID();
        try {
            if (scenario.isFailed() && driver != null) {
                byte[] png = fullPageScreenshot(driver);
                Path dir = Files.createDirectories(Paths.get("target/screenshots"));
                Files.write(dir.resolve(name + ".png"), png);
                scenario.attach(png, "image/png", "Failure Screenshot");
                scenario.attach(driver.getPageSource().getBytes(StandardCharsets.UTF_8), "text/html", "Page source");
            }
        } catch (Exception e) {
            System.err.println("Failure evidence capture error: " + e.getMessage());
        } finally {
            // Stop recording while the browser is still alive; keep the video only for failures
            Path video = VideoRecorder.stop(scenario.isFailed(), Paths.get("target/failure-videos"), name);
            try {
                if (video != null) {
                    scenario.attach(Files.readAllBytes(video), "video/mp4", "Failure Execution Video");
                }
            } catch (Exception e) {
                System.err.println("Video attachment error: " + e.getMessage());
            }
            DriverManager.quit();
        }
    }
}
