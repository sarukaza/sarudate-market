const itemList = document.getElementById("item-list");
const resultCount = document.getElementById("result-count");
const reloadButton = document.getElementById("reload-button");
const itemTemplate = document.getElementById("item-template");

const openLoginButton = document.getElementById("open-login");
const logoutButton = document.getElementById("logout-button");
const userLabel = document.getElementById("user-label");
const authDialog = document.getElementById("auth-dialog");
const authForm = document.getElementById("auth-form");
const authTitle = document.getElementById("auth-title");
const authMessage = document.getElementById("auth-message");
const usernameField = document.getElementById("username-field");
const usernameInput = document.getElementById("username");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const authSubmit = document.getElementById("auth-submit");
const authSwitch = document.getElementById("auth-switch");
const authClose = document.getElementById("auth-close");

const TOKEN_KEY = "sarudate_token";
const EMAIL_KEY = "sarudate_email";
let authMode = "login";

const yenFormatter = new Intl.NumberFormat("ja-JP", {
    style: "currency",
    currency: "JPY",
    maximumFractionDigits: 0
});

/* ---------- 認証 ---------- */

function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

function saveAuth(token, email) {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(EMAIL_KEY, email);
}

function clearAuth() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EMAIL_KEY);
}

function updateAuthView() {
    const loggedIn = Boolean(getToken());
    userLabel.hidden = !loggedIn;
    userLabel.textContent = loggedIn ? (localStorage.getItem(EMAIL_KEY) || "") : "";
    openLoginButton.hidden = loggedIn;
    logoutButton.hidden = !loggedIn;
}

function setAuthMode(mode) {
    authMode = mode;
    const isRegister = mode === "register";
    authTitle.textContent = isRegister ? "新規登録" : "ログイン";
    authSubmit.textContent = isRegister ? "登録する" : "ログインする";
    authSwitch.textContent = isRegister ? "ログインはこちら" : "新規登録はこちら";
    usernameField.hidden = !isRegister;
    usernameInput.required = isRegister;
    passwordInput.autocomplete = isRegister ? "new-password" : "current-password";
    authMessage.textContent = "";
}

async function submitAuth(event) {
    event.preventDefault();
    authMessage.textContent = "";
    authSubmit.disabled = true;

    const isRegister = authMode === "register";
    const body = {
        email: emailInput.value.trim(),
        password: passwordInput.value
    };
    if (isRegister) {
        body.username = usernameInput.value.trim();
    }

    try {
        const response = await fetch(isRegister ? "/api/auth/register" : "/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.json();
        saveAuth(data.token, body.email);
        authForm.reset();
        authDialog.close();
        updateAuthView();
        loadItems();
    } catch (error) {
        console.error("認証に失敗しました。", error);
        authMessage.textContent = isRegister
            ? "登録できませんでした。入力内容を確認してください。同じメールアドレスは使えません。"
            : "ログインできませんでした。メールアドレスとパスワードを確認してください。";
    } finally {
        authSubmit.disabled = false;
    }
}

openLoginButton.addEventListener("click", () => {
    setAuthMode("login");
    authDialog.showModal();
});
authSwitch.addEventListener("click", () => {
    setAuthMode(authMode === "login" ? "register" : "login");
});
authClose.addEventListener("click", () => authDialog.close());
authForm.addEventListener("submit", submitAuth);
logoutButton.addEventListener("click", () => {
    clearAuth();
    updateAuthView();
    loadItems();
});

/* ---------- 商品一覧 ---------- */

function displayDate(dateText) {
    if (!dateText) return "";
    return new Intl.DateTimeFormat("ja-JP", {
        year: "numeric",
        month: "numeric",
        day: "numeric"
    }).format(new Date(dateText));
}

function showMessage(message, isError = false) {
    itemList.replaceChildren();
    const element = document.createElement("p");
    element.className = isError ? "message error" : "message";
    element.textContent = message;
    itemList.append(element);
}

function createItemCard(item) {
    const card = itemTemplate.content.cloneNode(true);
    const isSold = item.status === "SOLD";

    card.querySelector(".status").textContent = isSold ? "売却済み" : "出品中";
    card.querySelector(".status").classList.toggle("sold", isSold);
    card.querySelector(".created-at").textContent = displayDate(item.createdAt);
    card.querySelector(".title").textContent = item.title;
    card.querySelector(".description").textContent = item.description || "商品の説明はありません。";
    card.querySelector(".price").textContent = yenFormatter.format(item.price);
    return card;
}

// トークンがあれば付けて取得する。無効なトークンで弾かれたら、破棄して付けずにやり直す
async function fetchItems() {
    const token = getToken();
    const headers = token ? { Authorization: `Bearer ${token}` } : {};
    let response = await fetch("/api/items", { headers });

    if (token && (response.status === 401 || response.status === 403)) {
        clearAuth();
        updateAuthView();
        response = await fetch("/api/items");
    }
    return response;
}

async function loadItems() {
    reloadButton.disabled = true;
    reloadButton.textContent = "更新中...";
    resultCount.textContent = "";
    showMessage("商品を読み込んでいます...");

    try {
        const response = await fetchItems();
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const items = await response.json();
        itemList.replaceChildren();

        if (items.length === 0) {
            resultCount.textContent = "0件の商品";
            showMessage("現在、出品中の商品はありません。");
            return;
        }

        resultCount.textContent = `${items.length}件の商品`;
        items.forEach((item) => itemList.append(createItemCard(item)));
    } catch (error) {
        console.error("商品一覧の取得に失敗しました。", error);
        showMessage("商品一覧を取得できませんでした。アプリケーションとデータベースの設定を確認してください。", true);
    } finally {
        reloadButton.disabled = false;
        reloadButton.textContent = "更新する";
    }
}

reloadButton.addEventListener("click", loadItems);
updateAuthView();
loadItems();