package tests;

import base.BaseTest;
import components.Header;
import data.BasicInfoFromData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.newRequestPage.NewRequestBasicInfoPage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    public void fileTest() throws IOException {
        Path path = Path.of("test.txt");
        Files.writeString(path, "Hello, world!\n");

        System.out.println(path.toAbsolutePath());
    }

    @Test
    public void bufferWriterFileTest() throws IOException {
        Path path = Path.of("test.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("First line");
            writer.newLine();
            writer.write("Second line");
        }

        System.out.println(path.toAbsolutePath());
    }

    @Test
    public void readFileTest() throws IOException {
        Path path = Path.of("test.txt");

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    @Test
    void printPublicMethods() {
        for (var method : MyRequestsPage.class.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers())) {
                System.out.println(method.getName() + " "
                        + Arrays.toString(method.getParameterTypes()));
            }
        }
    }

    @Test
    void callLoginPageMethods() throws ReflectiveOperationException {
        var page = LoginPage.class
                .getConstructor(WebDriver.class, WebDriverWait.class, String.class)
                .newInstance(driver, wait, BASE_URL);

        LoginPage.class.getMethod("open").invoke(page);

        var displayed = LoginPage.class.getMethod("isLoginButtonDisplayed").invoke(page);
        System.out.println(displayed);
    }

    @Test
    void readPrivateLoginUrl() throws ReflectiveOperationException {
        var page = new LoginPage(driver, wait, BASE_URL);

        var field = LoginPage.class.getDeclaredField("url");
        field.setAccessible(true);

        System.out.println(field.get(page));
    }

    @Test
    void shortTitleKeepsWizardOnStepOne() {
        header.openNewRequest();
        var page = new NewRequestBasicInfoPage(driver, wait);

        page.fillForm(new BasicInfoFromData(
                "Test",
                "Road surface damage should be repaired as quickly as possible",
                "26/11/2026",
                "Roads & Infrastructure",
                "HIGH",
                false
        ));
        page.submitForm();

        assertEquals("Title must be at least 5 characters",
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector("[data-testid='cs-new-request-error-title']")))
                        .getText());

        assertEquals("4/120 characters",
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector("[data-testid='cs-new-request-char-count-title']")))
                        .getText());
        assertTrue(driver.findElement(By.name("title")).isDisplayed(),
                "The wizard should stay on step 1");
    }
}