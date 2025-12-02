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

public class ApplyLeaveFunctionalityTest {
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
    public void testApplyLeaveBug() {
        // Test BUG-OHRM-001: Apply Leave Functionality Displays "No Leave Types with Leave Balance"
        try {
            driver.get("https://opensource-demo.orangehrmlive.com/");

            // Login as Admin
            WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
            WebElement passwordField = driver.findElement(By.name("password"));
            WebElement loginButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("Admin");
            passwordField.sendKeys("admin123");
            loginButton.click();

            // Navigate to Leave module
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//span[text()='Leave']"))).click();

            // Click on Apply sub-menu
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Apply']"))).click();

            // Check for bug message
            WebElement errorMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'No Leave Types with Leave Balance')]")));

            Assert.assertTrue(errorMessage.isDisplayed(),
                    "BUG-OHRM-001: 'No Leave Types with Leave Balance' message should be displayed");

            System.out.println("BUG-OHRM-001 reproduced successfully - Leave application blocked");

        } catch (Exception e) {
            System.out.println("Error in testApplyLeaveBug: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}