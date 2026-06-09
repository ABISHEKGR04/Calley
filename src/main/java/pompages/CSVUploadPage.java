package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;

import java.io.File;

public class CSVUploadPage extends BaseClass {

	private final By callListMenu = By.xpath("//a[.//span[contains(text(),'Call List')]]");
	
    private final By callListNav = By.xpath("//a[normalize-space(text())='Call List']");

    private final By powerImportLink = By.xpath("//a[contains(text(),'Power Import') or contains(@href,'PowerImport')]");

    private final By listNameField = By.xpath("//input[@id='txtListName' or @name='ListName'" +" or @placeholder[contains(.,'List Name')]]");

    private final By agentDropdown = By.xpath("//select[@id='ddlAgent' or @name='AgentId'" +" or contains(@id,'Agent')]");

    private final By fileInput = By.xpath("//input[@type='file']");

    private final By uploadButton = By.xpath("//button[contains(text(),'Upload') or contains(text(),'Browse')" +" or @id='btnUpload']");

    private final By mapNameDropdown = By.xpath("(//select[contains(@id,'map') or contains(@name,'map')])[1]" +" | //select[@data-field='Name']");

    private final By mapPhoneDropdown = By.xpath("(//select[contains(@id,'map') or contains(@name,'map')])[2]" +" | //select[@data-field='Phone']");

    private final By mapEmailDropdown = By.xpath("(//select[contains(@id,'map') or contains(@name,'map')])[3]" +" | //select[@data-field='Email']");

    private final By importButton = By.xpath("//button[@id='btnImport' or contains(text(),'Import')" +" or contains(text(),'Finish')]");

    private final By importSuccess = By.xpath("//*[contains(text(),'imported') or contains(text(),'successfully')" +" or contains(@class,'success') or contains(@class,'toast')]");

    public CSVUploadPage navigateToPowerImport() {
        // Click Call List in nav
        waitAndClick(callListMenu);
        sleep(1000);
        // Click the Power Import "Click Here" button (middle card)
        By powerImportCard = By.xpath(
            "//h2[contains(text(),'Power Import') or contains(text(),'100,000')]" +
            "/following-sibling::a[contains(text(),'Click Here')] | " +
            "//div[contains(.,'Power Import') and contains(.,'100,000')]" +
            "//a[contains(text(),'Click Here')] | " +
            "//a[contains(@href,'PowerImport') or contains(@href,'powerimport')]");
        waitAndClick(powerImportCard);
        sleep(1000);
        System.out.println("[INFO] Power Import URL: " + driver.getCurrentUrl());
        return this;
    }

    public CSVUploadPage enterListName(String listName) {
        clearAndType(listNameField, listName);
        return this;
    }

    public CSVUploadPage selectAgent(String agentName) {
        WebElement dd = waitForVisible(agentDropdown);
        new Select(dd).selectByVisibleText(agentName);
        return this;
    }

    public CSVUploadPage uploadCSV(String csvFileName) {
        String absolutePath;
        if (csvFileName.contains(File.separator) || csvFileName.startsWith("/")) {
            absolutePath = csvFileName;
        } else {
            absolutePath = new File("src/test/resources/" + csvFileName).getAbsolutePath();
        }
        
        WebElement fileEl;
        try {
            fileEl = driver.findElement(fileInput);
            ((JavascriptExecutor) driver).executeScript("arguments[0].style.display='block'; arguments[0].style.visibility='visible';",fileEl);
        } catch (Exception e) {
            fileEl = waitForVisible(fileInput);
        }
        fileEl.sendKeys(absolutePath);
        System.out.println("[INFO] CSV uploaded: " + absolutePath);
        return this;
    }
    public CSVUploadPage mapColumn(By dropdownLocator, String fieldValue) {
        try {
            WebElement dd = waitForVisible(dropdownLocator);
            new Select(dd).selectByVisibleText(fieldValue);
        } catch (Exception e) {
            System.out.println("[WARN] Could not map column '" + fieldValue +"'. Element may not be present: " + e.getMessage());
        }
        return this;
    }

    public CSVUploadPage mapAllFields() {
        mapColumn(mapNameDropdown,  getProp("csv.map.name",  "Name"));
        mapColumn(mapPhoneDropdown, getProp("csv.map.phone", "Phone"));
        mapColumn(mapEmailDropdown, getProp("csv.map.email", "Email"));
        return this;
    }

    public CSVUploadPage clickImport() {
        waitAndClick(importButton);
        return this;
    }

    public void verifyImportSuccess() {
        try {
            WebElement msg = waitForVisible(importSuccess);
            Assert.assertTrue(msg.isDisplayed(),"Import success message should be displayed");
            System.out.println("[PASS] CSV import successful: " + msg.getText());
        } catch (Exception e) {
            String url = driver.getCurrentUrl();
            Assert.assertFalse(url.toLowerCase().contains("powerimport"),"Page should navigate away from Power Import after success. URL: " + url);
            System.out.println("[PASS] CSV import successful — redirected to: " + url);
        }
    }

    public CSVUploadPage uploadFromProperties() {
        return navigateToPowerImport().enterListName(getProp("csv.list.name")).selectAgent(getProp("csv.agent.name"))
                .uploadCSV(getProp("csv.file.name")).mapAllFields().clickImport();
    }
}
