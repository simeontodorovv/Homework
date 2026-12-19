package base;

import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Properties;

public abstract class BaseTest {

    protected static final String BASE_URL = readSetting("baseUrl");
    protected WebDriver driver;
    protected WebDriverWait wait;

    static String readSetting(String key) {
        Properties config = new Properties();

        try (var input = BaseTest.class.getResourceAsStream("/config.properties")) {
            config.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return System.getProperty(key, config.getProperty(key));
    }

    @BeforeEach
    public void setUp() {
        // boolean headless = Boolean.parseBoolean(readSetting("headless"));

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900");
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false
        ));

//        if (headless) {
//            options.addArguments("--headless");
//        }

        driver = new ChromeDriver(options);
        wait = Waits.of(driver);
    }
}
