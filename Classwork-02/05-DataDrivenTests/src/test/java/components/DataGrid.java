package components;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class DataGrid {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By REQUEST_ROWS =
            By.cssSelector("[role='row'][data-id]");

    private static final By CODE_CELL =
            By.cssSelector("[data-field='code']");

    private static final By CODE_HEADER =
            By.cssSelector("[role='columnheader'][data-field='code']");

    public DataGrid(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions
                .visibilityOfAllElementsLocatedBy(REQUEST_ROWS));
    }

    public List<String> getRequestCodes() {
        return driver.findElements(REQUEST_ROWS).stream()
                .map(row -> row.findElement(CODE_CELL))
                .map(WebElement::getText)
                .map(String::strip)
                .toList();
    }

    private boolean areCodesSortedAscending() {
        List<String> codes = getRequestCodes();

        if (codes.isEmpty() || codes.stream().anyMatch(String::isBlank)) {
            return false;
        }

        List<String> sortedCodes = codes.stream()
                .sorted()
                .toList();

        return codes.equals(sortedCodes);
    }

    public void sortByCodeAscending() {
        waitUntilLoaded();

        WebElement header = wait.until(ExpectedConditions.elementToBeClickable(CODE_HEADER));
        if (!"ascending".equals(header.getDomAttribute("aria-sort"))) {
            header.click();
        }

        try {
            wait.until(d -> "ascending".equals(d.findElement(CODE_HEADER).getDomAttribute("aria-sort"))
                    && areCodesSortedAscending());
        } catch (TimeoutException e) {
            throw new TimeoutException("Expected ascending Request IDs, found " + getRequestCodes(), e);
        }
    }
}