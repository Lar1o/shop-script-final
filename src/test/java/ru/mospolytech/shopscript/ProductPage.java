package ru.mospolytech.shopscript;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

final class ProductPage extends ShopPage {
    private static final By PRICE = By.cssSelector("#cart-form .js-product-price");
    private static final By COLOR = By.cssSelector("#product-features [itemprop='color']");
    private static final By ADD = By.cssSelector("#cart-form button[type='submit']");

    ProductPage(WebDriver driver) {
        super(driver);
    }

    BigDecimal currentPrice() {
        return price(visible(PRICE).getText());
    }

    String color() {
        return visible(COLOR).getText();
    }

    void addToCart() {
        String previousTotal = cartTotalLabel();
        click(ADD);
        wait.until(browser -> !cartTotalLabel().equals(previousTotal));
    }
}
