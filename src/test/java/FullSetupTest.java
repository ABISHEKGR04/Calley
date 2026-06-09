import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;
import pompages.*;

public class FullSetupTest extends BaseClass {

    private DashboardPage loginAndDismissPopup() {
        new LoginPage().loginFromProperties();
        DashboardPage dash = new DashboardPage();
        dash.dismissPopupIfPresent();
        sleep(1000);
        return dash;
    }

    @Test(priority = 2,
          description = "TC_LOGIN_01: Login with valid credentials and verify dashboard")
    public void testUserLogin() {
        test = extent.createTest("TC_LOGIN_01 - User Login", "Login and verify dashboard.");
        test.log(Status.INFO, "Opening login page");
        new LoginPage().loginFromProperties();
        test.log(Status.INFO, "Dismissing popup");
        new DashboardPage().verifyDashboardLoaded();
        test.log(Status.PASS, "TC_LOGIN_01 PASSED");
    }

    @Test(priority = 3,
          description = "TC_AGENT_01: Login then add a new agent")
    public void testAddAgent() {
        test = extent.createTest("TC_AGENT_01 - Add Agent", "Login, add agent.");
        test.log(Status.INFO, "Logging in");
        loginAndDismissPopup();
        test.log(Status.INFO, "Navigating to Agents page");
        AgentPage agentPage = new AgentPage();
        agentPage.navigateToAgentsPage();
        agentPage.clickAddAgent();
        agentPage.enterAgentName(getProp("agent.name"))
                 .enterAgentEmail(getProp("agent.email"))
                 .enterAgentPhone(getProp("agent.phone"));
        agentPage.saveAgent();
        agentPage.verifyAgentAddedSuccess();
        test.log(Status.PASS, "TC_AGENT_01 PASSED");
    }

    @Test(priority = 4,
          description = "TC_CSV_01: Login, Power Import, upload CSV")
    public void testCSVUpload() {
        test = extent.createTest("TC_CSV_01 - CSV Upload", "Login, upload CSV.");
        test.log(Status.INFO, "Logging in");
        loginAndDismissPopup();
        test.log(Status.INFO, "Navigating to Power Import");
        CSVUploadPage csvPage = new CSVUploadPage();
        csvPage.navigateToPowerImport();
        csvPage.enterListName(getProp("csv.list.name"));
        csvPage.selectAgent(getProp("csv.agent.name"));
        csvPage.uploadCSV(getProp("csv.file.name"));
        csvPage.mapAllFields();
        csvPage.clickImport();
        csvPage.verifyImportSuccess();
        test.log(Status.PASS, "TC_CSV_01 PASSED");
    }
}