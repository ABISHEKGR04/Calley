package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

public class LoginPage extends BaseClass {

    private final By emailField     = By.id("txtEmailId");
    private final By passwordField  = By.id("txtPassword");
    private final By loginButton    = By.id("btnLogIn");

    private final By dashboardIndicator = By.xpath("//*[contains(@class,'dashboard') or contains(@id,'dashboard')" +" or contains(text(),'Dashboard') or contains(text(),'Welcome')]");

    private final By loginError = By.xpath("//*[contains(@class,'error') or contains(@class,'alert')" +" or contains(text(),'Invalid') or contains(text(),'incorrect')]");

    public LoginPage openPage() {
        driver.get(getProp("login.url"));
        return this;
    }
    public LoginPage enterEmail(String email) {
        clearAndType(emailField, email);
        return this;
    }
    public LoginPage enterPassword(String password) {
        clearAndType(passwordField, password);
        return this;
    }

    public LoginPage clickLogin() {
        waitAndClick(loginButton);
        return this;
    }
    public void verifyLoginSuccess() {
        try {
            WebElement indicator = waitForVisible(dashboardIndicator);
            Assert.assertTrue(indicator.isDisplayed(),"Dashboard/welcome element should be visible after login");
            System.out.println("[PASS] Login successful — landed on: " + driver.getCurrentUrl());
        } catch (Exception e) {
            String currentUrl = driver.getCurrentUrl();
            Assert.assertFalse(currentUrl.toLowerCase().contains("login"),"Login failed — still on login page. URL: " + currentUrl);
            System.out.println("[PASS] Login successful — redirected to: " + currentUrl);
        }
    }

    public void verifyLoginError() {
        WebElement err = waitForVisible(loginError);
        Assert.assertTrue(err.isDisplayed(), "An error message should be shown for invalid login");
        System.out.println("[PASS] Login error displayed as expected: " + err.getText());
    }

    public LoginPage loginFromProperties() {
        return openPage().enterEmail(getProp("login.email")).enterPassword(getProp("login.password")).clickLogin();
    }
}
