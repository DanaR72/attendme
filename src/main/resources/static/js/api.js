const API = (() => {
    const TOKEN_KEY = "attendme.token";
    const USER_KEY = "attendme.user";

    const HOME = { STUDENT: "/student/checkin.html", INSTRUCTOR: "/instructor/sections.html", ADMIN: "/admin/dashboard.html" };

    const NAV = {
        STUDENT: [["/student/checkin.html", "تسجيل الحضور"], ["/student/attendance.html", "سجل حضوري"]],
        INSTRUCTOR: [["/instructor/sections.html", "شعبي الدراسية"], ["/instructor/reports.html", "التقارير"]],
        ADMIN: [["/admin/dashboard.html", "لوحة التحكم"], ["/admin/manage.html", "الإدارة"]]
    };

    const ROLE_LABELS = { STUDENT: "طالب", INSTRUCTOR: "محاضر", ADMIN: "مدير" };
    const STATUS_LABELS = {
        PRESENT: "حاضر",
        LATE: "متأخر",
        ABSENT: "غائب",
        WAITING: "بانتظار التسجيل",
        OPEN: "مفتوحة",
        CLOSED: "مغلقة"
    };

    function token() { return sessionStorage.getItem(TOKEN_KEY); }
    function user() {
        try { return JSON.parse(sessionStorage.getItem(USER_KEY)); } catch (e) { return null; }
    }
    function saveLogin(data) {
        sessionStorage.setItem(TOKEN_KEY, data.token);
        sessionStorage.setItem(USER_KEY, JSON.stringify(data.user));
    }
    function logout() {
        sessionStorage.removeItem(TOKEN_KEY);
        sessionStorage.removeItem(USER_KEY);
        window.location.href = "/index.html";
    }

    async function request(path, options = {}) {
        const headers = { "Accept": "application/json" };
        if (options.body !== undefined) headers["Content-Type"] = "application/json";
        if (token()) headers["Authorization"] = "Bearer " + token();

        let res;
        try {
            res = await fetch(path, {
                method: options.method || "GET",
                headers,
                body: options.body !== undefined ? JSON.stringify(options.body) : undefined
            });
        } catch (e) {
            throw new Error("تعذر الاتصال بالخادم. يرجى التحقق من اتصالك.");
        }

        if (res.status === 401 && !path.startsWith("/api/auth/login")) {
            logout();
            throw new Error("انتهت صلاحية الجلسة. يرجى تسجيل الدخول مرة أخرى.");
        }
        if (res.status === 204) return null;

        const type = res.headers.get("Content-Type") || "";
        const data = type.includes("application/json") ? await res.json() : await res.text();
        if (!res.ok) {
            const err = new Error((data && data.message) || "فشل الطلب (" + res.status + ").");
            err.code = data && data.error;
            err.status = res.status;
            err.fields = data && data.fields;
            throw err;
        }
        return data;
    }

    async function download(path, filename) {
        const res = await fetch(path, { headers: { "Authorization": "Bearer " + token() } });
        if (!res.ok) {
            let msg = "فشل التحميل.";
            try { msg = (await res.json()).message || msg; } catch (e) {}
            throw new Error(msg);
        }
        const type = res.headers.get("Content-Type") || "";
        const blob = type.includes("text/csv")
            ? new Blob(["\uFEFF", await res.text()], { type: "text/csv;charset=utf-8" })
            : await res.blob();
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        a.remove();
    }

    function guard(role, activePath) {
        const u = user();
        if (!token() || !u) { window.location.href = "/index.html"; return null; }
        if (role && u.role !== role) { window.location.href = HOME[u.role] || "/index.html"; return null; }
        renderNav(u, activePath || window.location.pathname);
        return u;
    }

    function renderNav(u, activePath) {
        const nav = document.getElementById("nav");
        if (!nav) return;
        nav.className = "navbar";
        nav.replaceChildren();

        const brand = el("a", { class: "brand", href: HOME[u.role] },
            el("span", { class: "brand-icon" }, "ح"), el("span", {}, "حضوري"));
        const links = el("div", { class: "nav-links" });
        (NAV[u.role] || []).forEach(([href, text]) =>
            links.appendChild(el("a", { href, class: activePath === href ? "active" : "" }, text)));

        const logoutBtn = el("button", { type: "button", id: "logoutBtn" }, "تسجيل الخروج");
        logoutBtn.addEventListener("click", logout);
        const right = el("div", { class: "nav-user" },
            el("span", { class: "user-name" }, u.fullName),
            el("span", { class: "role-chip" }, roleLabel(u.role)),
            logoutBtn);
        nav.append(brand, links, right);
    }

    function el(tag, attrs = {}, ...children) {
        const node = document.createElement(tag);
        Object.entries(attrs || {}).forEach(([k, v]) => {
            if (v === null || v === undefined || v === false) return;
            if (k === "class") node.className = v;
            else if (k === "text") node.textContent = v;
            else node.setAttribute(k, v);
        });
        children.flat().forEach(c => {
            if (c === null || c === undefined) return;
            node.appendChild(typeof c === "string" || typeof c === "number" ? document.createTextNode(String(c)) : c);
        });
        return node;
    }

    function statusLabel(status) {
        const key = (status || "WAITING").toUpperCase();
        return STATUS_LABELS[key] || status;
    }

    function roleLabel(role) {
        return ROLE_LABELS[role] || role;
    }

    function badge(status) {
        const key = (status || "WAITING").toUpperCase();
        const s = key.toLowerCase();
        return el("span", { class: "badge " + s }, statusLabel(key));
    }

    function fmtDateTime(iso) {
        if (!iso) return "—";
        const d = new Date(iso);
        return d.toLocaleDateString("ar-SA", { weekday: "short", day: "numeric", month: "short", year: "numeric" }) +
            " · " + d.toLocaleTimeString("ar-SA", { hour: "2-digit", minute: "2-digit" });
    }
    function fmtTime(iso) {
        if (!iso) return "—";
        return new Date(iso).toLocaleTimeString("ar-SA", { hour: "2-digit", minute: "2-digit", second: "2-digit" });
    }
    function fmtDate(iso) {
        if (!iso) return "—";
        return new Date(iso).toLocaleDateString("ar-SA", { weekday: "short", day: "numeric", month: "short", year: "numeric" });
    }

    function showMessage(target, text, type = "error") {
        const node = typeof target === "string" ? document.getElementById(target) : target;
        if (!node) return;
        node.className = "alert " + type;
        node.textContent = text;
    }

    return {
        request, download, guard, saveLogin, logout, user, token,
        el, badge, statusLabel, roleLabel, fmtDateTime, fmtTime, fmtDate, showMessage, HOME
    };
})();
