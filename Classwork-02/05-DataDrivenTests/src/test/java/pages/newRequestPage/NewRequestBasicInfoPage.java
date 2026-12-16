package pages.newRequestPage;

import components.MuiSelect;
import components.RadioGroup;
import components.TextField;
import data.BasicInfoFromData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.FormPage;

public class NewRequestBasicInfoPage extends FormPage<BasicInfoFromData> {
    private final TextField titleField;
    private final TextField descriptionField;
    private final TextField dateField;
    private final MuiSelect categorySelect;
    private final RadioGroup priorityGroup;
    private static final By EMERGENCY_BUTTON = By.xpath("//*[@data-testid='cs-new-request-emergency']");

    public NewRequestBasicInfoPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        this.titleField = new TextField(driver, "title");
        this.descriptionField = new TextField(driver, "description");
        this.dateField = new TextField(driver, "dateOfRequest");
        this.categorySelect = new MuiSelect(wait, "category");
        this.priorityGroup = new RadioGroup(wait, "cs-new-request-priority");
    }

    public NewRequestBasicInfoPage inputRequestTitle(String title) {
        titleField.type(title);
        return this;
    }

    public NewRequestBasicInfoPage inputDescription(String description) {
        descriptionField.type(description);
        return this;
    }

    public NewRequestBasicInfoPage inputDate(String date) {
        dateField.type(date);
        return this;
    }
    public NewRequestBasicInfoPage clickEmergency() {
        click(EMERGENCY_BUTTON);
        return this;
    }

    public NewRequestBasicInfoPage selectCategory(String category) {
        categorySelect.selectByText(category);
        return this;
    }

    public NewRequestBasicInfoPage selectPriority(String priority) {
        priorityGroup.select(priority);
        return this;
    }

    @Override
    public void fillForm(BasicInfoFromData formData) {
        inputRequestTitle(formData.title());
        inputDescription(formData.description());
        inputDate(formData.inputDate());
        selectCategory(formData.category());
        selectPriority(formData.priority());
        if (formData.isEmergency()) {
            clickEmergency();
        }
        // TODO: Add Emergency
    }

    @Override
    public void submitForm() {
        click(NEXT_BUTTON);
    }
}
