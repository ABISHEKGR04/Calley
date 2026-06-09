package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class DashboardPage extends BaseClass {

    public DashboardPage dismissPopupIfPresent() {
        try {
            By popupClose = By.xpath(
                "//button[contains(@class,'close')] | //span[text()='×'] | " +
                "//*[@data-dismiss='modal'] | //button[@aria-label='Close']");
            WebElement btn = wait.until(
                ExpectedConditions.elementToBeClickable(popupClose));
            btn.click();
            System.out.println("[INFO] Popup dismissed.");
            sleep(800);
        } catch (Exception e) {
            System.out.println("[INFO] No popup.");
        }
        return this;
    }

    public DashboardPage verifyDashboardLoaded() {
        dismissPopupIfPresent();
        String url = driver.getCurrentUrl();
        Assert.assertTrue(url.toLowerCase().contains("dashboard"),
                "Expected dashboard URL. Got: " + url);
        System.out.println("[PASS] Dashboard loaded: " + url);
        return this;
    }

    public void logout() {
        By logoutLink = By.xpath(
            "//a[contains(text(),'Logout') or contains(@href,'logout')]");
        waitAndClick(logoutLink);
    }

    public String getPageTitle() { return driver.getTitle(); }
}