package orangehrm.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.List;

public class LocationDropdownTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        //
        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();

    }

    @Test
    public void testLocationDropdownOptions() {
        // Test BUG-OHRM-005: Location dropdown has no selectable options
        try {
            // Login
            driver.get("https://opensource-demo.orangehrmlive.com/");

            WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
            WebElement passwordField = driver.findElement(By.name("password"));
            WebElement loginButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("Admin");
            passwordField.sendKeys("admin123");
            loginButton.click();

            // Navigate to PIM > Employee List
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[text()='PIM']"))).click();

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Employee List']"))).click();

            // Find first employee and click edit
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[@class='oxd-table-card']")));

            List<WebElement> employees = driver.findElements(By.xpath("//div[@class='oxd-table-card']"));
            if (!employees.isEmpty()) {
                employees.get(0).findElement(By.xpath(".//i[@class='oxd-icon bi-pencil-fill']")).click();
            } else {
                System.out.println("No employees found in the list");
                return;
            }

            // Navigate to Job tab
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Job']"))).click();

            // Find Location dropdown
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//label[text()='Location']/following::div[1]")));

            WebElement locationDropdown = driver.findElement(
                    By.xpath("//label[text()='Location']/following::div[1]"));
            locationDropdown.click();

            // Wait for dropdown options to appear
            Thread.sleep(2000);

            // Check for available options
            List<WebElement> dropdownOptions = driver.findElements(
                    By.xpath("//div[@role='listbox']//div[@role='option']"));

            System.out.println("Number of location options found: " + dropdownOptions.size());

            if (dropdownOptions.isEmpty()) {
                System.out.println("BUG-OHRM-005 CONFIRMED: No location options available in dropdown");

                // Check if only "- Select -" is present
                WebElement dropdownText = driver.findElement(
                        By.xpath("//label[text()='Location']/following::div[1]//div[@class='oxd-select-text-input']"));

                String currentValue = dropdownText.getText();
                System.out.println("Current dropdown value: " + currentValue);

                if (currentValue.contains("Select") || currentValue.trim().equals("-")) {
                    System.out.println("Only '- Select -' option is available, no actual locations");
                }

                // Attempt to select (should fail)
                System.out.println("Attempting to select a location...");
                locationDropdown.click();

                // Verify no options appear
                List<WebElement> optionsAfterClick = driver.findElements(
                        By.xpath("//div[@role='listbox']//div[@role='option' and not(contains(@class, 'hidden'))]"));

                Assert.assertTrue(optionsAfterClick.isEmpty(),
                        "BUG-OHRM-005: Location dropdown should have no selectable options");

                System.out.println("Test passed: Location dropdown is non-functional as reported in bug");

            } else {
                System.out.println("Location options found. Listing options:");
                for (WebElement option : dropdownOptions) {
                    System.out.println(" - " + option.getText());
                }
            }

        } catch (Exception e) {
            System.out.println("Error in location dropdown test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}