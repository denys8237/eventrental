const tableBody = document.getElementById("positions");
const emptyMessage = document.getElementById("empty");
const message = document.getElementById("message");
const form = document.getElementById("positionForm");
const codeInput = document.getElementById("equipmentCode");
const nameInput = document.getElementById("equipmentName");
const quantityInput = document.getElementById("requestedQuantity");
const statusInput = document.getElementById("availabilityStatus");
const submitButton = document.getElementById("submitButton");
const cancelButton = document.getElementById("cancelButton");
const formTitle = document.getElementById("formTitle");
let editCode = null;

function showMessage(text, kind) {
  message.textContent = text;
  message.className = "message" + (kind ? " message-" + kind : "");
}

async function readPositions() {
  try {
    const response = await fetch("/api/EventRental");
    const data = await response.json();
    if (!response.ok) {
      showMessage(data.message || "Не вдалося прочитати дані.", "error");
      return;
    }
    renderPositions(data.positions);
  } catch (error) {
    showMessage("Не вдалося прочитати дані.", "error");
  }
}

function renderPositions(positions) {
  tableBody.replaceChildren();
  emptyMessage.hidden = positions.length !== 0;

  for (const position of positions) {
    const row = document.createElement("tr");
    appendText(row, position.equipmentCode);
    appendText(row, position.equipmentName);
    appendText(row, position.requestedQuantity);
    appendText(row, position.availabilityStatus);

    const actions = document.createElement("td");
    const edit = document.createElement("button");
    edit.type = "button";
    edit.textContent = "Змінити";
    edit.addEventListener("click", () => startEdit(position));
    const remove = document.createElement("button");
    remove.type = "button";
    remove.className = "delete-button";
    remove.textContent = "Видалити";
    remove.addEventListener("click", () => deletePosition(position.equipmentCode));
    actions.append(edit, remove);
    row.append(actions);
    tableBody.append(row);
  }
}

function appendText(row, value) {
  const cell = document.createElement("td");
  cell.textContent = String(value);
  row.append(cell);
}

function startEdit(position) {
  editCode = position.equipmentCode;
  codeInput.value = position.equipmentCode;
  codeInput.disabled = true;
  nameInput.value = position.equipmentName;
  quantityInput.value = String(position.requestedQuantity);
  statusInput.value = position.availabilityStatus;
  formTitle.textContent = "Виправити позицію";
  submitButton.textContent = "Зберегти";
  cancelButton.hidden = false;
  showMessage("", "");
}

function resetForm() {
  editCode = null;
  form.reset();
  codeInput.disabled = false;
  formTitle.textContent = "Додати позицію";
  submitButton.textContent = "Додати";
  cancelButton.hidden = true;
}

cancelButton.addEventListener("click", resetForm);

form.addEventListener("submit", async event => {
  event.preventDefault();
  const quantityText = quantityInput.value;
  let quantity = quantityText;
  if (/^\d+$/.test(quantityText)) {
    const parsedQuantity = Number(quantityText);
    if (Number.isSafeInteger(parsedQuantity)) {
      quantity = parsedQuantity;
    }
  } else {
    quantity = quantityText;
  }

  const body = {
    equipmentName: nameInput.value,
    requestedQuantity: quantity,
    availabilityStatus: statusInput.value
  };
  if (!editCode) {
    body.equipmentCode = codeInput.value;
  } else {
    body.equipmentCode = editCode;
  }

  let url = "/api/EventRental";
  let method = "POST";
  if (editCode) {
    url += "/" + encodeURIComponent(editCode);
    method = "PUT";
  }

  try {
    const response = await fetch(url, {
      method,
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify(body)
    });
    const data = await response.json();
    showMessage(data.message || "", response.ok ? "success" : "error");
    if (response.ok) {
      resetForm();
      await readPositions();
    }
  } catch (error) {
    showMessage("Не вдалося змінити дані.", "error");
  }
});

async function deletePosition(equipmentCode) {
  try {
    const response = await fetch("/api/EventRental/" + encodeURIComponent(equipmentCode), {
      method: "DELETE"
    });
    const data = await response.json();
    showMessage(data.message || "", response.ok ? "success" : "error");
    if (response.ok) {
      if (editCode === equipmentCode) resetForm();
      await readPositions();
    }
  } catch (error) {
    showMessage("Не вдалося змінити дані.", "error");
  }
}

readPositions();
