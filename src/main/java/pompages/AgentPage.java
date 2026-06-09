package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

public class AgentPage extends BaseClass {

	private final By quickSetupMenu = By.xpath(
	        "//a[contains(@href,'getting-started')] | " +
	        "//a[.//span[contains(text(),'Quick Setup')]]");
	
    private final By agentSubMenu = By.xpath(
            "//a[contains(text(),'Manage Agent') or contains(text(),'Agent') " +
            "or contains(@href,'ManageAgent') or contains(@href,'Agent')]");

    private final By addAgentButton = By.xpath(
            "//button[contains(text(),'Add Agent') or contains(text(),'Add New')" +
            " or contains(@id,'addAgent') or contains(@class,'add-agent')]");

    private final By agentNameField = By.xpath(
            "//input[@id='txtAgentName' or @name='AgentName'" +
            " or @placeholder[contains(.,'Name')]]");

    private final By agentEmailField = By.xpath(
            "//input[@id='txtAgentEmail' or @name='AgentEmail'" +
            " or @placeholder[contains(.,'Email')]]");

    private final By agentPhoneField = By.xpath(
            "//input[@id='txtAgentPhone' or @name='AgentPhone'" +
            " or @placeholder[contains(.,'Phone')]]");

    private final By saveAgentButton = By.xpath(
            "//button[@id='btnSaveAgent' or @id='btnSubmit'" +
            " or contains(text(),'Save') or contains(text(),'Submit')]");

    private final By agentSuccessMsg = By.xpath(
            "//*[contains(text(),'Agent added') or contains(text(),'successfully')" +
            " or contains(@class,'success') or contains(@class,'toast')]");

    private By agentInTable(String name) {
        return By.xpath("//td[normalize-space(text())='" + name + "']" +
                        " | //span[normalize-space(text())='" + name + "']");
    }

    public AgentPage navigateToAgentsPage() {
        driver.get("https://app.getcalley.com/ManageTeamAgent.aspx");
        sleep(1500);
        // If redirected, try alternate URLs
        String url = driver.getCurrentUrl();
        if (!url.contains("Agent")) {
            driver.get("https://app.getcalley.com/TeamAgent.aspx");
            sleep(1500);
        }
        System.out.println("[INFO] Agent page URL: " + driver.getCurrentUrl());
        return this;
    }

    public AgentPage clickAddAgent() {
        waitAndClick(addAgentButton);
        return this;
    }

    public AgentPage enterAgentName(String name) {
        clearAndType(agentNameField, name);
        return this;
    }

    public AgentPage enterAgentEmail(String email) {
        clearAndType(agentEmailField, email);
        return this;
    }

    public AgentPage enterAgentPhone(String phone) {
        clearAndType(agentPhoneField, phone);
        return this;
    }

    public AgentPage saveAgent() {
        waitAndClick(saveAgentButton);
        return this;
    }

    public void verifyAgentAddedSuccess() {
        try {
            WebElement msg = waitForVisible(agentSuccessMsg);
            Assert.assertTrue(msg.isDisplayed(),
                    "Success message should be displayed after adding agent");
            System.out.println("[PASS] Agent added successfully: " + msg.getText());
        } catch (Exception e) {
            String agentName = getProp("agent.name");
            WebElement row = waitForVisible(agentInTable(agentName));
            Assert.assertTrue(row.isDisplayed(),
                    "Agent '" + agentName + "' should appear in the agents table");
            System.out.println("[PASS] Agent '" + agentName + "' confirmed in table.");
        }
    }

    public AgentPage addAgentFromProperties() {
        return navigateToAgentsPage()
                .clickAddAgent()
                .enterAgentName(getProp("agent.name"))
                .enterAgentEmail(getProp("agent.email"))
                .enterAgentPhone(getProp("agent.phone"))
                .saveAgent();
    }
}