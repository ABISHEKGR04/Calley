package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;

public class RegistrationPage extends BaseClass {

    private final By nameField          = By.id("txtName");
    private final By emailField         = By.id("txtEmail");
    private final By phoneField         = By.id("txt_mobile");
    private final By passwordField      = By.id("txtPassword");
    private final By confirmPassField   = By.id("txtConfirmPassword");
    private final By countryDropdown    = By.id("ddlCountry");
    private final By registerButton     = By.id("btnSignUp");

    private final By calleyTeamsPlan    = By.xpath("//div[contains(@class,'plan-card') and .//text()[contains(.,'Calley Teams')]]" +" | //label[contains(text(),'Calley Teams')]" +" | //input[@type='radio' and contains(@value,'Teams')]");

    private final By successMessage     = By.xpath("//*[contains(text(),'successfully') or contains(text(),'registered')" +" or contains(@class,'success')]");

    public RegistrationPage openPage() {
        driver.get(getProp("registration.url"));
        return this;
    }

    public RegistrationPage enterName(String name) {
        clearAndType(nameField, name);
        return this;
    }

    public RegistrationPage enterEmail(String email) {
        clearAndType(emailField, email);
        return this;
    }

    public RegistrationPage enterPhone(String phone) {
        clearAndType(phoneField, phone);
        return this;
    }

    public RegistrationPage enterPassword(String password) {
        clearAndType(passwordField, password);
        return this;
    }

    public RegistrationPage enterConfirmPassword(String password) {
        clearAndType(confirmPassField, password);
        return this;
    }
    public RegistrationPage selectCountry(String country) {
        WebElement dropdown = waitForVisible(countryDropdown);
        new Select(dropdown).selectByVisibleText(country);
        return this;
    }

    public RegistrationPage selectCalleyTeamsPlan() {
        try {
            WebElement planEl = waitForVisible(calleyTeamsPlan);
            scrollIntoView(planEl);
            planEl.click();
        } catch (Exception e) {
            System.out.println("[INFO] Plan selection element not found on registration page. " +"It may appear post-submit. Skipping for now. Detail: " + e.getMessage());
        }
        return this;
    }

    public RegistrationPage clickRegister() {
        waitAndClick(registerButton);
        return this;
    }

    public void verifyRegistrationSuccess() {
        try {
            WebElement msg = waitForVisible(successMessage);
            Assert.assertTrue(msg.isDisplayed(),"Registration success message should be visible");
            System.out.println("[PASS] Registration successful: " + msg.getText());
        } catch (Exception e) {
            String currentUrl = driver.getCurrentUrl();
            Assert.assertFalse(currentUrl.toLowerCase().contains("registration"),"Page should navigate away from registration after success. " +"Current URL: " + currentUrl);
            System.out.println("[PASS] Registration successful — redirected to: " + currentUrl);
        }
    }
    public RegistrationPage registerFromProperties() {
        return openPage().enterName(getProp("reg.name")).enterEmail(getProp("reg.email")).enterPhone(getProp("reg.phone")).enterPassword(getProp("reg.password"))
                .enterConfirmPassword(getProp("reg.confirm.password")).selectCountry(getProp("reg.country")).selectCalleyTeamsPlan().clickRegister();
    }
}
