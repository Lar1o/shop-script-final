package ru.mospolytech.shopscript;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import ru.mospolytech.shopscript.model.CartLine;

import java.math.BigDecimal;
import java.util.List;

final class CartPage extends ShopPage {
    private static final By ROWS = By.cssSelector("#js-order-cart .wa-products .wa-product");
    private static final By NAME = By.cssSelector("a.wa-name");
    private static final By QUANTITY = By.cssSelector("input.js-product-quantity");
    private static final By UNIT_PRICE = By.cssSelector(".wa-product-fractional-prices .wa-product-price");
    private static final By SUBTOTAL = By.cssSelector("#wa-cart-subtotal .js-price");
    private static final By EMPTY = By.cssSelector(".s-cart-empty-wrapper .s-description");
    private static final By CONFIRM = By.cssSelector(".wa-confirm-dialog button.js-confirm");

    CartPage(WebDriver driver) {
        super(driver);
    }

    List<CartLine> lines(int expectedCount) {
        return wait.withMessage("Ожидалось строк в корзине: " + expectedCount).until(browser -> {
            List<WebElement> rows = visibleElements(ROWS);
            if (rows.size() != expectedCount) {
                return null;
            }
            return rows.stream().map(row -> new CartLine(
                    row.findElement(NAME).getText(),
                    Integer.parseInt(row.findElement(QUANTITY).getDomProperty("value")),
                    price(row.findElement(UNIT_PRICE).getText().replace("/шт.", ""))
            )).toList();
        });
    }

    void increaseQuantity(String name) {
        click(rowControl(name, "button.js-increase"));
    }

    BigDecimal lineTotal(String name) {
        return price(visible(rowControl(name, ".js-product-full-price")).getText());
    }

    BigDecimal subtotal() {
        return price(visible(SUBTOTAL).getText());
    }

    void waitForSubtotal(BigDecimal expected) {
        wait.withMessage("Ожидаемый подытог корзины: " + expected + " ₽")
                .until(browser -> visibleElements(SUBTOTAL).stream()
                        .anyMatch(element -> price(element.getText()).compareTo(expected) == 0));
    }

    void removeAndConfirm(String name) {
        click(rowControl(name, ".wa-column-details .js-delete-product"));
        click(CONFIRM);
    }

    String emptyMessage() {
        return visible(EMPTY).getText();
    }

    boolean hasNoLines() {
        return visibleElements(ROWS).isEmpty();
    }

    private static By rowControl(String name, String control) {
        return By.cssSelector("#js-order-cart .wa-product:has(.wa-column-image a[title='"
                + name + "']) " + control);
    }
}
