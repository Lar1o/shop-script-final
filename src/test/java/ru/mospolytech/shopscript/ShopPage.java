package ru.mospolytech.shopscript;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

abstract class ShopPage {
    static final By HEADING = By.cssSelector("#page-content h1");
    static final By CART_LINK = By.cssSelector("#cart a.cart-summary");
    static final By CART_TOTAL = By.cssSelector("#cart .cart-total");

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(35);
    final WebDriver driver;
    final WebDriverWait wait;
    private final WebDriverWait clickWait;

    ShopPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.ignoring(StaleElementReferenceException.class);
        clickWait = new WebDriverWait(driver, WAIT_TIMEOUT);
        clickWait.ignoring(StaleElementReferenceException.class, ElementClickInterceptedException.class);
    }

    WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    void click(By locator) {
        clickWait.withMessage("Не удалось нажать элемент " + locator).until(browser -> {
            WebElement element = elementToBeClickable(locator).apply(browser);
            if (element == null) {
                return false;
            }
            ((JavascriptExecutor) browser).executeScript(
                    "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'})",
                    element);
            element.click();
            return true;
        });
    }

    List<WebElement> visibleElements(By locator) {
        return driver.findElements(locator).stream().filter(WebElement::isDisplayed).toList();
    }

    String heading() {
        return visible(HEADING).getText();
    }

    String cartTotalLabel() {
        return driver.findElement(CART_TOTAL).getText();
    }

    CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    static BigDecimal price(String text) {
        String normalized = text.replace("₽", "").replaceAll("[\\p{Z}\\s]+", "").replace(',', '.');
        return new BigDecimal(normalized).setScale(2);
    }
}
