package com.eshop;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests d'integration de l'API REST (RestAssured).
 *
 * Chaque test reference la regle metier verifiee (voir README du projet).
 * Les tests en attente de correction d'un bug connu sont marques
 * @Disabled avec leur identifiant : ils seront reactives apres correction.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiTest {

    @LocalServerPort
    private int port;

    /* ---------- Helpers ---------- */

    private RequestSpecification api() {
        // 127.0.0.1 plutot que localhost : evite les lenteurs de resolution IPv6
        return RestAssured.given().baseUri("http://127.0.0.1").port(port).contentType(ContentType.JSON);
    }

    private String randomEmail() {
        return "qa-" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
    }

    private String registerClient(String email, String password) {
        return api()
                .body(Map.of("email", email, "password", password, "fullName", "QA Client"))
                .post("/api/auth/register")
                .jsonPath().getString("token");
    }

    private String loginAdmin() {
        return api()
                .body(Map.of("email", "admin@eshop.com", "password", "admin123"))
                .post("/api/auth/login")
                .jsonPath().getString("token");
    }

    private void addItem(String token, long productId, int quantity) {
        api().header("Authorization", "Bearer " + token)
                .body(Map.of("productId", productId, "quantity", quantity))
                .post("/api/cart/items")
                .then().statusCode(201);
    }

    /* ---------- AUTH ---------- */

    @Test
    void login_withValidCredentials_returnsJwt() {
        api().body(Map.of("email", "client@eshop.com", "password", "client123"))
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("role", is("CLIENT"));
    }

    @Test
    void login_withWrongPassword_returns401() {
        api().body(Map.of("email", "client@eshop.com", "password", "mauvais"))
                .post("/api/auth/login")
                .then().statusCode(401);
    }

    @Test
    void register_withExistingEmail_returns400() {
        api().body(Map.of("email", "client@eshop.com", "password", "secret123", "fullName", "Doublon"))
                .post("/api/auth/register")
                .then().statusCode(400);
    }

    @Test
    void register_withInvalidEmail_returns400() {
        api().body(Map.of("email", "pas-un-email", "password", "secret123", "fullName", "Test"))
                .post("/api/auth/register")
                .then().statusCode(400);
    }

    /* ---------- PRODUITS ---------- */

    @Test
    void products_listIsPublic_returns200() {
        api().get("/api/products")
                .then()
                .statusCode(200)
                .body("totalElements", greaterThanOrEqualTo(10));
    }

    @Test
    void products_searchByName_returnsMatches() {
        api().queryParam("keyword", "souris")
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("content.name", hasItem("Souris sans fil ergonomique"));
    }

    @Test
    void products_getUnknownId_returns404() {
        api().get("/api/products/99999")
                .then().statusCode(404);
    }

    @Test
    void products_createAsClient_returns403() {
        String token = registerClient(randomEmail(), "secret123");
        api().header("Authorization", "Bearer " + token)
                .body(Map.of("name", "Interdit", "price", 10.0, "stock", 1))
                .post("/api/products")
                .then().statusCode(403);
    }

    @Test
    void products_createAsAdmin_returns201() {
        String name = "Produit QA " + UUID.randomUUID().toString().substring(0, 6);
        api().header("Authorization", "Bearer " + loginAdmin())
                .body(Map.of("name", name, "description", "Cree par test automatisé", "price", 99.9, "stock", 3))
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("name", is(name));
    }

    @Test
    @Disabled("En attente de la resolution du BUG-005 — reactiver apres correction")
    void products_createWithNegativePrice_returns400() {
        // Regle R1 : le prix doit etre strictement positif
        api().header("Authorization", "Bearer " + loginAdmin())
                .body(Map.of("name", "Prix negatif", "price", -50.0, "stock", 1))
                .post("/api/products")
                .then().statusCode(400);
    }

    /* ---------- PANIER ---------- */

    @Test
    void cart_addItem_computesTotalAsQuantityTimesPrice() {
        // Regle R3 : total du panier = somme (prix unitaire x quantite)
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 4L, 2); // Souris sans fil ergonomique : 349.00 x 2

        var cart = api().header("Authorization", "Bearer " + token)
                .get("/api/cart")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertEquals(2, cart.getInt("items[0].quantity"));
        assertEquals(698.00f, cart.getFloat("total"), 0.001f);
    }

    @Test
    void cart_updateQuantity_recomputesTotal() {
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 4L, 1);
        int itemId = api().header("Authorization", "Bearer " + token)
                .get("/api/cart").jsonPath().getInt("items[0].id");

        api().header("Authorization", "Bearer " + token)
                .body(Map.of("productId", 4L, "quantity", 5))
                .put("/api/cart/items/" + itemId)
                .then()
                .statusCode(200);

        float total = api().header("Authorization", "Bearer " + token)
                .get("/api/cart").jsonPath().getFloat("total");
        assertEquals(1745.00f, total, 0.001f);
    }

    @Test
    void cart_removeItem_deletesLine() {
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 4L, 1);
        int itemId = api().header("Authorization", "Bearer " + token)
                .get("/api/cart").jsonPath().getInt("items[0].id");

        api().header("Authorization", "Bearer " + token)
                .delete("/api/cart/items/" + itemId)
                .then().statusCode(204);

        api().header("Authorization", "Bearer " + token)
                .get("/api/cart")
                .then().body("items", empty());
    }

    @Test
    void cart_withoutToken_returns4xx() {
        api().get("/api/cart")
                .then().statusCode(anyOf(is(401), is(403)));
    }

    @Test
    @Disabled("En attente de la resolution du BUG-001 — reactiver apres correction")
    void cart_addItemWithNegativeQuantity_returns400() {
        // Regle R2 : la quantite ajoutee au panier doit etre >= 1
        String token = registerClient(randomEmail(), "secret123");
        api().header("Authorization", "Bearer " + token)
                .body(Map.of("productId", 4L, "quantity", -3))
                .post("/api/cart/items")
                .then().statusCode(400);
    }

    /* ---------- COMMANDES ---------- */

    @Test
    void orders_checkoutWithEmptyCart_returns400() {
        String token = registerClient(randomEmail(), "secret123");
        // GET /api/cart cree le panier (vide) de l'utilisateur
        api().header("Authorization", "Bearer " + token).get("/api/cart").then().statusCode(200);

        api().header("Authorization", "Bearer " + token)
                .post("/api/orders")
                .then().statusCode(400);
    }

    @Test
    void orders_checkoutWithFilledCart_returns201AndEmptiesCart() {
        // Regle R4 : commande creee depuis le panier, puis panier vide
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 4L, 1);

        api().header("Authorization", "Bearer " + token)
                .post("/api/orders")
                .then()
                .statusCode(201)
                .body("status", is("PENDING"))
                .body("items.size()", is(1));

        api().header("Authorization", "Bearer " + token)
                .get("/api/cart")
                .then().body("items", empty());
    }

    @Test
    void orders_list_returnsOnlyOwnOrders() {
        // Regle R7 : un client ne voit que ses propres commandes
        String emailA = randomEmail();
        String tokenA = registerClient(emailA, "secret123");
        addItem(tokenA, 4L, 1);
        api().header("Authorization", "Bearer " + tokenA).post("/api/orders").then().statusCode(201);

        String tokenB = registerClient(randomEmail(), "secret123");
        api().header("Authorization", "Bearer " + tokenB)
                .get("/api/orders")
                .then()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    @Disabled("En attente de la resolution du BUG-002 — reactiver apres correction")
    void orders_checkout_computesTotalAsQuantityTimesPrice() {
        // Regle R5 : total de la commande = somme (prix unitaire x quantite)
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 4L, 3); // 349.00 x 3 = 1047.00

        float totalAmount = api().header("Authorization", "Bearer " + token)
                .post("/api/orders")
                .then()
                .statusCode(201)
                .extract().jsonPath().getFloat("totalAmount");
        assertEquals(1047.00f, totalAmount, 0.001f);
    }

    @Test
    @Disabled("En attente de la resolution du BUG-003 — reactiver apres correction")
    void orders_checkoutDecrementsStock() {
        // Regle R6 : le stock est decremente apres validation de la commande
        String token = registerClient(randomEmail(), "secret123");
        int stockBefore = api().get("/api/products/4").jsonPath().getInt("stock");

        addItem(token, 4L, 2);
        api().header("Authorization", "Bearer " + token).post("/api/orders").then().statusCode(201);

        api().get("/api/products/4")
                .then().body("stock", is(stockBefore - 2));
    }

    @Test
    @Disabled("En attente de la resolution du BUG-003 — reactiver apres correction")
    void orders_checkoutBeyondStock_returns400() {
        // Regle R6 : le stock disponible doit etre suffisant
        String token = registerClient(randomEmail(), "secret123");
        addItem(token, 1L, 500); // produit 1 : stock = 12
        api().header("Authorization", "Bearer " + token)
                .post("/api/orders")
                .then().statusCode(400);
    }

    @Test
    @Disabled("En attente de la resolution du BUG-004 — reactiver apres correction")
    void orders_detailOfAnotherUser_returns404() {
        // Regle R7 : un client ne peut consulter que ses propres commandes
        String tokenA = registerClient(randomEmail(), "secret123");
        addItem(tokenA, 4L, 1);
        int orderId = api().header("Authorization", "Bearer " + tokenA)
                .post("/api/orders").jsonPath().getInt("id");

        String tokenB = registerClient(randomEmail(), "secret123");
        api().header("Authorization", "Bearer " + tokenB)
                .get("/api/orders/" + orderId)
                .then().statusCode(404);
    }
}
