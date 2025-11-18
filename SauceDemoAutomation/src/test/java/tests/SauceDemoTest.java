package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import java.time.Duration;

public class SauceDemoTest {
    WebDriver driver;
    WebDriverWait wait;

    private void waitAndClick(By locator) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        Thread.sleep(1000);
    }

    private void waitAndSendKeys(By locator, String text) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).sendKeys(text);
        Thread.sleep(1000);
    }

    @BeforeMethod
    public void setUp() throws InterruptedException {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
        Thread.sleep(1000);
    }

    @Test(priority = 1)
    public void invalidLoginTest() throws InterruptedException {
        waitAndSendKeys(By.id("user-name"), "wrong_user");
        waitAndSendKeys(By.id("password"), "wrong_pass");
        waitAndClick(By.id("login-button"));

        String errorText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h3[data-test='error']"))).getText();
        Thread.sleep(1000);
        Assert.assertTrue(errorText.contains("Epic sadface"));
    }

    @Test(priority = 2)
    public void validLoginTest() throws InterruptedException {
        waitAndSendKeys(By.id("user-name"), "standard_user");
        waitAndSendKeys(By.id("password"), "secret_sauce");
        waitAndClick(By.id("login-button"));

        wait.until(ExpectedConditions.urlContains("inventory"));
        Thread.sleep(1000);
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    @Test(priority = 3)
    public void addToCartTest() throws InterruptedException {
        waitAndSendKeys(By.id("user-name"), "standard_user");
        waitAndSendKeys(By.id("password"), "secret_sauce");
        waitAndClick(By.id("login-button"));

        waitAndClick(By.id("add-to-cart-sauce-labs-backpack"));
        waitAndClick(By.id("add-to-cart-test.allthethings()-t-shirt-(red)"));
        waitAndClick(By.className("shopping_cart_link"));

        wait.until(ExpectedConditions.urlContains("cart"));
        Thread.sleep(1000);
        Assert.assertTrue(driver.getCurrentUrl().contains("cart"));
    }

    @Test(priority = 4)
    public void checkoutTest() throws InterruptedException {
        waitAndSendKeys(By.id("user-name"), "standard_user");
        waitAndSendKeys(By.id("password"), "secret_sauce");
        waitAndClick(By.id("login-button"));

        waitAndClick(By.id("add-to-cart-sauce-labs-bike-light"));
        waitAndClick(By.id("add-to-cart-test.allthethings()-t-shirt-(red)"));
        waitAndClick(By.className("shopping_cart_link"));
        waitAndClick(By.id("checkout"));

        waitAndSendKeys(By.id("first-name"), "Divyesh");
        waitAndSendKeys(By.id("last-name"), "Sharma");
        waitAndSendKeys(By.id("postal-code"), "140301");
        waitAndClick(By.id("continue"));
        waitAndClick(By.id("finish"));

        String thankYou = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("complete-header"))).getText();
        Thread.sleep(1000);
        Assert.assertEquals(thankYou, "Thank you for your order!");
    }

    @AfterMethod
    public void tearDown() throws InterruptedException {
        Thread.sleep(1000);
        driver.quit();
    }
}
