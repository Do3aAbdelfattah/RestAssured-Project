package ExtentReportPackage;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager
{
    private static ExtentReports extentReports;
    private static ExtentSparkReporter htmlReporter;

    // Private constructor to prevent instantiation
    private ExtentManager() {}

    // Method to get the single instance of ExtentReports
    public static synchronized ExtentReports getInstance() {
        if (extentReports == null)
        {
            // Initialize the ExtentHtmlReporter with a specific file path
            htmlReporter = new ExtentSparkReporter("extent-report.html");
            htmlReporter.config().setDocumentTitle("Extent Report");
            htmlReporter.config().setReportName("SSO Test Report");

            // Initialize the ExtentReports instance
            extentReports = new ExtentReports();
            extentReports.attachReporter(htmlReporter);

            // Optional: Set system info or configuration here
            extentReports.setSystemInfo("Environment", "SSO-LIMRA-UAT");
            extentReports.setSystemInfo("Tester", "Doaa Abdelfattah");
        }
        return extentReports;
    }

    // Method to close the ExtentReports instance
    public static void closeInstance() {
        if (extentReports != null)
        {
            extentReports.flush();
        }
    }
}
