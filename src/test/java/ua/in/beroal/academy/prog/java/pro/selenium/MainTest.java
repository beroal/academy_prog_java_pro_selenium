package ua.in.beroal.academy.prog.java.pro.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MainTest {

    private static final String HOSTNAME = "https://dev.to";
    private static final String HOSTNAME_PATTERN = HOSTNAME.replace(".", "\\.");

    private static FirefoxOptions firefoxOptions;

    private WebDriver webDriver;
    private WebDriverWait webDriverWait;

    @BeforeAll
    public static void setUpClass() {
        FirefoxProfile profile = new FirefoxProfile();
        profile.setPreference("intl.accept_languages", "en-US");
        firefoxOptions = new FirefoxOptions().setProfile(profile);
    }

    @BeforeEach
    public void setUp() throws Exception {
        webDriver = WebDriverManager.firefoxdriver()
                .capabilities(firefoxOptions)
                .create();
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        webDriverWait = new WebDriverWait(webDriver, Duration.ofSeconds(2));
    }

    @AfterEach
    public void tearDown() throws Exception {
        webDriver.quit();
    }

    private WebElement findPasswordInput() {
        return webDriver.findElement(By.cssSelector("input#user_password"));
    }

    private void getHomePage() {
        webDriver.get(HOSTNAME);
    }

    private boolean doesLoginDialogExist() {
        final String xpath = "//div[@role='dialog']//*[contains(text(), 'Log in to continue')]";
        return !webDriver.findElements(By.xpath(xpath)).isEmpty();
    }

    private WebElement findBillboard() {
        return webDriver.findElement(By.tagName("main")).findElement(By.xpath("./div"));
    }

    private WebElement findDropdown(WebElement billboard) {
        WebElement dropdown = billboard.findElement(By.xpath(".//div[contains(@id, 'dropdown')]"));
        return dropdown;
    }

    private WebElement findDropdownButton(WebElement billboard) {
        WebElement dropdownButton = billboard.findElement(By.xpath(".//button[contains(@class, 'dropBtn')]"));
        return dropdownButton;
    }

    private void waitUntilUrlMatchesPath(final String path) {
        webDriverWait.until(ExpectedConditions.urlMatches(HOSTNAME_PATTERN + path));
    }

    @Test
    public void testBillboardDropdown() {
        getHomePage();
        WebElement billboard = findBillboard();
        WebElement dropdownButton = findDropdownButton(billboard);
        WebElement dropdown = findDropdown(billboard);
        Supplier<String> getDisplay = () -> dropdown.getCssValue("display");
        assertEquals("none", getDisplay.get());
        dropdownButton.click();
        assertEquals("block", getDisplay.get());
    }

    @Test
    public void testBillboardPreferences() {
        getHomePage();
        WebElement billboard = findBillboard();
        WebElement dropdownButton = findDropdownButton(billboard);
        dropdownButton.click();
        WebElement dropdown = findDropdown(billboard);
        final String xpath = ".//a[text()[contains(., 'Manage preferences')]]";
        WebElement managePreferences = dropdown.findElement(By.xpath(xpath));
        managePreferences.click();
        waitUntilUrlMatchesPath("/settings/customization.*");
        assertTrue(!webDriver.findElements(By.cssSelector("input[type=password]")).isEmpty());
    }

    @Test
    public void testBookmarkRequiresAuth() {
        getHomePage();
        String homeUrl = webDriver.getCurrentUrl();
        webDriver.findElement(By.xpath("//button[contains(@id, 'article-save-button')]")).click();
        assertTrue(doesLoginDialogExist());
        assertEquals(homeUrl, webDriver.getCurrentUrl());
    }

    @Test
    public void testCommentRequiresAuth() {
        getHomePage();
        webDriver.findElement(By.xpath("//a[.//*[text()[contains(., 'comment')]]]")).click();
        waitUntilUrlMatchesPath("/.+");
        assertTrue(doesLoginDialogExist());
    }

    @Test
    public void testCreateAccount() {
        getHomePage();
        final WebElement createAccountLink = webDriver.findElement(By.linkText("Create account"));
        createAccountLink.click();
        waitUntilUrlMatchesPath("/enter\\?.*");
        assertTrue(webDriver.findElement(By.tagName("body")).getText().contains("Already have an account?"));
    }

    @Test
    public void testExternalLinkToX() {
        getHomePage();
        final String xpath = "//a[starts-with(@href, 'https://x.com/')]";
        final WebElement externalLinkToX = webDriver.findElement(By.xpath(xpath));
        String url = webDriver.getCurrentUrl();
        assertEquals(webDriver.getWindowHandles().size(), 1);
        String windowHandle = webDriver.getWindowHandle();
        externalLinkToX.click();
        assertEquals(url, webDriver.getCurrentUrl());
        final boolean doesAnotherWindowExist = webDriver.getWindowHandles()
                .stream()
                .anyMatch(windowHandle1 -> !windowHandle1.equals(windowHandle));
        assertTrue(doesAnotherWindowExist);
    }

    @Test
    public void testGoToArticle() {
        getHomePage();
        WebElement articleLink = webDriver.findElement(By.id("substories")).findElement(By.xpath(".//h2/a"));
        String articleTitle = articleLink.getText().trim();
        articleLink.click();
        waitUntilUrlMatchesPath("/.+");
        String articleTitle2 = webDriver.findElement(By.tagName("h1")).getText().trim();
        assertEquals(articleTitle, articleTitle2);
    }

    @Test
    public void testHideBillboard() {
        getHomePage();
        WebElement billboard = findBillboard();
        WebElement closeButton = billboard.findElement(By.xpath(".//button[contains(@id, 'close')]"));
        Supplier<String> getDisplay = () -> billboard.getCssValue("display");
        assertEquals("block", getDisplay.get());
        closeButton.click();
        assertEquals("none", getDisplay.get());
    }

    @Test
    public void testHomeDoesNotRequireAuth() {
        getHomePage();
        assertFalse(doesLoginDialogExist());
    }

    @Test
    public void testLogIn() {
        webDriver.get(HOSTNAME + "/enter?signup_subforem=1");
        webDriver.findElement(By.cssSelector("input#user_email")).sendKeys("dhwnko@example.com");
        findPasswordInput().sendKeys("29dnwj");
        webDriver.findElement(By.cssSelector("input[type='submit'][value='Log in']")).click();
        waitUntilUrlMatchesPath("/users/sign_in");
        assertTrue(webDriver.findElement(By.tagName("body")).getText().contains("Unable to login"));
    }

    @Test
    public void testLoginLink() {
        getHomePage();
        final WebElement logInLink = webDriver.findElement(By.linkText("Log in"));
        logInLink.click();
        waitUntilUrlMatchesPath("/enter\\?.*");
        findPasswordInput();
    }

    @Test
    public void testSearch() {
        getHomePage();
        final WebElement searchInput = webDriver.findElement(By.id("search-input"));
        searchInput.sendKeys("Java");
        searchInput.sendKeys(Keys.ENTER);
        waitUntilUrlMatchesPath("/search\\?.*");
        final WebElement searchHeader = webDriver.findElement(By.tagName("h1"));
        assertEquals("Search results for Java", searchHeader.getText());
    }
}
