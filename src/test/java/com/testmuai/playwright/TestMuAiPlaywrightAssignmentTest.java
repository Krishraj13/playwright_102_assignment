package com.testmuai.playwright;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitUntilState;
import org.junit.jupiter.api.*;

import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestMuAiPlaywrightAssignmentTest {

    private static final String PLAYGROUND_URL = "https://www.testmuai.com/selenium-playground/";
    private static final String DEFAULT_MESSAGE = "Welcome to TestMu AI";

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeEach
    void setUp() {
        String browserName = System.getProperty("browser", System.getenv().getOrDefault("BROWSER", "chromium"))
                .toLowerCase(Locale.ROOT);

        playwright = Playwright.create();

        switch (browserName) {
            case "firefox" -> browser = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(true));
            case "webkit" -> browser = playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(true));
            default -> browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        }

        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1440, 900));
        page = context.newPage();
        page.setDefaultTimeout(60000);
    }

    @AfterEach
    void tearDown() {
        if (page != null) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    @DisplayName("Scenario 1: Simple form demo")
    void simpleFormDemoShouldDisplayTheSubmittedValue() {
        openPlayground();
        openScenario("Simple Form Demo");

        assertTrue(page.url().contains("simple-form-demo"));

        String expectedMessage = System.getenv().getOrDefault("TESTMU_MESSAGE", DEFAULT_MESSAGE);
        Locator messageField = page.locator("input[placeholder='Please enter your Message']").first();
        messageField.waitFor();
        messageField.fill(expectedMessage);

        page.locator("#showInput").click();

        Locator valueOutput = page.locator("text=Your Message:").locator("xpath=following-sibling::p[1]");
        valueOutput.waitFor();

        String actualMessage = valueOutput.textContent().trim();
        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    @DisplayName("Scenario 2: Drag and drop slider")
    void dragDropSliderShouldReachNinetyFive() {
        openPlayground();
        openScenario("Drag & Drop Sliders");

        Locator slider = page.locator("input.sp__range").first();

        slider.waitFor();
        slider.evaluate("(range) => { range.value = '95'; range.dispatchEvent(new Event('input', { bubbles: true })); range.dispatchEvent(new Event('change', { bubbles: true })); }");

        assertEquals("95", slider.inputValue());
    }

    @Test
    @DisplayName("Scenario 3: Input form validations")
    void inputFormSubmitShouldValidateRequiredFieldsAndShowSuccessMessage() {
        openPlayground();
        openScenario("Input Form Submit");

        Locator inputForm = page.locator("form").filter(new Locator.FilterOptions().setHasText("Name*")).first();
        Locator submitButton = inputForm.locator("button:has-text('Submit'), input[type='submit']").first();
        submitButton.click();

        Locator firstInvalidInput = inputForm.locator("input:invalid").first();
        String validationMessage = firstInvalidInput.evaluate("(element) => element.validationMessage").toString();
        assertEquals("Please fill out this field.", validationMessage);

        Locator nameField = inputForm.locator("input").nth(0);
        Locator emailField = inputForm.locator("input").nth(1);
        Locator passwordField = inputForm.locator("input").nth(2);
        Locator companyField = inputForm.locator("input").nth(3);
        Locator websiteField = inputForm.locator("input").nth(4);
        Locator countryField = inputForm.locator("select").first();
        Locator cityField = inputForm.locator("input").nth(5);
        Locator addressField1 = inputForm.locator("input").nth(6);
        Locator addressField2 = inputForm.locator("input").nth(7);
        Locator stateField = inputForm.locator("input").nth(8);
        Locator zipField = inputForm.locator("input").nth(9);

        nameField.waitFor();
        nameField.fill("Test User");
        emailField.fill("hello@testmu.ai");
        passwordField.fill("Password@123");
        companyField.fill("TestMu AI");
        websiteField.fill("https://www.testmuai.com");
        countryField.selectOption(new SelectOption().setLabel("United States"));
        cityField.fill("New York");
        addressField1.fill("123 Main Street");
        addressField2.fill("Suite 10");
        stateField.fill("New York");
        zipField.fill("10001");

        submitButton.click();

        Locator successMessage = page.getByText("Thanks for contacting us, we will get back to you shortly.");
        successMessage.waitFor();
        assertTrue(successMessage.isVisible());
    }

    private void openPlayground() {
        page.navigate(PLAYGROUND_URL);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    private void openScenario(String scenarioName) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(scenarioName))
                .click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }
}
