package orangehrm.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class TestSuiteRunner {
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://opensource-demo.orangehrmlive.com/";

    @BeforeSuite
    public void setUp() {
        driver = new ChromeDriver();
        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();
        System.out.println("=== OrangeHRM Bug Verification Test Suite ===");
        System.out.println("Starting tests for: " + BASE_URL);
    }

    @Test(priority = 1, description = "BUG-OHRM-001: Apply Leave Functionality")
    public void testApplyLeaveBug() {
        System.out.println("\n=== Testing BUG-OHRM-001: Apply Leave Functionality ===");
        try {
            driver.get(BASE_URL);

            // Login as Admin
            login("Admin", "admin123");

            // Navigate to Leave module
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//span[text()='Leave']"))).click();

            // Click on Apply sub-menu
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Apply']"))).click();

            // Check for bug message
            WebElement errorMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'No Leave Types with Leave Balance')]")));

            Assert.assertTrue(errorMessage.isDisplayed(),
                    "BUG-OHRM-001: 'No Leave Types with Leave Balance' message should be displayed");

            System.out.println("✓ BUG-OHRM-001 reproduced successfully - Leave application blocked");

        } catch (Exception e) {
            System.out.println("✗ Error in testApplyLeaveBug: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }

    @Test(priority = 2, description = "BUG-OHRM-002: Forgot Password Vulnerability")
    public void testForgotPasswordBug() {
        System.out.println("\n=== Testing BUG-OHRM-002: Forgot Password Vulnerability ===");

        // Part 1: Check if Forgot Password link is missing
        System.out.println("Part 1: Checking for missing Forgot Password link...");
        driver.get(BASE_URL);

        List<WebElement> forgotPasswordLinks = driver.findElements(
                By.xpath("//*[contains(text(), 'Forgot') or contains(text(), 'forgot')]"));

        boolean linkMissing = forgotPasswordLinks.isEmpty();
        System.out.println("Forgot password links found: " + forgotPasswordLinks.size());

        if (linkMissing) {
            System.out.println("✓ BUG-OHRM-002 Part 1: Forgot password link is missing");
        } else {
            System.out.println("✗ Forgot password link is present");
        }

        // Part 2: Test user enumeration vulnerability
        System.out.println("\nPart 2: Testing user enumeration vulnerability...");
        try {
            // Navigate to password reset page
            driver.get(BASE_URL + "web/index.php/auth/requestPasswordResetCode");

            // Test with invalid username
            WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("username")));
            WebElement resetButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("nonexistentuser123");
            resetButton.click();

            // Capture success message for invalid user
            WebElement successMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Reset Password link sent successfully') or " +
                            "contains(text(), 'reset password')]")));

            String invalidUserMessage = successMessage.getText();
            System.out.println("Message for invalid user: " + invalidUserMessage);

            // Test with valid username
            driver.navigate().refresh();

            usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
            resetButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.sendKeys("Admin");
            resetButton.click();

            // Capture success message for valid user
            successMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Reset Password link sent successfully') or " +
                            "contains(text(), 'reset password')]")));

            String validUserMessage = successMessage.getText();
            System.out.println("Message for valid user: " + validUserMessage);

            // Verify both messages are identical (vulnerability)
            if (invalidUserMessage.equals(validUserMessage)) {
                System.out.println("✓ BUG-OHRM-002 Part 2: User enumeration vulnerability confirmed");
                System.out.println("  Both valid and invalid users get same success message");
            } else {
                System.out.println("✗ Messages differ - no vulnerability detected");
            }

        } catch (Exception e) {
            System.out.println("Note: Password reset page might not be accessible: " + e.getMessage());
        }
    }

    @Test(priority = 3, description = "BUG-OHRM-003: Language Switching Bug")
    public void testLanguageSwitchingBug() {
        System.out.println("\n=== Testing BUG-OHRM-003: Language Switching ===");
        try {
            driver.get(BASE_URL);

            // Check initial language
            WebElement loginButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[@type='submit']")));

            String buttonText = loginButton.getText();
            System.out.println("Login button text: " + buttonText);

            // Check for Chinese characters
            Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fff]");
            boolean containsChinese = chinesePattern.matcher(buttonText).find();

            if (containsChinese) {
                System.out.println("✓ BUG-OHRM-003 CONFIRMED: Chinese characters detected on login page");

                // Login to check if Chinese persists
                login("Admin", "admin123");

                // Check dashboard
                WebElement dashboardHeader = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//h6[text()='Dashboard']")));

                String dashboardText = dashboardHeader.getText();
                containsChinese = chinesePattern.matcher(dashboardText).find();

                if (containsChinese) {
                    System.out.println("✓ Chinese language persists in application modules");

                    // Try reloading
                    System.out.println("Attempting page reloads to switch back to English...");
                    for (int i = 1; i <= 3; i++) {
                        driver.navigate().refresh();
                        Thread.sleep(2000);

                        WebElement pageElement = driver.findElement(
                                By.xpath("//span[contains(@class, 'oxd-topbar-header')]"));

                        containsChinese = chinesePattern.matcher(pageElement.getText()).find();
                        System.out.println("Reload " + i + ": Contains Chinese = " + containsChinese);

                        if (!containsChinese) {
                            System.out.println("✓ Language switched back to English after " + i + " reloads");
                            break;
                        }
                    }
                }
            } else {
                System.out.println("✗ No Chinese characters detected - bug not reproduced");
                System.out.println("Note: This bug may be intermittent");
            }

            // Logout for next test
            logout();

        } catch (Exception e) {
            System.out.println("Error in language test: " + e.getMessage());
        }
    }

    @Test(priority = 4, description = "BUG-OHRM-004: Profile Picture Random Changes")
    public void testProfilePictureBug() {
        System.out.println("\n=== Testing BUG-OHRM-004: Profile Picture Random Changes ===");
        try {
            Set<String> profilePictureSources = new HashSet<>();

            for (int session = 1; session <= 3; session++) {
                System.out.println("\n--- Login Session " + session + " ---");

                driver.get(BASE_URL);

                // Login
                login("Admin", "admin123");

                // Navigate to profile
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//p[@class='oxd-userdropdown-name']"))).click();

                wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='My Profile']"))).click();

                // Get profile picture source
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//img[contains(@class, 'employee-image') or contains(@class, 'user-image')]")));

                WebElement profileImage = driver.findElement(
                        By.xpath("//img[contains(@class, 'employee-image') or contains(@class, 'user-image')]"));
                String imageSrc = profileImage.getAttribute("src");

                String displaySrc = imageSrc.length() > 50 ?
                        imageSrc.substring(0, 50) + "..." : imageSrc;
                System.out.println("Profile Image Source: " + displaySrc);

                profilePictureSources.add(imageSrc);

                // Logout for next session
                logout();
                Thread.sleep(1000);
            }

            System.out.println("\n--- Test Results ---");
            System.out.println("Unique profile picture sources across 3 sessions: " + profilePictureSources.size());

            if (profilePictureSources.size() > 1) {
                System.out.println("✓ BUG-OHRM-004 CONFIRMED: Profile picture changed between sessions");
                System.out.println("Expected: Consistent profile picture across sessions");
                System.out.println("Actual: Different pictures in different sessions");
            } else {
                System.out.println("✗ Profile picture remained consistent across sessions");
                System.out.println("Note: This bug may not be reproducible every time");
            }

        } catch (Exception e) {
            System.out.println("Error in profile picture test: " + e.getMessage());
        }
    }

    @Test(priority = 5, description = "BUG-OHRM-005: Location Dropdown Empty")
    public void testLocationDropdownBug() {
        System.out.println("\n=== Testing BUG-OHRM-005: Location Dropdown Empty ===");
        try {
            driver.get(BASE_URL);

            // Login
            login("Admin", "admin123");

            // Navigate to PIM > Employee List
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[text()='PIM']"))).click();

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Employee List']"))).click();

            // Find first employee and click edit
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(@class, 'oxd-table-card')]")));

            List<WebElement> employees = driver.findElements(
                    By.xpath("//div[contains(@class, 'oxd-table-card')]"));

            if (!employees.isEmpty()) {
                employees.get(0).findElement(
                        By.xpath(".//i[contains(@class, 'bi-pencil-fill')]")).click();
            } else {
                System.out.println("✗ No employees found in the list");
                return;
            }

            // Navigate to Job tab
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Job']"))).click();

            Thread.sleep(2000);

            // Find Location dropdown
            WebElement locationDropdown = driver.findElement(
                    By.xpath("//label[contains(text(), 'Location')]/following::div[1]"));

            System.out.println("Clicking location dropdown...");
            locationDropdown.click();

            Thread.sleep(2000);

            // Check for available options
            List<WebElement> dropdownOptions = driver.findElements(
                    By.xpath("//div[@role='listbox']//div[@role='option']"));

            System.out.println("Number of location options found: " + dropdownOptions.size());

            if (dropdownOptions.isEmpty()) {
                System.out.println("✓ BUG-OHRM-005 CONFIRMED: No location options available in dropdown");

                // Check current value
                WebElement dropdownText = locationDropdown.findElement(
                        By.xpath(".//div[@class='oxd-select-text-input']"));

                String currentValue = dropdownText.getText();
                System.out.println("Current dropdown value: '" + currentValue + "'");

                if (currentValue.contains("Select") || currentValue.trim().equals("-") ||
                        currentValue.trim().isEmpty()) {
                    System.out.println("✓ Only placeholder text is available, no actual locations");
                }

                System.out.println("✓ Location dropdown is essentially non-functional");

            } else {
                System.out.println("✗ Location options found - bug not reproduced");
                System.out.println("Options found:");
                for (WebElement option : dropdownOptions) {
                    System.out.println("  - " + option.getText());
                }
            }

        } catch (Exception e) {
            System.out.println("Error in location dropdown test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper Methods
    private void login(String username, String password) {
        try {
            WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("username")));
            WebElement passwordField = driver.findElement(By.name("password"));
            WebElement loginButton = driver.findElement(By.xpath("//button[@type='submit']"));

            usernameField.clear();
            usernameField.sendKeys(username);
            passwordField.clear();
            passwordField.sendKeys(password);
            loginButton.click();

            // Wait for login to complete
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//h6[text()='Dashboard']")));

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            throw e;
        }
    }

    private void logout() {
        try {
            driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[text()='Logout']"))).click();

            // Wait for logout to complete
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("username")));

        } catch (Exception e) {
            System.out.println("Logout failed: " + e.getMessage());
        }
    }

    @AfterSuite
    public void tearDown() {
        if (driver != null) {
            System.out.println("\n=== Test Suite Complete ===");
            System.out.println("Closing browser...");
            driver.quit();
            System.out.println("Browser closed.");
        }
    }


}