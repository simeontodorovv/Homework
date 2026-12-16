package components;

import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RadioGroup {
    private final WebDriverWait wait;
    private final String testId;

    public RadioGroup(WebDriverWait wait, String testId) {
        this.wait = wait;
        this.testId = testId;
    }

    public void select(String priority) {
        String value = priority.toUpperCase(Locale.ROOT);
        By option = By.cssSelector(
                "[data-testid='%s'] label:has(input[value='%s'])"
                        .formatted(testId, value));

        wait.until(ExpectedConditions.elementToBeClickable(option)).click();
    }
}