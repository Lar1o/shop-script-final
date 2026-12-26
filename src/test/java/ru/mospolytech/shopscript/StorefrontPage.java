package ru.mospolytech.shopscript;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.math.BigDecimal;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.textToBe;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

final class StorefrontPage extends ShopPage {
    private static final By SEARCH = By.id("search");
    private static final By COOKIES = By.cssSelector("#cookie-agreement button");
    private static final By MENU = By.cssSelector(".category-btn-item > a");
    private static final By APPLIANCES = By.cssSelector(".departments a[title='Бытовая техника']");
    private static final By SMALL_APPLIANCES =
            By.cssSelector(".departments a[title='Мелкая техника для кухни']");
    private static final By PRODUCT_NAMES =
            By.cssSelector("#page-content li[itemtype$='/Product'] [itemprop='name']");
    private static final By EMPTY_SEARCH = By.xpath(
            "//*[@id='page-content']/descendant-or-self::*"
                    + "[text()[normalize-space(.)='Не найдено ни одного товара.']]");
    static final By COMPARE_COUNT = By.cssSelector("#compare-leash a strong");
    private static final By COMPARE_LINK = By.cssSelector("#compare-leash a");

    StorefrontPage(WebDriver driver) {
        super(driver);
    }

    void open(String url) {
        driver.get(url);
        visible(SEARCH);
        if (!visibleElements(COOKIES).isEmpty()) {
            click(COOKIES);
            wait.until(invisibilityOfElementLocated(COOKIES));
        }
    }

    void search(String query) {
        WebElement field = visible(SEARCH);
        field.clear();
        field.sendKeys(query, Keys.ENTER);
        wait.until(textToBe(HEADING, query));
    }

    String emptySearchMessage() {
        return visible(EMPTY_SEARCH).getText().lines()
                .map(String::strip).filter("Не найдено ни одного товара."::equals)
                .findFirst().orElseThrow();
    }

    void openSmallAppliances() {
        click(MENU);
        WebElement category = visible(APPLIANCES);
        new Actions(driver).moveToElement(category).perform();
        click(SMALL_APPLIANCES);
        wait.until(textToBe(HEADING, "Мелкая техника для кухни"));
    }

    List<String> productNames() {
        return visibleElements(PRODUCT_NAMES).stream().map(WebElement::getText).toList();
    }

    void waitForProduct(String name) {
        visible(card(name));
    }

    BigDecimal cardPrice(String name) {
        return price(visible(card(name)).findElement(By.cssSelector(".pricing .price")).getText());
    }

    ProductPage openProduct(String name) {
        click(cardControl(name, "a[title='" + name + "'] [itemprop='name']"));
        ProductPage product = new ProductPage(driver);
        wait.until(textToBe(HEADING, name));
        return product;
    }

    void addToCart(String name) {
        click(cardControl(name, "button.addtocart-btn"));
        visible(cardControl(name, "a.gotocart-btn"));
    }

    void addToComparison(String name, int expectedCount) {
        click(cardControl(name, "a.compare"));
        wait.until(textToBe(COMPARE_COUNT, Integer.toString(expectedCount)));
    }

    ComparePage openComparison() {
        click(COMPARE_LINK);
        wait.withMessage(() -> "Ожидалась страница сравнения, открыта " + driver.getCurrentUrl())
                .until(urlContains("/compare/"));
        wait.until(textToBe(HEADING, "Сравнить товары"));
        return new ComparePage(driver);
    }

    private static By card(String name) {
        return By.cssSelector(cardSelector(name));
    }

    private static By cardControl(String name, String control) {
        return By.cssSelector(cardSelector(name) + " " + control);
    }

    private static String cardSelector(String name) {
        return "#page-content li[itemtype$='/Product']:has(a[title='" + name + "'] [itemprop='name'])";
    }
}
