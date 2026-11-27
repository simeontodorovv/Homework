package tests;

import base.BaseTest;
import components.Header;
import data.LoginFromData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.LoginPage;

public class DataDrivenLoginTests extends BaseTest {

    private LoginPage loginPage;
    private Header header;

    @BeforeEach
    void openLoginPage() {
        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);
    }

    @ParameterizedTest(name = "{2} user Logs in successfully with valid credentials.")
    @CsvFileSource(resources = "/loginCredentials.csv")
    void userLogsInSuccessfully_verifyRole_andLandingPage(String username, String password, String role, String landingPage) {
        var loginData = new LoginFromData(username, password);
        loginPage.fillForm(loginData);
        loginPage.submitForm();

        wait.until(ExpectedConditions.urlContains(landingPage));
        Assertions.assertTrue(header.isDisplayed(), "Header is not displayed after login");
        Assertions.assertEquals(role, header.getUserRole(), "Wrong role in the user menu");

        header.logout();
        Assertions.assertTrue(loginPage.isLoginButtonDisplayed(), "Login page is not shown after logout");
    }

    @ParameterizedTest(name = "[{index}] {arguments}")
    @CsvFileSource(resources = "/login-negative.csv", useHeadersInDisplayName = true)
    void rejectsInvalidCredentials(String email, String password) {
        loginPage.fillForm(new LoginFromData(email, password));
        loginPage.submitForm();

        Assertions.assertFalse(loginPage.getErrorMessage().isBlank(), "Error message is empty");
        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"), "User left the login page");
    }
}
