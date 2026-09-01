const API = "/api";

// ---------------------------------------------------------------
// Tabs
// ---------------------------------------------------------------
document.querySelectorAll(".tab-btn").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(btn.dataset.tab).classList.add("active");
  });
});

// ---------------------------------------------------------------
// Toast
// ---------------------------------------------------------------
let toastTimer;
function toast(message, type = "success") {
  const el = document.getElementById("toast");
  el.textContent = message;
  el.className = `toast show ${type}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove("show"), 3000);
}

// ---------------------------------------------------------------
// Fetch helper
// ---------------------------------------------------------------
async function api(path, options = {}) {
  const res = await fetch(API + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || "Request failed");
  return data;
}

function escapeHtml(s) {
  return String(s ?? "").replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));
}

// ---------------------------------------------------------------
// Books
// ---------------------------------------------------------------
async function loadBooks(query) {
  const tbody = document.querySelector("#booksTable tbody");
  try {
    const books = await api("/books" + (query ?? ""));
    if (books.length === 0) {
      tbody.innerHTML = `<tr class="empty-row"><td colspan="7">No books found.</td></tr>`;
      return;
    }
    tbody.innerHTML = books.map(b => `
      <tr>
        <td>${escapeHtml(b.id)}</td>
        <td>${escapeHtml(b.title)}</td>
        <td>${escapeHtml(b.author)}</td>
        <td>${escapeHtml(b.genre)}</td>
        <td>${b.quantity}</td>
        <td>${b.availableQuantity}</td>
        <td class="actions">
          <button class="btn small" onclick="editBook('${b.id}')">Edit</button>
          <button class="btn small danger" onclick="deleteBook('${b.id}')">Delete</button>
        </td>
      </tr>`).join("");
  } catch (e) {
    toast(e.message, "error");
  }
}

document.getElementById("addBookForm").addEventListener("submit", async e => {
  e.preventDefault();
  const f = new FormData(e.target);
  try {
    await api("/books", {
      method: "POST",
      body: JSON.stringify({
        title: f.get("title"), author: f.get("author"),
        genre: f.get("genre"), quantity: f.get("quantity"),
      }),
    });
    toast("Book added successfully.");
    e.target.reset();
    loadBooks();
  } catch (err) { toast(err.message, "error"); }
});

document.getElementById("searchBookForm").addEventListener("submit", e => {
  e.preventDefault();
  const f = new FormData(e.target);
  const q = f.get("q").trim();
  if (!q) { loadBooks(); return; }
  loadBooks(`?type=${encodeURIComponent(f.get("type"))}&q=${encodeURIComponent(q)}`);
});
document.getElementById("clearBookSearch").addEventListener("click", () => {
  document.getElementById("searchBookForm").reset();
  loadBooks();
});

window.editBook = async function (id) {
  const title = prompt("New title (leave blank to keep current):");
  const author = prompt("New author (leave blank to keep current):");
  const genre = prompt("New genre (leave blank to keep current):");
  const quantity = prompt("New total quantity (leave blank to keep current):");
  try {
    await api(`/books/${encodeURIComponent(id)}`, {
      method: "PUT",
      body: JSON.stringify({ title, author, genre, quantity: quantity || null }),
    });
    toast("Book updated.");
    loadBooks();
  } catch (err) { toast(err.message, "error"); }
};

window.deleteBook = async function (id) {
  if (!confirm(`Delete book ${id}?`)) return;
  try {
    await api(`/books/${encodeURIComponent(id)}`, { method: "DELETE" });
    toast("Book deleted.");
    loadBooks();
  } catch (err) { toast(err.message, "error"); }
};

// ---------------------------------------------------------------
// Students
// ---------------------------------------------------------------
async function loadStudents(query) {
  const tbody = document.querySelector("#studentsTable tbody");
  try {
    const students = await api("/students" + (query ?? ""));
    if (students.length === 0) {
      tbody.innerHTML = `<tr class="empty-row"><td colspan="3">No students found.</td></tr>`;
      return;
    }
    tbody.innerHTML = students.map(s => `
      <tr>
        <td>${escapeHtml(s.id)}</td>
        <td>${escapeHtml(s.name)}</td>
        <td>${escapeHtml(s.contact)}</td>
      </tr>`).join("");
  } catch (e) {
    toast(e.message, "error");
  }
}

document.getElementById("addStudentForm").addEventListener("submit", async e => {
  e.preventDefault();
  const f = new FormData(e.target);
  try {
    await api("/students", {
      method: "POST",
      body: JSON.stringify({ name: f.get("name"), contact: f.get("contact") }),
    });
    toast("Student registered successfully.");
    e.target.reset();
    loadStudents();
  } catch (err) { toast(err.message, "error"); }
});

document.getElementById("searchStudentForm").addEventListener("submit", e => {
  e.preventDefault();
  const f = new FormData(e.target);
  const q = f.get("q").trim();
  if (!q) { loadStudents(); return; }
  loadStudents(`?type=${encodeURIComponent(f.get("type"))}&q=${encodeURIComponent(q)}`);
});
document.getElementById("clearStudentSearch").addEventListener("click", () => {
  document.getElementById("searchStudentForm").reset();
  loadStudents();
});

// ---------------------------------------------------------------
// Issues
// ---------------------------------------------------------------
async function loadIssues() {
  const tbody = document.querySelector("#issuesTable tbody");
  const activeOnly = document.getElementById("activeOnly").checked;
  try {
    const records = await api("/issues" + (activeOnly ? "?filter=active" : ""));
    if (records.length === 0) {
      tbody.innerHTML = `<tr class="empty-row"><td colspan="7">No issue records found.</td></tr>`;
      return;
    }
    tbody.innerHTML = records.map(r => `
      <tr>
        <td>${escapeHtml(r.id)}</td>
        <td>${escapeHtml(r.bookTitle)} <span style="color:var(--text-dim)">(${escapeHtml(r.bookId)})</span></td>
        <td>${escapeHtml(r.studentName)} <span style="color:var(--text-dim)">(${escapeHtml(r.studentId)})</span></td>
        <td>${escapeHtml(r.issueDate)}</td>
        <td>${escapeHtml(r.returnDate ?? "—")}</td>
        <td>${r.returned ? '<span class="badge good">Returned</span>' : '<span class="badge bad">Active</span>'}</td>
        <td>${r.daysOut}</td>
      </tr>`).join("");
  } catch (e) {
    toast(e.message, "error");
  }
}

document.getElementById("issueForm").addEventListener("submit", async e => {
  e.preventDefault();
  const f = new FormData(e.target);
  try {
    await api("/issues", {
      method: "POST",
      body: JSON.stringify({ bookId: f.get("bookId"), studentId: f.get("studentId") }),
    });
    toast("Book issued successfully.");
    e.target.reset();
    loadIssues();
    loadBooks();
  } catch (err) { toast(err.message, "error"); }
});

document.getElementById("returnForm").addEventListener("submit", async e => {
  e.preventDefault();
  const f = new FormData(e.target);
  try {
    const result = await api(`/issues/${encodeURIComponent(f.get("issueId"))}/return`, { method: "POST" });
    toast(result.fine > 0 ? `Returned. Fine: ${result.fine} units.` : "Returned. No fine.");
    e.target.reset();
    loadIssues();
    loadBooks();
  } catch (err) { toast(err.message, "error"); }
});

document.getElementById("activeOnly").addEventListener("change", loadIssues);

// ---------------------------------------------------------------
// Init
// ---------------------------------------------------------------
loadBooks();
loadStudents();
loadIssues();
