package components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TextField {
    private final WebDriver driver;
    private final By locator;

    public TextField(WebDriver driver, String name) {
        this.driver = driver;
        this.locator = By.name(name);
    }

    public void type(String text) {
        driver.findElement(locator).sendKeys(text);
    }
}