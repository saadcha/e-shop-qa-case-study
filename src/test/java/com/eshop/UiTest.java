package com.eshop;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests E2E (Selenium) : parcourent le vrai front web (index.html)
 * comme le ferait un utilisateur.
 *
 * Lances avec le profil Maven dedie : mvn test -Pe2e
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("e2e")
class UiTest {

    @LocalServerPort
    private int port;

    private static WebDriver driver;
    private static WebDriverWait wait;

    @BeforeAll
    static void startBrowser() {
        driver = WebDriverFactory.create();
        // Attente genereuse : les runners CI peuvent etre lents
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    @AfterAll
    static void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void resetSession() {
        driver.get(baseUrl());
        ((JavascriptExecutor) driver).executeScript("localStorage.clear();");
        driver.get(baseUrl());
        waitForAppReady();
    }

    /** Attend que le front (app.js) soit reellement executable. */
    private void waitForAppReady() {
        wait.until(d -> Boolean.TRUE.equals(
                ((JavascriptExecutor) d).executeScript("return typeof register === 'function';")));
    }

    private String baseUrl() {
        // 127.0.0.1 : evite les problemes potentiels de resolution IPv6
        return "http://127.0.0.1:" + port + "/";
    }

    private void login(String email, String password) {
        waitForAppReady();
        driver.findElement(By.id("login-email")).clear();
        driver.findElement(By.id("login-email")).sendKeys(email);
        driver.findElement(By.id("login-password")).clear();
        driver.findElement(By.id("login-password")).sendKeys(password);
        driver.findElement(By.id("login-btn")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("user-info"), email));
    }

    /* ---------- Scenarios ---------- */

    @Test
    void login_withValidCredentials_showsShop() {
        login("client@eshop.com", "client123");

        assertTrue(driver.findElement(By.id("shop-section")).isDisplayed());
        assertFalse(driver.findElement(By.id("product-list")).getText().isBlank(),
                "Le catalogue doit afficher des produits");
    }

    @Test
    void register_newClient_isLoggedInAutomatically() {
        String email = "ui-" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";

        driver.findElement(By.id("reg-fullname")).clear();
        driver.findElement(By.id("reg-fullname")).sendKeys("Client UI");
        driver.findElement(By.id("reg-email")).clear();
        driver.findElement(By.id("reg-email")).sendKeys(email);
        driver.findElement(By.id("reg-password")).clear();
        driver.findElement(By.id("reg-password")).sendKeys("secret123");

        // Verifie que les saisies sont bien arrivees dans le DOM avant de cliquer
        JavascriptExecutor js = (JavascriptExecutor) driver;
        assertEquals("Client UI", js.executeScript("return document.getElementById('reg-fullname').value;"),
                "La saisie du nom n'est pas arrivee dans le champ");
        assertEquals(email, js.executeScript("return document.getElementById('reg-email').value;"),
                "La saisie de l'email n'est pas arrivee dans le champ");
        assertEquals("secret123", js.executeScript("return document.getElementById('reg-password').value;"),
                "La saisie du mot de passe n'est pas arrivee dans le champ");

        driver.findElement(By.id("register-btn")).click();

        try {
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("user-info"), email));
        } catch (TimeoutException e) {
            // Diagnostic complet : lit le textContent (visible OU masque) + capture d'ecran
            String messageText = String.valueOf(
                    ((JavascriptExecutor) driver).executeScript(
                            "return document.getElementById('message').textContent;"));
            String userInfoText = String.valueOf(
                    ((JavascriptExecutor) driver).executeScript(
                            "return document.getElementById('user-info').textContent;"));
            java.io.File screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.FILE);
            screenshot.renameTo(new java.io.File("target/e2e-register-failure.png"));
            fail("Inscription non aboutie. URL: " + driver.getCurrentUrl()
                    + " | message.textContent: '" + messageText + "'"
                    + " | user-info.textContent: '" + userInfoText + "'"
                    + " | (capture : target/e2e-register-failure.png)");
        }
        assertTrue(driver.findElement(By.id("shop-section")).isDisplayed());
    }

    @Test
    void addToCart_thenCheckout_createsOrderAndEmptiesCart() {
        login("client@eshop.com", "client123");

        // Ajouter 2x "Souris sans fil ergonomique" (349.00 DH) au panier
        WebElement card = driver.findElement(By.xpath(
                "//div[contains(@class,'product-card')][.//h3[contains(text(),'Souris sans fil')]]"));
        WebElement qty = card.findElement(By.className("qty-input"));
        qty.clear();
        qty.sendKeys("2");
        card.findElement(By.className("add-btn")).click();

        // Le total du panier respecte la regle R3 (prix x quantite)
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart-total"), "698.00"));

        // Passer commande : message de succes, panier vide, commande visible
        driver.findElement(By.id("checkout-btn")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("message"), "Commande passee"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart-total"), "0.00"));
        assertFalse(driver.findElement(By.id("orders-list")).getText().contains("Aucune commande"),
                "La commande doit apparaitre dans l'historique");
    }

    @Test
    void login_withWrongPassword_showsError() {
        driver.findElement(By.id("login-email")).clear();
        driver.findElement(By.id("login-email")).sendKeys("client@eshop.com");
        driver.findElement(By.id("login-password")).clear();
        driver.findElement(By.id("login-password")).sendKeys("mauvais-mot-de-passe");
        driver.findElement(By.id("login-btn")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("message"), "Identifiants invalides"));
        assertTrue(driver.findElement(By.id("auth-section")).isDisplayed(),
                "L'utilisateur ne doit pas etre connecte");
    }
}
