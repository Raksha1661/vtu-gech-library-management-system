/**
 * Shared Client-Side Utilities for VTU GECH Library Management System
 * Handles API requests, Dark Mode persistence, Role Session Guards, Toasts & Sidebar UI.
 */

(function initThemeOnLoad() {
    if (localStorage.getItem("vtu_gech_dark_mode") === "true") {
        document.body.classList.add("dark-mode");
    }
})();

document.addEventListener("DOMContentLoaded", () => {
    const toggleBtn = document.getElementById("darkModeToggle");
    if (toggleBtn) {
        updateDarkIcon(toggleBtn);
        toggleBtn.addEventListener("click", () => {
            document.body.classList.toggle("dark-mode");
            const isDark = document.body.classList.contains("dark-mode");
            localStorage.setItem("vtu_gech_dark_mode", String(isDark));
            updateDarkIcon(toggleBtn);
        });
    }

    checkDbHealth();
    loadSessionState();
});

function updateDarkIcon(btn) {
    const isDark = document.body.classList.contains("dark-mode");
    btn.innerHTML = isDark ? '<i class="bi bi-sun-fill text-warning"></i>' : '<i class="bi bi-moon-stars-fill"></i>';
}

async function apiFetch(url, options = {}) {
    const config = {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        credentials: "same-origin",
        ...options
    };
    const response = await fetch(url, config);
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.message || data.error || `Request failed (${response.status})`);
    }
    return data;
}

async function checkDbHealth() {
    const badge = document.getElementById("dbStatusBadge");
    if (!badge) return;
    try {
        const res = await apiFetch("/api/dashboard/health");
        if (res.databaseConnected) {
            badge.className = "badge bg-success";
            badge.textContent = "MySQL Connected";
        } else {
            badge.className = "badge bg-danger";
            badge.textContent = "MySQL Disconnected";
        }
    } catch {
        badge.className = "badge bg-warning text-dark";
        badge.textContent = "Server Offline";
    }
}

async function loadSessionState() {
    try {
        const session = await apiFetch("/api/auth/session");
        const navAuth = document.getElementById("navAuthArea");
        if (navAuth && session.authenticated) {
            const dashUrl = session.role === "STUDENT" ? "student-dashboard.html"
                : (session.role === "TEACHER" ? "teacher-dashboard.html" : "librarian-dashboard.html");
            navAuth.innerHTML = `
                <div class="d-flex align-items-center gap-2">
                    <a href="${dashUrl}" class="btn btn-gold btn-sm fw-semibold">
                        <i class="bi bi-speedometer2 me-1"></i>${escapeHtml(session.userName || session.role)}
                    </a>
                    <button onclick="logoutUser()" class="btn btn-outline-light btn-sm" title="Logout">
                        <i class="bi bi-box-arrow-right"></i>
                    </button>
                </div>`;
        }
        return session;
    } catch {
        return { authenticated: false };
    }
}

async function requireRole(expectedRole) {
    try {
        const session = await apiFetch("/api/auth/session");
        if (!session.authenticated || session.role !== expectedRole) {
            window.location.href = "login.html";
            return null;
        }
        return session;
    } catch {
        window.location.href = "login.html";
        return null;
    }
}

async function logoutUser() {
    let wasStudent = false;
    try {
        const session = await apiFetch("/api/auth/session");
        if (session && session.authenticated && session.role === "STUDENT") {
            wasStudent = true;
            sessionStorage.setItem("logout_student_id", session.userId || "STUDENT");
            sessionStorage.setItem("logout_student_name", session.userName || "GECH Student");
        }
        await apiFetch("/api/auth/logout", { method: "POST" });
    } catch (e) {
        console.warn(e);
    }
    window.location.href = wasStudent ? "feedback.html" : "login.html";
}

function initSidebarToggle() {
    const btn = document.getElementById("sidebarToggle");
    const sidebar = document.getElementById("sidebar");
    if (btn && sidebar) {
        btn.addEventListener("click", () => sidebar.classList.toggle("open"));
    }
}

function statusBadge(status) {
    const map = {
        PENDING: "bg-warning text-dark",
        RESERVED: "bg-info text-dark",
        ISSUED: "bg-primary",
        RETURNED: "bg-success",
        REJECTED: "bg-danger"
    };
    const cls = map[status] || "bg-secondary";
    return `<span class="badge ${cls}">${escapeHtml(status)}</span>`;
}

function escapeHtml(text) {
    if (text === null || text === undefined) return "";
    return String(text)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function showToast(message, type = "info") {
    let container = document.getElementById("toastContainer");
    if (!container) {
        container = document.createElement("div");
        container.id = "toastContainer";
        container.className = "toast-container position-fixed bottom-0 end-0 p-3";
        container.style.zIndex = "1080";
        document.body.appendChild(container);
    }
    const bgMap = { success: "text-bg-success", danger: "text-bg-danger", warning: "text-bg-warning", info: "text-bg-primary" };
    const el = document.createElement("div");
    el.className = `toast align-items-center ${bgMap[type] || "text-bg-primary"} border-0`;
    el.innerHTML = `
        <div class="d-flex">
            <div class="toast-body fw-semibold">${escapeHtml(message)}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>`;
    container.appendChild(el);
    const toast = new bootstrap.Toast(el, { delay: 3800 });
    toast.show();
    el.addEventListener("hidden.bs.toast", () => el.remove());
}
