package base;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class Waits {

    private Waits() {
    }

    public static WebDriverWait of(WebDriver driver) {
        int timeout = Integer.parseInt(
                BaseTest.readSetting("timeoutSeconds")
        );

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(timeout)
        );

        wait.pollingEvery(Duration.ofMillis(200));
        wait.ignoring(StaleElementReferenceException.class);

        return wait;
    }
}