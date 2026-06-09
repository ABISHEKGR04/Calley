import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;
import pompages.BaseClass;
import pompages.RegistrationPage;

public class RegistrationTest extends BaseClass {

    @Test(priority = 1,description = "TC_REG_01: Register a new user and select the Calley Teams plan")
    public void testUserRegistration() {

        test = extent.createTest("TC_REG_01 – User Registration","Automates new-user registration and Calley Teams plan selection");

        test.log(Status.INFO, "Step 1: Opening registration page → " +getProp("registration.url"));

        RegistrationPage regPage = new RegistrationPage();
        regPage.openPage();

        test.log(Status.INFO, "Step 2: Filling registration form");
        regPage.enterName(getProp("reg.name"))
               .enterEmail(getProp("reg.email"))
               .enterPhone(getProp("reg.phone"))
               .enterPassword(getProp("reg.password"))
               .enterConfirmPassword(getProp("reg.confirm.password"))
               .selectCountry(getProp("reg.country"));

        test.log(Status.INFO, "Step 3: Selecting Calley Teams plan");
        regPage.selectCalleyTeamsPlan();

        test.log(Status.INFO, "Step 4: Submitting the registration form");
        regPage.clickRegister();

        test.log(Status.INFO, "Step 5: Verifying registration success");
        regPage.verifyRegistrationSuccess();

        test.log(Status.PASS, "TC_REG_01 PASSED — user registered successfully");
    }
}
