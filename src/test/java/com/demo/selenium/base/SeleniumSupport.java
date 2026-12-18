package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class SeleniumSupport {
    protected static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080");
    private static Tomcat embeddedTomcat;
    private static boolean shutdownHookRegistered = false;

    protected WebDriver driver;
    protected ExtentTest extentTest;

    @RegisterExtension
    AfterTestExecutionCallback reportAndScreenshotExtension = new AfterTestExecutionCallback() {
        @Override
        public void afterTestExecution(ExtensionContext context) {
            if (extentTest == null || driver == null) {
                return;
            }
            boolean failed = context.getExecutionException().isPresent();
            String status = failed ? "FAIL" : "PASS";
            String testMethod = context.getRequiredTestMethod().getName();
            String screenshotPath = captureScreenshot(testMethod + "_" + status);

            if (failed) {
                Throwable err = context.getExecutionException().get();
                if (screenshotPath != null) {
                    extentTest.fail(err, MediaEntityBuilder.createScreenCaptureFromPath("../" + screenshotPath).build());
                } else {
                    extentTest.fail(err);
                }
            } else {
                if (screenshotPath != null) {
                    extentTest.pass("Test passed", MediaEntityBuilder.createScreenCaptureFromPath("../" + screenshotPath).build());
                } else {
                    extentTest.pass("Test passed");
                }
            }
            ExtentReportManager.flushReport();
        }
    };

    @BeforeAll
    static synchronized void ensureAppServerStarted() throws Exception {
        if (!isServerReachable(BASE_URL + "/login")) {
            int port = URI.create(BASE_URL).getPort();
            if (port <= 0) {
                port = 8080;
            }
            embeddedTomcat = AppServer.createAndStart(port);
            if (!shutdownHookRegistered) {
                shutdownHookRegistered = true;
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    if (embeddedTomcat != null) {
                        try {
                            embeddedTomcat.stop();
                            embeddedTomcat.destroy();
                        } catch (Exception ignored) {
                        }
                    }
                    ExtentReportManager.flushReport();
                }));
            }
        }
    }

    @BeforeEach
    void setUpBrowser(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", System.getenv().getOrDefault("CI", "false"))
        );
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,900");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        extentTest = ExtentReportManager.getInstance().createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected String captureScreenshot(String namePrefix) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String fileName = namePrefix + "_" + System.currentTimeMillis() + ".png";
            Path target = dir.resolve(fileName);
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean isServerReachable(String targetUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(targetUrl).toURL().openConnection();
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            return code >= 200 && code < 500;
        } catch (IOException e) {
            return false;
        }
    }
}
