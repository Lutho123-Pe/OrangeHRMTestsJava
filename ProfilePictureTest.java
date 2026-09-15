package orangehrm.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

public class ProfilePictureTes {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
      driver = new ChromeDriver();

        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @Test
    public void testProfilePictureRandomChanges() {
        // Test BUG-OHRM-004: Profile Picture Randomly Changes Between Logins
        try {
            Set<String> profilePictureSources = new HashSet<>();

            for (int session = 1; session <= 3; session++) {
                System.out.println("\n--- Login Session " + session + " ---");

                driver.get("https://opensource-demo.orangehrmlive.com/");

                // Login
                WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("username")));
                WebElement passwordField = driver.findElement(By.name("password"));
                WebElement loginButton = driver.findElement(By.xpath("//button[@type='submit']"));

                usernameField.sendKeys("Admin");
                passwordField.sendKeys("admin123");
                loginButton.click();

                // Navigate to profile
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//p[@class='oxd-userdropdown-name']"))).click();

                wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='My Profile']"))).click();

                // Wait for profile page and get profile picture source
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//img[@class='employee-image']")));

                WebElement profileImage = driver.findElement(By.xpath("//img[@class='employee-image']"));
                String imageSrc = profileImage.getAttribute("src");

                System.out.println("Session " + session + " - Profile Image Source: " +
                        (imageSrc.length() > 100 ? imageSrc.substring(0, 100) + "..." : imageSrc));

                profilePictureSources.add(imageSrc);

                // Logout for next session
                driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();
                wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='Logout']"))).click();

                Thread.sleep(2000);
            }

            System.out.println("\n--- Test Results ---");
            System.out.println("Unique profile picture sources across 3 sessions: " + profilePictureSources.size());

            if (profilePictureSources.size() > 1) {
                System.out.println("BUG-OHRM-004 CONFIRMED: Profile picture changed between sessions");
                System.out.println("Expected: Consistent profile picture across sessions");
                System.out.println("Actual: Different pictures in different sessions");
            } else {
                System.out.println("Profile picture remained consistent across sessions");
            }

        } catch (Exception e) {
            System.out.println("Error in profile picture test: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
