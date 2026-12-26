package ru.mospolytech.shopscript;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ComparePage extends ShopPage {
    private static final By NAMES = By.cssSelector("#compare-table thead .name-link");
    private static final By PRICES = By.xpath(
            "//*[@id='compare-table']/tbody/tr[td[1][normalize-space()='Цена']]/td//span"
                    + "[contains(concat(' ', normalize-space(@class), ' '), ' price ')]");

    ComparePage(WebDriver driver) {
        super(driver);
    }

    List<String> productNames() {
        return visibleElements(NAMES).stream().map(WebElement::getText).toList();
    }

    Map<String, BigDecimal> productPrices() {
        List<String> names = productNames();
        List<WebElement> prices = visibleElements(PRICES);
        if (names.size() != prices.size()) {
            throw new IllegalStateException("Число колонок товаров и ячеек цены различается");
        }
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (int index = 0; index < names.size(); index++) {
            result.put(names.get(index), price(prices.get(index).getText()));
        }
        return result;
    }

    void remove(String name) {
        By removeButton = By.xpath("//*[@id='compare-table']//th"
                + "[.//a[@class='name-link' and normalize-space()='" + name + "']]"
                + "//a[@class='compare-remove']");
        click(removeButton);
        wait.until(browser -> !productNames().isEmpty() && !productNames().contains(name));
    }

    String count() {
        return visible(StorefrontPage.COMPARE_COUNT).getText();
    }
}
