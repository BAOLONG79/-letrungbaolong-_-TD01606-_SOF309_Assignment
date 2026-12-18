package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

public final class ExtentReportManager {
    private static ExtentReports extent;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            File reportDir = new File("reports");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(new File(reportDir, "selenium-extent-report.html"));
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Pet Spa Mini — Selenium E2E Report");
            spark.config().setReportName("SOF309 Automated UI Test Report");
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Pet Spa Mini (SOF309)");
            extent.setSystemInfo("Browser", "Google Chrome");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }
}
