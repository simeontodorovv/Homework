package components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MuiSelect {
    private static final By LISTBOX = By.cssSelector("ul[role='listbox']");
    private static final By OPTIONS = By.cssSelector("li[role='option']");

    private final WebDriverWait wait;
    private final By trigger;

    public MuiSelect(WebDriverWait wait, String name) {
        this.wait = wait;
        this.trigger = By.id("mui-component-select-" + name);
    }

    public void selectByText(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(trigger)).click();

        WebElement listbox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(LISTBOX));

        for (WebElement option : listbox.findElements(OPTIONS)) {
            if (option.getText().strip().equals(text)) {
                wait.until(ExpectedConditions.elementToBeClickable(option)).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(LISTBOX));
                return;
            }
        }

        throw new org.openqa.selenium.NoSuchElementException(
                "No option with text: " + text);
    }
}