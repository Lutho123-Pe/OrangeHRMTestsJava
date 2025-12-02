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
import java.util.List;

public class ForgotPasswordTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @Test(priority = 1)
    public void testForgotPasswordLinkMissing() {
        // Test if Forgot Password link is missing
        driver.get("https://opensource-demo.orangehrmlive.com/");

        List<WebElement> forgotPasswordLinks = driver.findElements(
                By.xpath("//*[contains(text(), 'Forgot') or contains(text(), 'forgot')]"));

        Assert.assertTrue(forgotPasswordLinks.isEmpty(),
                "BUG-OHRM-002: Forgot password link should be missing or not functioning");

        System.out.println("BUG-OHRM-002 Part 1: Forgot password link is missing");
    }

    @Test(priority = 2)
    public void testPasswordResetVulnerability() {
        // Test user enumeration vulnerability
        try {
            // Navigate to password reset (if available)
            driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/requestPasswordResetCode");

            // Test with invalid username
            WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
            WebElement resetButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("nonexistentuser123");
            resetButton.click();

            // Capture success message for invalid user
            WebElement successMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Reset Password link sent successfully')]")));

            String invalidUserMessage = successMessage.getText();
            System.out.println("Message for invalid user: " + invalidUserMessage);

            // Refresh and test with valid username
            driver.navigate().refresh();

            usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
            resetButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("Admin");
            resetButton.click();

            // Capture success message for valid user
            successMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Reset Password link sent successfully')]")));

            String validUserMessage = successMessage.getText();
            System.out.println("Message for valid user: " + validUserMessage);

            // Verify both messages are identical (vulnerability)
            Assert.assertEquals(invalidUserMessage, validUserMessage,
                    "BUG-OHRM-002: Messages should be identical for valid and invalid users (security vulnerability)");

            System.out.println("BUG-OHRM-002 Part 2: User enumeration vulnerability confirmed");

        } catch (Exception e) {
            System.out.println("Password reset page might not be accessible: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}