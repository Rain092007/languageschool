const apiUrl = "/api/languageschool";
const rows = document.querySelector("#lesson-rows");
const emptyState = document.querySelector("#empty-state");
const message = document.querySelector("#server-message");
const form = document.querySelector("#lesson-form");
const idInput = document.querySelector("#lesson-id");
const topicInput = document.querySelector("#lesson-topic");
const formHeading = document.querySelector("#form-heading");
const submitButton = document.querySelector("#submit-button");
const cancelEdit = document.querySelector("#cancel-edit");

let editingId = null;

function showMessage(text, isError = false) {
    message.textContent = text;
    message.classList.toggle("message-error", isError);
    message.classList.toggle("message-success", !isError && Boolean(text));
}

function renderLessons(lessons) {
    rows.replaceChildren();
    emptyState.hidden = lessons.length !== 0;
    for (const lesson of lessons) {
        const row = document.createElement("tr");
        const idCell = document.createElement("td");
        const topicCell = document.createElement("td");
        const actionsCell = document.createElement("td");
        const editButton = document.createElement("button");
        const deleteButton = document.createElement("button");

        idCell.textContent = lesson.id;
        topicCell.textContent = lesson.topic;
        editButton.type = "button";
        editButton.textContent = "Змінити";
        editButton.addEventListener("click", () => beginEdit(lesson));
        deleteButton.type = "button";
        deleteButton.textContent = "Видалити";
        deleteButton.className = "delete-button";
        deleteButton.addEventListener("click", () => deleteLesson(lesson.id));
        actionsCell.className = "actions";
        actionsCell.append(editButton, deleteButton);
        row.append(idCell, topicCell, actionsCell);
        rows.append(row);
    }
}

async function loadLessons() {
    const response = await fetch(apiUrl);
    const result = await response.json();
    if (!response.ok) {
        showMessage(result.message ?? "Не вдалося завантажити заняття.", true);
        return;
    }
    renderLessons(result.lessons);
}

function beginEdit(lesson) {
    editingId = lesson.id;
    idInput.value = lesson.id;
    idInput.readOnly = true;
    topicInput.value = lesson.topic;
    formHeading.textContent = "Виправити заняття";
    submitButton.textContent = "Зберегти";
    cancelEdit.hidden = false;
    topicInput.focus();
}

function resetForm() {
    editingId = null;
    form.reset();
    idInput.readOnly = false;
    formHeading.textContent = "Додати заняття";
    submitButton.textContent = "Додати";
    cancelEdit.hidden = true;
}

async function submitLesson(event) {
    event.preventDefault();
    const lesson = { id: Number(idInput.value), topic: topicInput.value };
    const isEditing = editingId !== null;
    const response = await fetch(isEditing ? `${apiUrl}/${editingId}` : apiUrl, {
        method: isEditing ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(lesson)
    });
    const result = await response.json();
    if (!response.ok) {
        showMessage(result.message ?? "Сервер відхилив запит.", true);
        return;
    }
    showMessage(result.message ?? "Зміни збережено.");
    resetForm();
    await loadLessons();
}

async function deleteLesson(id) {
    if (!window.confirm("Видалити це заняття?")) {
        return;
    }
    const response = await fetch(`${apiUrl}/${id}`, { method: "DELETE" });
    const result = await response.json();
    if (!response.ok) {
        showMessage(result.message ?? "Сервер відхилив запит.", true);
        return;
    }
    showMessage(result.message ?? "Заняття видалено.");
    await loadLessons();
}

form.addEventListener("submit", submitLesson);
cancelEdit.addEventListener("click", resetForm);
loadLessons().catch(() => showMessage("Не вдалося з’єднатися із сервером.", true));
