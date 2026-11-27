package tests;
import data.RequestRow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import data.Priority;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.UUID;
import base.BaseTest;
import components.Header;
import data.AdditionalDetailsFromData;
import data.BasicInfoFromData;
import data.ContactInformationFromData;
import data.LocationDetailsFromData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.newRequestPage.*;

public class NewRequestTests extends BaseTest {

    private LoginPage loginPage;
    private Header header;
    private NewRequestBasicInfoPage newRequestBasicInfoPage;
    private NewRequestAdditionalDetailsPage newRequestAdditionalDetailsPage;
    private NewRequestContactInformationPage newRequestContactInformationPage;
    private NewRequestLocationDetailsPage newRequestLocationDetailsPage;
    private NewRequestReviewAndSubmitPage newRequestReviewAndSubmitPage;
    private MyRequestsPage myRequestsPage;

    private static final String EMAIL = "john@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach
    void setupTest() {
        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);
        newRequestBasicInfoPage = new NewRequestBasicInfoPage(driver, wait);
        newRequestAdditionalDetailsPage = new NewRequestAdditionalDetailsPage(driver, wait);
        newRequestLocationDetailsPage = new NewRequestLocationDetailsPage(driver, wait);
        newRequestContactInformationPage = new NewRequestContactInformationPage(driver, wait);
        newRequestReviewAndSubmitPage = new NewRequestReviewAndSubmitPage(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);

        loginPage.login(EMAIL, PASSWORD);
    }

    @Test
    void createHighPriorityRequest() {

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                "Issue Title",
                "This is a high priority request for something happened on the road",
                "11/10/2026",
                "Roads & Infrastructure",
                "High",
                true);

        var locationData = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );

        ContactInformationFromData contactInfoData = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        );

        AdditionalDetailsFromData additionalDetailsFromData = new AdditionalDetailsFromData(
                true
        );

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();

        newRequestLocationDetailsPage.fillForm(locationData);
        newRequestLocationDetailsPage.submitForm();

        newRequestContactInformationPage.fillForm(contactInfoData);
        newRequestContactInformationPage.submitForm();

        newRequestAdditionalDetailsPage.fillForm(additionalDetailsFromData);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        ///  Assertions for the scenario with setup „Service Request Creation Fails“
//        Assertions.assertFalse(newRequestPage.isRequestErrorMessageDisplayed(),"Unable to create service request at this time");

        header.openMyRequests();

        ///  Assertions and for the scenario with setup „Critical Requests Set to Low Priority“
        Assertions.assertAll(() -> Assertions.assertEquals(basicInfo.title(), myRequestsPage.getLatestRequestTitle(), "Latest request title is incorrect."),
                () -> Assertions.assertEquals("Submitted", myRequestsPage.getLatestRequestStatus(), "Status is incorrect."),
                () -> Assertions.assertEquals(basicInfo.priority(), myRequestsPage.getLatestRequestPriority(), "Priority is incorrect."));
    }

    @Test
    public void loginTest() {
        header.openMyRequests();
        myRequestsPage.takeScreenshot();
    }

private void submitAndVerifyRequest(String title, String category, String priority) {
    String requestTitle = title + " - " + UUID.randomUUID().toString().substring(0, 8);

    header.openNewRequest();

    newRequestBasicInfoPage.fillForm(new BasicInfoFromData(
            requestTitle,
            "Please inspect and repair the reported issue as quickly as possible please.",
            "25/11/2026",
            category,
            priority,
            false
    ));
    newRequestBasicInfoPage.submitForm();

    newRequestLocationDetailsPage.fillForm(new LocationDetailsFromData(
            "Main Street 1", "Sofia", "1000", "Near city center"
    ));
    newRequestLocationDetailsPage.submitForm();

    newRequestContactInformationPage.fillForm(new ContactInformationFromData(
            "EMAIL", EMAIL, "088123", ""
    ));
    newRequestContactInformationPage.submitForm();

    newRequestAdditionalDetailsPage.fillForm(new AdditionalDetailsFromData(true));
    newRequestAdditionalDetailsPage.submitForm();

    newRequestReviewAndSubmitPage.submitRequest();

    header.openMyRequests();

    RequestRow submittedRequest = myRequestsPage.grid()
            .getRows(row -> requestTitle.equals(row.title()))
            .stream()
            .findFirst()
            .orElseThrow(() -> new AssertionError(
                    "Request missing from My Requests: " + requestTitle));

    Assertions.assertAll(
            () -> Assertions.assertEquals(priority, submittedRequest.priority(), "Priority"),
            () -> Assertions.assertEquals("Submitted", submittedRequest.status(), "Status")
    );
}

@ParameterizedTest(name = "[{index}] {0}")
@CsvFileSource(resources = "/requests.csv", numLinesToSkip = 1)
void submitsRequestFromCsv(String title, String category, String priority) {
    submitAndVerifyRequest(title, category, priority);
}

@ParameterizedTest(name = "[{index}] {0}")
@EnumSource(Priority.class)
void submitsRequestForEachPriority(Priority priority) {
    submitAndVerifyRequest(
            priority.label() + " priority road repair",
            "Roads & Infrastructure",
            priority.label()
    );
}
}
