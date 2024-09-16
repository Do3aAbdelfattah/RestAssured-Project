package ExtentReportPackage;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentReportListener implements ITestListener
{
    private static final ExtentReports extentReports = ExtentManager.getInstance();
    private static ThreadLocal<ExtentTest> testReporter = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extentReports.createTest(result.getMethod().getMethodName())
                                        .assignCategory(result.getMethod().getGroups());
        testReporter.set(test);
        //System.out.println("Starting test: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = testReporter.get();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
            //System.out.println("Test passed: " + result.getMethod().getMethodName());
        } else {
            System.err.println("No ExtentTest instance found for: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = testReporter.get();
        if (test != null) {
            test.log(Status.FAIL, "Test failed: " + result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = testReporter.get();
        if (test != null) {
            test.log(Status.SKIP, "Test skipped: " + result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.closeInstance();
        //System.out.println("All tests completed. Report generated.");
    }
}
