package com.avishek.retry;

import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int maxRetries = 2;
    private static final ConcurrentHashMap<String, AtomicInteger> retryCounts =
            new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult iTestResult) {
        Object[] parameters = iTestResult.getParameters();
        String scenarioKey;
        if (parameters.length >= 1
                && parameters[0] instanceof PickleWrapper) {

            PickleWrapper pickle = (PickleWrapper) parameters[0];
            scenarioKey = pickle.getPickle().getUri()
                    + "::"
                    + pickle.getPickle().getScenarioLine();

        } else {
            scenarioKey = iTestResult.getMethod().getQualifiedName()
                    + "::"
                    + iTestResult.getName();
        }

        AtomicInteger attempts = retryCounts.computeIfAbsent(
                scenarioKey,
                key -> new AtomicInteger(0)
        );

        int retryAttempt = attempts.incrementAndGet();

        if (retryAttempt <= maxRetries) {
            System.out.println(
                    "Retrying scenario: " + scenarioKey
                            + " | Retry attempt: " + retryAttempt
            );
            return true;
        }

        retryCounts.remove(scenarioKey, attempts);

        System.out.println(
                "Retry limit reached for scenario: " + scenarioKey
        );
        return false;
    }
}
