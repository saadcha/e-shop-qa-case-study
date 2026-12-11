package com.eshop;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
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
 * Tests de bout en bout (E2E) : pilotent le vrai navigateur Chrome
 * sur le front web embarque de l'application.
 *
 * Exécution : mvn test -Pe2e
 * (exclus du build classique via le groupe "e2e")
 *
 * Fiabilité : chaque interaction (saisie, clic) vérifie son effet
 * et recommence si la page était encore en cours de chargement.
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UiTest {

    @LocalServerPort
    private int port;

    private static WebDriver driver;
    private static WebDriverWait wait;

    /**
     * Un navigateur neuf par test : isole totalement les tests
     * et évite les pertes de saisie liées aux rechargements
     * d'une session Chrome persistante.
     */
    @BeforeEach
    void startFreshBrowserAndResetSession() {
        driver = WebDriverFactory.create();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(baseUrl());
        ((JavascriptExecutor) driver).executeScript("localStorage.clear();");
        waitForAppReady();
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + port;
    }

    /** Attend que le front (app.js) soit réellement prêt. */
    private void waitForAppReady() {
        wait.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
        wait.until(d -> Boolean.TRUE.equals(
                ((JavascriptExecutor) d).executeScript("return typeof register === 'function';")));
    }

    /**
     * Saisit du texte en vérifiant que la valeur est bien prise en compte
     * (jusqu'à 2 tentatives clavier, puis repli JavaScript :
     * certains champs numériques perdent les frappes en headless).
     */
    private void type(By locator, String text) {
        for (int i = 0; i < 2; i++) {
            try {
                WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                el.clear();
                el.sendKeys(text);
                if (text.equals(el.getAttribute("value"))) {
                    return;
                }
            } catch (StaleElementReferenceException e) {
                // la page a changé pendant la saisie : on réessaie
            }
        }
        // Repli : on fixe la valeur via JS et on déclenche les événements attendus par le front
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                el, text);
        if (!text.equals(el.getAttribute("value"))) {
            fail("Saisie perdue dans le champ " + locator + " (y compris via JS)");
        }
    }

    /** Diagnostic lisible : état de la page + capture d'écran en cas d'échec. */
    private String diagnostic() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            ((TakesScreenshot) driver).getScreenshotAs(org.openqa.selenium.OutputType.FILE)
                    .renameTo(new java.io.File("target/e2e-failure.png"));
        } catch (Exception ignore) {
            // capture impossible : le diagnostic texte reste
        }
        return "URL: " + driver.getCurrentUrl()
                + " | message.textContent: " + js.executeScript("return document.getElementById('message').textContent;")
                + " | cart-total.textContent: " + js.executeScript("return document.getElementById('cart-total').textContent;")
                + " | user-info.textContent: " + js.executeScript("return document.getElementById('user-info').textContent;")
                + " | (capture : target/e2e-failure.png)";
    }

    /** Clique sur un bouton et attend un effet ; recommence une fois si besoin. */
    private void clickAndWaitFor(Runnable action, java.util.function.Supplier<Boolean> effect) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                action.run();
                wait.until(d -> effect.get());
                return;
            } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
                if (attempt == 2) {
                    fail("Effet attendu non obtenu apres 2 tentatives. " + diagnostic());
                }
            }
        }
    }

    /** Se connecte via le formulaire de connexion du front. */
    private void login(String email, String password) {
        clickAndWaitFor(
                () -> {
                    type(By.id("login-email"), email);
                    type(By.id("login-password"), password);
                    driver.findElement(By.id("login-btn")).click();
                },
                () -> driver.findElement(By.id("user-info")).getText().contains(email));
    }

    /** Affiche un diagnostic lisible quand l'inscription n'aboutit pas. */
    private String registerDiagnostic() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return "URL: " + driver.getCurrentUrl()
                + " | message.textContent: " + js.executeScript("return document.getElementById('message').textContent;")
                + " | user-info.textContent: " + js.executeScript("return document.getElementById('user-info').textContent;")
                + " | (capture : target/e2e-register-failure.png)";
    }

    @Test
    @Order(1)
    void login_withValidCredentials_showsShop() {
        login("client@eshop.com", "client123");

        assertTrue(driver.findElement(By.id("shop-section")).isDisplayed(),
                "La section boutique doit être visible après connexion");
        assertTrue(driver.findElement(By.id("user-info")).getText().contains("client@eshop.com"));
        assertFalse(driver.findElement(By.id("auth-section")).isDisplayed(),
                "Le formulaire de connexion doit disparaître");
    }

    @Test
    @Order(2)
    void register_newClient_isLoggedInAutomatically() {
        String email = "ui-" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";

        clickAndWaitFor(
                () -> {
                    type(By.id("reg-fullname"), "Client UI");
                    type(By.id("reg-email"), email);
                    type(By.id("reg-password"), "secret123");
                    driver.findElement(By.id("register-btn")).click();
                },
                () -> driver.findElement(By.id("user-info")).getText().contains(email)
                        || driver.findElement(By.id("message")).getText().contains("Inscription"));

        try {
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("user-info"), email));
        } catch (TimeoutException e) {
            try {
                ((TakesScreenshot) driver).getScreenshotAs(org.openqa.selenium.OutputType.FILE)
                        .renameTo(new java.io.File("target/e2e-register-failure.png"));
            } catch (Exception ignore) {
                // capture impossible : le diagnostic texte reste
            }
            fail("Inscription non aboutie. " + registerDiagnostic());
        }

        assertTrue(driver.findElement(By.id("shop-section")).isDisplayed(),
                "Le nouveau client doit être connecté automatiquement");
    }

    @Test
    @Order(3)
    void addToCart_thenCheckout_createsOrderAndEmptiesCart() {
        login("client@eshop.com", "client123");

        // Ajouter 2x "Souris sans fil ergonomique" (349.00 DH) : total attendu 698.00
        String card = "//div[contains(@class,'product-card')][.//h3[contains(text(),'Souris sans fil')]]";
        clickAndWaitFor(
                () -> {
                    // la quantité est tapée via type() : vérifiée et retentée si perdue
                    type(By.xpath(card + "//input[contains(@class,'qty-input')]"), "2");
                    driver.findElement(By.xpath(card + "//button[contains(@class,'add-btn')]")).click();
                },
                () -> driver.findElement(By.id("cart-total")).getText().contains("698.00"));

        // Passer commande : message de succes, panier vide
        // (textes sans accents : insensibles a l'encodage des sources)
        clickAndWaitFor(
                () -> driver.findElement(By.id("checkout-btn")).click(),
                () -> driver.findElement(By.id("message")).getText().contains("Commande pass")
                        || driver.findElement(By.id("cart-total")).getText().contains("0.00"));

        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart-total"), "0.00"));

        // la commande apparaît dans l'historique
        assertFalse(driver.findElement(By.id("orders-list")).getText().contains("Aucune commande"),
                "La commande doit apparaître dans l'historique");
    }

    @Test
    @Order(4)
    void login_withWrongPassword_showsError() {
        type(By.id("login-email"), "client@eshop.com");
        type(By.id("login-password"), "mauvais-mdp");
        driver.findElement(By.id("login-btn")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("message"), "Identifiants invalides"));

        assertTrue(driver.findElement(By.id("auth-section")).isDisplayed(),
                "L'utilisateur doit rester sur le formulaire de connexion");
    }
}
