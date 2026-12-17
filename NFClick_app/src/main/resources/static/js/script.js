"use strict";

// ---------- API ----------

const TABLE_ENDPOINTS = {
  reg_tags_table: "/api/reg-tags",
  operations_table: "/api/operations",
  tags_table: "/api/balances",
  scans_history_table: "/api/scans",
  products: null, // на бэке пока нет
};

async function api(url, options = {}) {
  const response = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  const text = await response.text();
  let body = null;
  if (text) {
    try {
      body = JSON.parse(text);
    } catch {
      body = text;
    }
  }

  if (!response.ok) {
    const message =
      typeof body === "string" && body
        ? body
        : body?.message || `Ошибка сервера (${response.status})`;
    throw new Error(message);
  }

  return body;
}

async function getTableData(tableName) {
  const url = TABLE_ENDPOINTS[tableName];
  if (!url) return [];
  return api(url);
}

// ---------- Таблица ----------

const ISO_DATE = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/;

function formatCell(value) {
  if (value === null || value === undefined) return "";
  if (typeof value === "string" && ISO_DATE.test(value)) {
    return value.replace("T", " ").slice(0, 19);
  }
  return String(value);
}

async function renderTable(tableName) {
  const table = document.querySelector("#data_table");
  const thead = table.querySelector("thead");
  const tbody = table.querySelector("tbody");

  let currentData;
  try {
    currentData = await getTableData(tableName);
  } catch (error) {
    alert(`Не удалось загрузить таблицу: ${error.message}`);
    return;
  }

  thead.textContent = "";
  tbody.textContent = "";

  if (!currentData || currentData.length === 0) {
    const row = tbody.insertRow();
    const cell = row.insertCell();
    cell.textContent = "Нет данных";
    return;
  }

  const columns = Object.keys(currentData[0]);
  const headerRow = thead.insertRow();

  for (const column of columns) {
    const th = document.createElement("th");
    th.scope = "col";
    th.textContent = column;
    headerRow.appendChild(th);
  }

  for (const item of currentData) {
    const row = tbody.insertRow();
    for (const column of columns) {
      row.insertCell().textContent = formatCell(item[column]);
    }
  }
}

// ---------- Элементы страницы ----------

const registrationForm = document.getElementById("registration_form");
const transactionForm = document.getElementById("transaction_form");

const tagUidInput = document.getElementById("tag_uid");
const emailInput = document.getElementById("email_input");
const phoneInput = document.getElementById("phone_input");
const coinsInput = document.getElementById("coins_input");

const unregisterButton = document.getElementById("unregister_button");
const tableSelect = document.getElementById("table_select");
const showButton = document.getElementById("show_button");
const reloadButton = document.getElementById("reload_button");

let currentTable = null;

function refreshCurrentTable() {
  if (currentTable) renderTable(currentTable);
}

// 1. Регистрация метки
async function handleRegister(event) {
  event.preventDefault();

  const payload = {
    tag_uid: tagUidInput.value.trim(),
    user_email: emailInput.value.trim(),
    user_phone: phoneInput.value.trim(),
  };

  if (!payload.tag_uid || !payload.user_email || !payload.user_phone) {
    alert("Заполните все поля регистрации.");
    return;
  }

  try {
    const result = await api("/api/reg-tags", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    alert(`${result.message} (${result.tag_uid})`);
    emailInput.value = "";
    phoneInput.value = "";
    refreshCurrentTable();
  } catch (error) {
    alert(`Ошибка регистрации: ${error.message}`);
  }
}

// 2. Удаление метки
async function handleUnregister() {
  const tagUid = tagUidInput.value.trim();

  if (!tagUid) {
    alert("Введите UID метки для удаления.");
    tagUidInput.focus();
    return;
  }

  if (!window.confirm(`Удалить метку ${tagUid}?`)) return;

  try {
    const result = await api(`/api/reg-tags/${encodeURIComponent(tagUid)}`, {
      method: "DELETE",
    });
    alert(result.message);
    refreshCurrentTable();
  } catch (error) {
    alert(`Ошибка удаления: ${error.message}`);
  }
}

// Общая проверка данных для операций с балансом
function getTransactionData() {
  const tagUid = tagUidInput.value.trim();
  const rawAmount = coinsInput.value.trim();
  const amount = Number(rawAmount);

  if (!tagUid) {
    alert("Введите UID метки в форме регистрации.");
    tagUidInput.focus();
    return null;
  }

  if (!rawAmount || !Number.isInteger(amount) || amount <= 0) {
    alert("Введите количество коинов: целое число больше нуля.");
    coinsInput.focus();
    return null;
  }

  return { tagUid, amount };
}

async function sendOperation(operationType, data) {
  try {
    const result = await api("/api/operations", {
      method: "POST",
      body: JSON.stringify({
        tag_uid: data.tagUid,
        operation_type: operationType,
        operation_count: data.amount,
      }),
    });
    alert(`Готово. Баланс метки ${result.tag_uid}: ${result.op_time_balance}`);
    coinsInput.value = "";
    refreshCurrentTable();
  } catch (error) {
    alert(`Ошибка операции: ${error.message}`);
  }
}

// 3. Добавление коинов
function handleAddCoins(data) {
  return sendOperation("ADD", data);
}

// 4. Списание коинов
function handleWithdrawCoins(data) {
  return sendOperation("SUBTRACT", data);
}

function handleTransaction(event) {
  event.preventDefault();

  const operation = event.submitter?.value;

  if (operation !== "add" && operation !== "get") {
    alert("Выберите операцию кнопкой «Добавить» или «Забрать».");
    return;
  }

  const data = getTransactionData();
  if (!data) return;

  if (operation === "add") {
    handleAddCoins(data);
  } else {
    handleWithdrawCoins(data);
  }
}

// 5. Показ выбранной таблицы
function handleShowTable() {
  currentTable = tableSelect.value;
  renderTable(currentTable);
}

// 6. Обновление ранее выбранной таблицы
function handleReloadTable() {
  if (!currentTable) {
    alert("Сначала выберите таблицу и нажмите «Показать таблицу».");
    return;
  }
  renderTable(currentTable);
}

registrationForm.addEventListener("submit", handleRegister);
unregisterButton.addEventListener("click", handleUnregister);
transactionForm.addEventListener("submit", handleTransaction);
showButton.addEventListener("click", handleShowTable);
reloadButton.addEventListener("click", handleReloadTable);
