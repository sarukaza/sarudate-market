const itemList = document.getElementById("item-list");
const resultCount = document.getElementById("result-count");
const reloadButton = document.getElementById("reload-button");
const itemTemplate = document.getElementById("item-template");

const yenFormatter = new Intl.NumberFormat("ja-JP", {
    style: "currency",
    currency: "JPY",
    maximumFractionDigits: 0
});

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

async function loadItems() {
    reloadButton.disabled = true;
    reloadButton.textContent = "更新中...";
    resultCount.textContent = "";
    showMessage("商品を読み込んでいます...");

    try {
        const response = await fetch("/api/items");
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
loadItems();
