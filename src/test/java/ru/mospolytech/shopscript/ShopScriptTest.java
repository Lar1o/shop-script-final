package ru.mospolytech.shopscript;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import ru.mospolytech.shopscript.model.CartLine;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ShopScriptTest {
    private static final String URL = "https://demo1-ru.webasyst.com/";
    private static final String TOASTER = "Тостер";
    private static final String COFFEE = "Кофе-машина";
    private static final String EMPTY_QUERY = "zzq-shop-no-match-73916";

    private ChromeDriver driver;
    private StorefrontPage shop;

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,1000", "--lang=ru-RU",
                "--disk-cache-size=16777216");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(55));
        System.out.println("Chrome " + driver.getCapabilities().getBrowserVersion());
        shop = new StorefrontPage(driver);
        shop.open(URL);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-01. Поиск существующего товара")
    void tc01SearchFindsToaster() {
        shop.search(TOASTER);
        shop.waitForProduct(TOASTER);
        List<String> results = shop.productNames();

        assertTrue(results.contains(TOASTER), "В выдаче должна быть карточка тостера");
        System.out.println("TC-01 | Карточки поиска: " + results);
    }

    @Test
    @DisplayName("TC-02. Поиск без совпадений")
    void tc02ShowsEmptySearch() {
        shop.search(EMPTY_QUERY);
        String message = shop.emptySearchMessage();

        assertEquals("Не найдено ни одного товара.", message);
        assertTrue(shop.productNames().isEmpty(), "Выдача должна быть пустой");
        System.out.println("TC-02 | " + message + " Карточек: 0");
    }

    @Test
    @DisplayName("TC-03. Переход в подкатегорию")
    void tc03OpensSmallAppliancesCategory() {
        shop.openSmallAppliances();
        shop.waitForProduct(COFFEE);
        String heading = shop.heading();

        assertEquals("Мелкая техника для кухни", heading);
        assertTrue(shop.productNames().contains(COFFEE));
        System.out.printf("TC-03 | Раздел «%s», товар «%s» найден%n", heading, COFFEE);
    }

    @Test
    @DisplayName("TC-04. Карточка товара")
    void tc04ShowsProductPriceAndColor() {
        BigDecimal listedPrice = shop.cardPrice(TOASTER);
        ProductPage product = shop.openProduct(TOASTER);
        BigDecimal actualPrice = product.currentPrice();
        String color = product.color();

        assertEquals(TOASTER, product.heading());
        assertEquals(listedPrice, actualPrice, "Цена в карточке и на витрине должна совпадать");
        assertEquals("серебро", color);
        System.out.printf("TC-04 | %s, цена %s ₽, цвет %s%n", TOASTER, actualPrice, color);
    }

    @Test
    @DisplayName("TC-05. Сравнение двух товаров")
    void tc05ComparesTwoProducts() {
        Map<String, BigDecimal> listedPrices = Map.of(
                TOASTER, shop.cardPrice(TOASTER), COFFEE, shop.cardPrice(COFFEE));
        ComparePage comparison = openTwoProductComparison();
        Map<String, BigDecimal> displayedPrices = comparison.productPrices();

        assertEquals("Сравнить товары", comparison.heading());
        assertEquals(2, comparison.productNames().size());
        assertEquals(listedPrices, displayedPrices);
        System.out.println("TC-05 | Колонки и цены в рублях: " + displayedPrices);
    }

    @Test
    @DisplayName("TC-06. Удаление из сравнения")
    void tc06RemovesCoffeeMachineFromComparison() {
        ComparePage comparison = openTwoProductComparison();
        comparison.remove(COFFEE);

        assertEquals(List.of(TOASTER), comparison.productNames());
        assertEquals("1", comparison.count());
        System.out.println("TC-06 | Остался Тостер, счётчик: 1");
    }

    @Test
    @DisplayName("TC-07. Добавление одного товара")
    void tc07AddsToasterToCart() {
        ProductPage product = shop.openProduct(TOASTER);
        BigDecimal expectedPrice = product.currentPrice();
        product.addToCart();
        CartPage cart = product.openCart();
        List<CartLine> lines = cart.lines(1);

        assertEquals(List.of(new CartLine(TOASTER, 1, expectedPrice)), lines);
        System.out.println("TC-07 | " + lines);
    }

    @Test
    @DisplayName("TC-08. Добавление двух разных товаров")
    void tc08AddsTwoDifferentProductsToCart() {
        Set<CartLine> expected = Set.of(
                new CartLine(TOASTER, 1, shop.cardPrice(TOASTER)),
                new CartLine(COFFEE, 1, shop.cardPrice(COFFEE)));
        shop.addToCart(TOASTER);
        shop.addToCart(COFFEE);
        List<CartLine> lines = shop.openCart().lines(2);

        assertEquals(expected, Set.copyOf(lines));
        System.out.println("TC-08 | " + lines);
    }

    @Test
    @DisplayName("TC-09. Пересчёт при изменении количества")
    void tc09RecalculatesCartWhenQuantityIncreases() {
        CartPage cart = openCartWithToaster();
        CartLine initial = cart.lines(1).get(0);
        assertEquals(TOASTER, initial.name());
        assertEquals(1, initial.quantity());
        BigDecimal expectedTotal = initial.unitPrice().multiply(BigDecimal.valueOf(2));

        cart.increaseQuantity(TOASTER);
        cart.waitForSubtotal(expectedTotal);

        assertEquals(new CartLine(TOASTER, 2, initial.unitPrice()), cart.lines(1).get(0));
        assertEquals(expectedTotal, cart.lineTotal(TOASTER));
        assertEquals(expectedTotal, cart.subtotal());
        System.out.printf("TC-09 | %s ₽ × 2, строка и подытог: %s ₽%n",
                initial.unitPrice(), cart.subtotal());
    }

    @Test
    @DisplayName("TC-10. Удаление последнего товара")
    void tc10RemovesLastProductFromCart() {
        CartPage cart = openCartWithToaster();
        cart.removeAndConfirm(TOASTER);
        String message = cart.emptyMessage();

        assertEquals("В вашей корзине пусто", message);
        assertTrue(cart.hasNoLines());
        System.out.println("TC-10 | " + message + ". Строк: 0");
    }

    private ComparePage openTwoProductComparison() {
        shop.addToComparison(TOASTER, 1);
        shop.addToComparison(COFFEE, 2);
        return shop.openComparison();
    }

    private CartPage openCartWithToaster() {
        shop.addToCart(TOASTER);
        return shop.openCart();
    }
}
