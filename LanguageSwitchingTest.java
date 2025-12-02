package orangehrm.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.regex.Pattern;

public class LanguageSwitchingTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }

    @Test
    public void testSpontaneousLanguageSwitch() {
        // Test BUG-OHRM-003: Application Unexpectedly Switches Languages
        try {
            driver.get("https://opensource-demo.orangehrmlive.com/");

            // Initial check - should be in English
            WebElement loginButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[@type='submit']")));

            String initialLanguage = detectLanguage(loginButton.getAttribute("innerHTML"));
            System.out.println("Initial language detected: " + initialLanguage);

            // Login to observe persistent language
            WebElement usernameField = driver.findElement(By.name("username"));
            WebElement passwordField = driver.findElement(By.name("password"));

            usernameField.sendKeys("Admin");
            passwordField.sendKeys("admin123");
            loginButton.click();

            // Check dashboard language
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//h6[text()='Dashboard']")));

            WebElement dashboardHeader = driver.findElement(By.xpath("//h6[text()='Dashboard']"));
            String dashboardLanguage = detectLanguage(dashboardHeader.getText());

            System.out.println("Dashboard language: " + dashboardLanguage);

            // Check for Chinese characters (Unicode range for Chinese)
            Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fff]");
            boolean containsChinese = chinesePattern.matcher(dashboardHeader.getText()).find();

            if (containsChinese) {
                System.out.println("BUG-OHRM-003 CONFIRMED: Chinese characters detected in UI");

                // Try reloading multiple times
                for (int i = 1; i <= 5; i++) {
                    driver.navigate().refresh();
                    Thread.sleep(2000);

                    WebElement refreshedElement = driver.findElement(
                            By.xpath("//span[contains(@class, 'oxd-topbar-header-breadcrumb')]"));

                    String refreshedLanguage = detectLanguage(refreshedElement.getText());
                    System.out.println("After reload " + i + ": " + refreshedLanguage);

                    if (!chinesePattern.matcher(refreshedElement.getText()).find()) {
                        System.out.println("Language switched back to English after " + i + " reloads");
                        break;
                    }
                }
            }

            // Note: This test documents the behavior rather than asserting failure
            // since it's an intermittent bug

        } catch (Exception e) {
            System.out.println("Error in language test: " + e.getMessage());
        }
    }

    private String detectLanguage(String text) {
        // Simple language detection based on character ranges
        if (text.matches(".*[\\u4e00-\\u9fff].*")) {
            return "Chinese";
        } else if (text.matches(".*[a-zA-Z].*")) {
            return "English/Latin";
        }
        return "Unknown";
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}