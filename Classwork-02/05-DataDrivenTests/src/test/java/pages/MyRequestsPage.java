package pages;

import base.BasePage;
import components.DataGrid;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MyRequestsPage extends BasePage {

    private static final By FIRST_ROW_TITLE = By.xpath("(//*[@data-field='title'])[2]");
    private static final By FIRST_ROW_PRIORITY = By.xpath("(//*[@data-field='priority'])[2]");
    private static final By FIRST_ROW_STATUS = By.xpath("(//*[@data-field='status'])[2]");
    private static final By REQUEST_ROWS = By.cssSelector("[role='row'][data-id]");
    private static final By CODE_CELL = By.cssSelector("[data-field='code']");

    public void waitForLatestRequest(String title) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(FIRST_ROW_TITLE, title));
    }

    public String getLatestRequestTitle() {
        return driver.findElement(FIRST_ROW_TITLE).getText();
    }

    public String getLatestRequestPriority() {
        return driver.findElement(FIRST_ROW_PRIORITY).getText();
    }

    public String getLatestRequestStatus() {
        return driver.findElement(FIRST_ROW_STATUS).getText();
    }

    private final DataGrid dataGrid;

    public MyRequestsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        dataGrid = new DataGrid(driver, wait);
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/citizen/requests"));
        dataGrid.waitUntilLoaded();
    }

    public void sortByCodeAscending() {
        waitUntilLoaded();
        dataGrid.sortByCodeAscending();
    }

    public List<String> getRequestCodes() {
        return dataGrid.getRequestCodes();
    }

    public WebElement row(String code) {
        return wait.until(d -> d.findElements(REQUEST_ROWS).stream()
                .filter(row -> row.findElements(CODE_CELL).stream()
                        .anyMatch(cell -> code.equals(cell.getText().strip())))
                .findFirst()
                .orElse(null));
    }

    public void openDetailsByCode(String code) {
        row(code).click();
    }

    public String requestCodeByTitle(String title) {
        return wait.until(d -> d.findElements(REQUEST_ROWS).stream()
                .filter(row -> row.findElements(By.cssSelector("[data-field='title']")).stream()
                        .anyMatch(cell -> title.equals(cell.getText().strip())))
                .findFirst()
                .map(row -> row.findElement(CODE_CELL).getText().strip())
                .filter(code -> !code.isEmpty())
                .orElse(null));
    }

}
