package tests;

import base.BaseTest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import components.Header;
import data.AdditionalDetailsFromData;
import data.BasicInfoFromData;
import data.ContactInformationFromData;
import data.LocationDetailsFromData;
import data.NewRequestData;
import data.Priority;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.newRequestPage.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class DataDrivenNewRequestTests extends BaseTest {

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

    @ParameterizedTest(name = "Saved priority is {0}")
    @EnumSource(Priority.class)
    void savesSelectedPriority(Priority priority) {
        submitRequest(NewRequestData.builder().priority(priority).build());

        Assertions.assertEquals(
                priority.name(),
                myRequestsPage.getLatestRequestPriority().strip().toUpperCase(Locale.ROOT),
                "Saved priority differs from the selected priority"
        );
    }

    @ParameterizedTest(name = "Submits request {0}")
    @MethodSource("requestsFromJson")
    void submitsRequestFromJson(NewRequestData data) {
        submitRequest(data);

        Assertions.assertAll(
                () -> Assertions.assertEquals(data.title(), myRequestsPage.getLatestRequestTitle()),
                () -> Assertions.assertEquals("Submitted", myRequestsPage.getLatestRequestStatus())
        );
    }

    @Test
    void sortsRequestsByCodeAscending() {
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        driver.get(BASE_URL + "/citizen/requests");
        myRequestsPage.sortByCodeAscending();

        List<String> codes = myRequestsPage.getRequestCodes();
        Assertions.assertTrue(codes.size() >= 2, "Sorting requires at least two requests");
        Assertions.assertEquals(codes.stream().sorted().toList(), codes,
                "Request IDs should be in ascending order");
    }

    @Test
    void opensNewRequestByCode() {
        String title = "Request " + System.currentTimeMillis();
        submitRequest(NewRequestData.builder().title(title).build());

        String code = myRequestsPage.requestCodeByTitle(title);
        myRequestsPage.openDetailsByCode(code);

        String displayedRequestId = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@data-testid='cs-request-detail-main']//p[starts-with(normalize-space(), 'Request ID:')]")))
                .getText().strip();

        Assertions.assertEquals("Request ID: " + code, displayedRequestId);
    }

    static Stream<NewRequestData> requestsFromJson() throws IOException {
        try (InputStream json = DataDrivenNewRequestTests.class.getResourceAsStream("/requests.json")) {
            if (json == null) {
                throw new IOException("Missing test resource /requests.json");
            }
            List<NewRequestData> requests = new ObjectMapper()
                    .readValue(json, new TypeReference<List<NewRequestData>>() {});
            return requests.stream();
        }
    }

    private void submitRequest(NewRequestData data) {
        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                data.title(),
                "Road surface damage should be repaired as quickly as possible",
                "26/11/2026",
                data.category(),
                data.priority().name(),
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

        header.openMyRequests();
        myRequestsPage.waitForLatestRequest(data.title());
    }
}
