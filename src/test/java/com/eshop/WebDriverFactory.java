package com.eshop;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Fabrique de WebDriver pour les tests E2E.
 *
 * Strategie :
 *  - si les variables d'environnement CHROME_BINARY / CHROMEDRIVER sont
 *    definies, elles sont utilisees (environnement sans Chrome installe,
 *    par exemple un conteneur avec un Chrome for Testing telecharge) ;
 *  - sinon, Selenium Manager resout automatiquement le navigateur et le
 *    driver (poste de developpement, GitHub Actions).
 *
 * Chrome tourne toujours en mode headless (sans interface graphique).
 */
public final class WebDriverFactory {

    private WebDriverFactory() {
    }

    public static WebDriver create() {
        String chromeBinary = System.getenv("CHROME_BINARY");
        String chromeDriver = System.getenv("CHROMEDRIVER");

        if (chromeDriver != null && !chromeDriver.isBlank()) {
            System.setProperty("webdriver.chrome.driver", chromeDriver);
        }

        ChromeOptions options = new ChromeOptions();
        if (chromeBinary != null && !chromeBinary.isBlank()) {
            options.setBinary(chromeBinary);
        }
        options.addArguments(
                "--headless=new",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1400,1000");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        // Timeouts de securite : evitent qu'un test reste bloque indefiniment
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        return driver;
    }
}
