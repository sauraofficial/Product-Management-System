// Confirm deletion before the existing POST form is submitted.
const dialog = document.getElementById("delete-dialog");
let pendingForm = null;

document.querySelectorAll(".delete-form").forEach(form => {
    form.addEventListener("submit", event => {
        const name = form.dataset.name;
        if (!dialog || typeof dialog.showModal !== "function") {
            if (!window.confirm("Delete " + name + "?")) event.preventDefault();
            return;
        }
        event.preventDefault();
        pendingForm = form;
        document.getElementById("delete-message").textContent =
            "Are you sure you want to remove " + name + "? This cannot be undone.";
        dialog.showModal();
        document.getElementById("cancel-delete").focus();
    });
});

document.getElementById("cancel-delete").addEventListener("click", () => dialog.close());
document.getElementById("confirm-delete").addEventListener("click", () => {
    const form = pendingForm;
    dialog.close();
    if (form) form.submit();
});
dialog.addEventListener("close", () => { pendingForm = null; });
