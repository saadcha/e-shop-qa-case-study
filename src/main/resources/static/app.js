/* ============================================================
   E-Shop — front de demonstration (appel de l'API REST)
   ============================================================ */

const state = { token: localStorage.getItem("token"), email: localStorage.getItem("email"), role: localStorage.getItem("role") };

/* ---------- Appels API ---------- */
async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (state.token) headers["Authorization"] = "Bearer " + state.token;
  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) return null;
  const body = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(body.message || ("Erreur " + response.status));
  return body;
}

function showMessage(text, isError) {
  const el = document.getElementById("message");
  el.textContent = text;
  el.className = isError ? "error" : "success";
  el.hidden = false;
  clearTimeout(showMessage.timer);
  showMessage.timer = setTimeout(() => (el.hidden = true), 5000);
}

/* ---------- Authentification ---------- */
function setSession(token, email, role) {
  state.token = token; state.email = email; state.role = role;
  localStorage.setItem("token", token);
  localStorage.setItem("email", email);
  localStorage.setItem("role", role);
  renderSession();
  refreshAll();
}

function clearSession() {
  state.token = null; state.email = null; state.role = null;
  localStorage.removeItem("token");
  localStorage.removeItem("email");
  localStorage.removeItem("role");
  renderSession();
}

function renderSession() {
  const loggedIn = Boolean(state.token);
  document.getElementById("auth-section").hidden = loggedIn;
  document.getElementById("shop-section").hidden = !loggedIn;
  document.getElementById("logout-btn").hidden = !loggedIn;
  document.getElementById("user-info").textContent = loggedIn ? (state.email + " (" + state.role + ")") : "";
  document.getElementById("admin-panel").hidden = state.role !== "ADMIN";
}

async function login() {
  try {
    const body = await api("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({
        email: document.getElementById("login-email").value,
        password: document.getElementById("login-password").value
      })
    });
    setSession(body.token, body.email, body.role);
    showMessage("Bienvenue " + body.email + " !", false);
  } catch (error) {
    showMessage(error.message, true);
  }
}

async function register() {
  try {
    const body = await api("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({
        fullName: document.getElementById("reg-fullname").value,
        email: document.getElementById("reg-email").value,
        password: document.getElementById("reg-password").value
      })
    });
    setSession(body.token, body.email, body.role);
    showMessage("Compte cree pour " + body.email, false);
  } catch (error) {
    showMessage(error.message, true);
  }
}

function logout() {
  clearSession();
  showMessage("Deconnexion effectuee", false);
}

/* ---------- Produits ---------- */
async function loadProducts() {
  const page = await api("/api/products?size=50");
  const list = document.getElementById("product-list");
  list.innerHTML = "";
  page.content.forEach((product) => {
    const card = document.createElement("div");
    card.className = "product-card";
    card.setAttribute("data-product-id", product.id);
    card.innerHTML =
      "<h3>" + product.name + "</h3>" +
      "<p class='desc'>" + (product.description || "") + "</p>" +
      "<p class='price'>" + product.price.toFixed(2) + " DH</p>" +
      "<p class='stock'>En stock : " + product.stock + "</p>" +
      "<div class='buy-row'>" +
      "<input class='qty-input' type='number' min='1' value='1' aria-label='quantite'>" +
      "<button type='button' class='add-btn'>Ajouter</button>" +
      "</div>";
    card.querySelector(".add-btn").addEventListener("click", () => {
      const qty = parseInt(card.querySelector(".qty-input").value, 10) || 1;
      addToCart(product.id, qty);
    });
    list.appendChild(card);
  });
}

async function addProduct() {
  try {
    await api("/api/products", {
      method: "POST",
      body: JSON.stringify({
        name: document.getElementById("prod-name").value,
        description: document.getElementById("prod-desc").value,
        price: parseFloat(document.getElementById("prod-price").value),
        stock: parseInt(document.getElementById("prod-stock").value, 10)
      })
    });
    showMessage("Produit ajoute au catalogue", false);
    loadProducts();
  } catch (error) {
    showMessage(error.message, true);
  }
}

/* ---------- Panier ---------- */
async function loadCart() {
  try {
    const cart = await api("/api/cart");
    const box = document.getElementById("cart-items");
    box.innerHTML = "";
    cart.items.forEach((item) => {
      const row = document.createElement("div");
      row.className = "cart-row";
      row.setAttribute("data-item-id", item.id);
      row.innerHTML =
        "<span>" + item.productName + " x" + item.quantity + "</span>" +
        "<span>" + (item.unitPrice * item.quantity).toFixed(2) + " DH</span>" +
        "<button type='button' class='remove-btn danger'>Retirer</button>";
      row.querySelector(".remove-btn").addEventListener("click", () => removeCartItem(item.id));
      box.appendChild(row);
    });
    document.getElementById("cart-total").textContent = cart.total.toFixed(2);
  } catch (error) {
    showMessage(error.message, true);
  }
}

async function addToCart(productId, quantity) {
  try {
    await api("/api/cart/items", {
      method: "POST",
      body: JSON.stringify({ productId, quantity })
    });
    showMessage("Article ajoute au panier", false);
    loadCart();
  } catch (error) {
    showMessage(error.message, true);
  }
}

async function removeCartItem(itemId) {
  try {
    await api("/api/cart/items/" + itemId, { method: "DELETE" });
    loadCart();
  } catch (error) {
    showMessage(error.message, true);
  }
}

async function clearCart() {
  try {
    await api("/api/cart", { method: "DELETE" });
    showMessage("Panier vide", false);
    loadCart();
  } catch (error) {
    showMessage(error.message, true);
  }
}

/* ---------- Commandes ---------- */
async function checkout() {
  try {
    await api("/api/orders", { method: "POST" });
    showMessage("Commande passee avec succes !", false);
    refreshAll();
  } catch (error) {
    showMessage(error.message, true);
  }
}

async function loadOrders() {
  try {
    const orders = await api("/api/orders");
    const box = document.getElementById("orders-list");
    box.innerHTML = "";
    if (orders.length === 0) {
      box.innerHTML = "<p class='desc'>Aucune commande pour le moment.</p>";
      return;
    }
    orders.forEach((order) => {
      const card = document.createElement("div");
      card.className = "order-card";
      let items = "";
      order.items.forEach((item) => {
        items += "<li>" + item.productName + " x" + item.quantity + " &mdash; " + item.unitPrice.toFixed(2) + " DH</li>";
      });
      card.innerHTML =
        "<div class='order-head'><span>Commande #" + order.id + "</span><span>" + order.totalAmount.toFixed(2) + " DH</span></div>" +
        "<div>Statut : " + order.status + "</div><ul>" + items + "</ul>";
      box.appendChild(card);
    });
  } catch (error) {
    showMessage(error.message, true);
  }
}

/* ---------- Utilitaires ---------- */
async function refreshAll() {
  await loadProducts();
  if (state.token) {
    await loadCart();
    await loadOrders();
  }
}

document.getElementById("login-btn").addEventListener("click", login);
document.getElementById("register-btn").addEventListener("click", register);
document.getElementById("logout-btn").addEventListener("click", logout);
document.getElementById("checkout-btn").addEventListener("click", checkout);
document.getElementById("clear-cart-btn").addEventListener("click", clearCart);
document.getElementById("add-product-btn").addEventListener("click", addProduct);

renderSession();
refreshAll();
