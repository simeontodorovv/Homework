package tests;

import base.BaseTest;
import components.Header;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.MyRequestsPage;

public class NewRequestTests extends BaseTest {

    private LoginPage loginPage;
    private Header header;
    private MyRequestsPage myRequestsPage;

    private static final String EMAIL = "john@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach
    void setupTest() {
        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);

        loginPage.login(EMAIL, PASSWORD);
    }

    @Test
    public void loginTest() {
        header.openMyRequests();
        myRequestsPage.takeScreenshot();
    }
}