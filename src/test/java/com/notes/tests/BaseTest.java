package com.notes.tests;

import java.io.File;
import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared setup for all tests: starts a HEADLESS Chrome before each test and closes it after.
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = System.getProperty("baseUrl", "http://localhost:3000").replaceAll("/+$", "");

        // Use the ChromeDriver that comes inside the Docker image if it is there.
        String driverPath = System.getenv("CHROMEDRIVER_PATH");
        if (driverPath == null && new File("/usr/bin/chromedriver").exists()) {
            driverPath = "/usr/bin/chromedriver";
        }
        if (driverPath != null) {
            System.setProperty("webdriver.chrome.driver", driverPath);
        }

        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--headless=new",            // no screen on EC2 / inside Docker
                "--no-sandbox",              // needed when Chrome runs inside a container
                "--disable-dev-shm-usage",   // avoids crashes from small /dev/shm in Docker
                "--disable-gpu",
                "--window-size=1366,900");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ---------- helper methods used by the tests ----------

    protected void open(String path) {
        driver.get(baseUrl + path);
    }

    protected WebElement byId(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    /** Makes a unique title so tests never clash with each other or with old data. */
    protected String uniqueTitle(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /** Opens the Add Note page, fills the form and clicks Save. */
    protected void createNote(String title, String content, String category) {
        open("/notes/new");
        byId("title").clear();
        byId("title").sendKeys(title);
        byId("content").clear();
        byId("content").sendKeys(content);
        new Select(byId("category")).selectByVisibleText(category);
        byId("save-button").click();
    }

    /** Clicks the note with this title in the list on the home page. */
    protected void openNoteFromList(String title) {
        open("/?search=" + title);
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText(title))).click();
        byId("note-detail");
    }

    protected int noteCount() {
        String text = byId("note-count").getText(); // "Total notes: 5"
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }
}
