package pompages;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

public class BaseClass {

    protected static WebDriver driver;
    protected static Properties props;
    protected static WebDriverWait wait;

    protected static ExtentReports extent;
    protected static ExtentTest test;

    private static final String PROPS_PATH ="src/main/resources/data.properties";
    private static final String REPORT_DIR  = "test-output/ExtentReports/";
    private static final String SCREENSHOT_DIR = "test-output/screenshots/";

    @BeforeSuite(alwaysRun = true)
    public void initReports() {
        createDirs(REPORT_DIR, SCREENSHOT_DIR);
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR + "CalleyReport_" + timestamp + ".html");
        spark.config().setDocumentTitle("Calley Teams Automation Report");
        spark.config().setReportName("Full Setup Test Suite");
        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "Calley Teams");
        extent.setSystemInfo("Environment", "Production");
        extent.setSystemInfo("Tester", "Automation QA");
    }

    @AfterSuite(alwaysRun = true)
    public void flushReports() {
        if (extent != null) extent.flush();
    }

    @BeforeTest(alwaysRun = true)
    public void loadProperties() throws IOException {
        props = new Properties();
        try (FileInputStream fis = new FileInputStream(PROPS_PATH)) {
            props.load(fis);
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void launchBrowser() {
        String browser = getProp("browser", "chrome");
        boolean headless = Boolean.parseBoolean(getProp("headless", "false"));

        switch (browser.toLowerCase()) {
            case "firefox":WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOpts = new FirefoxOptions();
                if (headless) ffOpts.addArguments("--headless");
                driver = new FirefoxDriver(ffOpts);
                break;
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                if (headless) {
                    chromeOpts.addArguments("--headless=new");
                    chromeOpts.addArguments("--disable-gpu");
                }
                chromeOpts.addArguments("--start-maximized");
                chromeOpts.addArguments("--disable-notifications");
                chromeOpts.addArguments("--disable-popup-blocking");
                driver = new ChromeDriver(chromeOpts);
        }

        long implicitWait = Long.parseLong(getProp("implicit.wait", "10"));
        long explicitWait = Long.parseLong(getProp("explicit.wait", "20"));
        long pageLoad    = Long.parseLong(getProp("page.load.timeout", "30"));

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoad));
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String screenshotPath = captureScreenshot(result.getName());
            if (test != null) {
                test.fail("Test FAILED — screenshot: " + screenshotPath);
                test.fail(result.getThrowable());
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            if (test != null) test.pass("Test PASSED ✔");
        } else {
            if (test != null) test.skip("Test SKIPPED");
        }

        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    public static String getProp(String key, String defaultValue) {
        return props != null ? props.getProperty(key, defaultValue) : defaultValue;
    }

    public static String getProp(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank())
            throw new RuntimeException("Missing property: " + key);
        return value.trim();
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void waitAndClick(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    public void clearAndType(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    public void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", element);
    }

    public String captureScreenshot(String testName) {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName  = SCREENSHOT_DIR + testName + "_" + timestamp + ".png";
            File src  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), Paths.get(fileName));
            return fileName;
        } catch (Exception e) {
            System.err.println("Screenshot capture failed: " + e.getMessage());
            return "N/A";
        }
    }

    public void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    private void createDirs(String... paths) {
        for (String p : paths) new File(p).mkdirs();
    }
}
