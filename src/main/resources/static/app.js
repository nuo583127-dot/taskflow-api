const state = {
    token: localStorage.getItem("taskflow.token"),
    user: null,
    tasks: [],
    editingId: null
};

const statusLabels = {
    TODO: "待开始",
    IN_PROGRESS: "进行中",
    DONE: "已完成"
};

const priorityLabels = {
    LOW: "低优先级",
    MEDIUM: "中优先级",
    HIGH: "高优先级"
};

const $ = (selector) => document.querySelector(selector);

function showToast(message, error = false) {
    const toast = $("#toast");
    toast.textContent = message;
    toast.classList.toggle("error", error);
    toast.classList.add("show");
    window.clearTimeout(showToast.timer);
    showToast.timer = window.setTimeout(() => toast.classList.remove("show"), 2800);
}

async function request(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (state.token) {
        headers.set("Authorization", `Bearer ${state.token}`);
    }
    if (options.body && typeof options.body !== "string") {
        headers.set("Content-Type", "application/json");
        options.body = JSON.stringify(options.body);
    }

    const response = await fetch(path, { ...options, headers });
    if (response.status === 204) {
        return null;
    }

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        if (response.status === 401 && state.token) {
            logout(false);
        }
        throw new Error(data.message || "请求失败，请稍后再试");
    }
    return data;
}

function switchView(isAuthenticated) {
    $("#authView").hidden = isAuthenticated;
    $("#appView").hidden = !isAuthenticated;
}

function setAuthMode(mode) {
    const login = mode === "login";
    document.querySelectorAll("[data-auth-mode]").forEach((button) => {
        button.classList.toggle("active", button.dataset.authMode === mode);
    });
    $("#loginForm").hidden = !login;
    $("#registerForm").hidden = login;
    $("#authTitle").textContent = login ? "登录 TaskFlow" : "创建你的账号";
    $("#authSubtitle").textContent = login ? "继续管理你的任务。" : "几秒钟后，拥有自己的任务空间。";
}

function applySession(data) {
    state.token = data.token;
    state.user = {
        id: data.userId,
        username: data.username,
        displayName: data.displayName
    };
    localStorage.setItem("taskflow.token", state.token);
    $("#userName").textContent = state.user.displayName;
    $("#userHandle").textContent = `@${state.user.username}`;
    $("#userAvatar").textContent = state.user.displayName.slice(0, 1).toUpperCase();
    $("#welcomeTitle").textContent = `${state.user.displayName}，今天也向前一点。`;
    switchView(true);
}

function logout(showMessage = true) {
    state.token = null;
    state.user = null;
    state.tasks = [];
    localStorage.removeItem("taskflow.token");
    switchView(false);
    if (showMessage) {
        showToast("你已退出登录");
    }
}

async function handleLogin(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        const data = await request("/api/auth/login", {
            method: "POST",
            body: {
                username: form.get("username"),
                password: form.get("password")
            }
        });
        applySession(data);
        await loadTasks();
        event.currentTarget.reset();
        showToast("登录成功");
    } catch (error) {
        showToast(error.message, true);
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        const data = await request("/api/auth/register", {
            method: "POST",
            body: {
                username: form.get("username"),
                displayName: form.get("displayName"),
                password: form.get("password")
            }
        });
        applySession(data);
        await loadTasks();
        event.currentTarget.reset();
        showToast("账号创建成功");
    } catch (error) {
        showToast(error.message, true);
    }
}

function buildQuery() {
    const params = new URLSearchParams({ page: "0", size: "100" });
    const keyword = $("#keywordFilter").value.trim();
    const status = $("#statusFilter").value;
    const priority = $("#priorityFilter").value;
    if (keyword) params.set("keyword", keyword);
    if (status) params.set("status", status);
    if (priority) params.set("priority", priority);
    return params.toString();
}

async function loadTasks() {
    try {
        const data = await request(`/api/tasks?${buildQuery()}`);
        state.tasks = data.content || [];
        renderStats();
        renderTasks();
    } catch (error) {
        showToast(error.message, true);
    }
}

function renderStats() {
    const counts = state.tasks.reduce((result, task) => {
        result[task.status] = (result[task.status] || 0) + 1;
        return result;
    }, {});
    $("#totalCount").textContent = state.tasks.length;
    $("#progressCount").textContent = counts.IN_PROGRESS || 0;
    $("#todoCount").textContent = counts.TODO || 0;
    $("#doneCount").textContent = counts.DONE || 0;
}

function escapeHtml(value = "") {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function renderTasks() {
    const list = $("#taskList");
    $("#taskCountLabel").textContent = `${state.tasks.length} 项任务`;
    $("#emptyState").hidden = state.tasks.length !== 0;
    if (state.tasks.length === 0) {
        list.innerHTML = "";
        return;
    }

    list.innerHTML = state.tasks.map((task) => {
        const done = task.status === "DONE";
        const dueDate = task.dueDate ? `截止 ${task.dueDate}` : "未设置截止日期";
        return `
            <article class="task-item status-${task.status} ${done ? "done" : ""}" data-task-id="${task.id}">
                <div class="task-main">
                    <div class="task-title-row">
                        <button class="status-dot" type="button" data-action="toggle-status" title="切换状态" aria-label="切换状态"></button>
                        <h4>${escapeHtml(task.title)}</h4>
                    </div>
                    ${task.description ? `<p class="task-description">${escapeHtml(task.description)}</p>` : ""}
                    <div class="task-meta">
                        <span class="meta-pill">${statusLabels[task.status]}</span>
                        <span class="meta-pill priority-${task.priority}">${priorityLabels[task.priority]}</span>
                        <span class="meta-pill">${dueDate}</span>
                    </div>
                </div>
                <div class="task-actions">
                    <button type="button" data-action="edit">编辑</button>
                    <button type="button" data-action="delete">删除</button>
                </div>
            </article>
        `;
    }).join("");
}

function resetEditor() {
    state.editingId = null;
    $("#editorTitle").textContent = "新建任务";
    $("#taskForm").reset();
    $("#taskId").value = "";
    $("#taskStatus").value = "TODO";
    $("#taskPriority").value = "MEDIUM";
}

function openEditor(task = null) {
    if (!task) {
        resetEditor();
        $("#taskTitle").focus();
        return;
    }
    state.editingId = task.id;
    $("#editorTitle").textContent = "编辑任务";
    $("#taskId").value = task.id;
    $("#taskTitle").value = task.title || "";
    $("#taskDescription").value = task.description || "";
    $("#taskStatus").value = task.status || "TODO";
    $("#taskPriority").value = task.priority || "MEDIUM";
    $("#taskDueDate").value = task.dueDate || "";
    $("#taskTitle").focus();
}

async function handleTaskSubmit(event) {
    event.preventDefault();
    const body = {
        title: $("#taskTitle").value,
        description: $("#taskDescription").value,
        status: $("#taskStatus").value,
        priority: $("#taskPriority").value,
        dueDate: $("#taskDueDate").value || null
    };
    try {
        if (state.editingId) {
            await request(`/api/tasks/${state.editingId}`, { method: "PUT", body });
            showToast("任务已更新");
        } else {
            await request("/api/tasks", { method: "POST", body });
            showToast("任务已创建");
        }
        resetEditor();
        await loadTasks();
    } catch (error) {
        showToast(error.message, true);
    }
}

async function handleTaskAction(event) {
    const actionButton = event.target.closest("[data-action]");
    if (!actionButton) return;
    const taskItem = actionButton.closest("[data-task-id]");
    const task = state.tasks.find((item) => String(item.id) === taskItem.dataset.taskId);
    if (!task) return;

    if (actionButton.dataset.action === "edit") {
        openEditor(task);
        return;
    }

    if (actionButton.dataset.action === "delete") {
        if (!window.confirm(`确定删除“${task.title}”吗？`)) return;
        try {
            await request(`/api/tasks/${task.id}`, { method: "DELETE" });
            if (state.editingId === task.id) resetEditor();
            await loadTasks();
            showToast("任务已删除");
        } catch (error) {
            showToast(error.message, true);
        }
        return;
    }

    if (actionButton.dataset.action === "toggle-status") {
        const nextStatus = task.status === "TODO"
            ? "IN_PROGRESS"
            : task.status === "IN_PROGRESS" ? "DONE" : "TODO";
        try {
            await request(`/api/tasks/${task.id}/status`, {
                method: "PATCH",
                body: { status: nextStatus }
            });
            await loadTasks();
        } catch (error) {
            showToast(error.message, true);
        }
    }
}

async function restoreSession() {
    if (!state.token) {
        switchView(false);
        return;
    }
    try {
        const user = await request("/api/auth/me");
        state.user = user;
        $("#userName").textContent = user.displayName;
        $("#userHandle").textContent = `@${user.username}`;
        $("#userAvatar").textContent = user.displayName.slice(0, 1).toUpperCase();
        $("#welcomeTitle").textContent = `${user.displayName}，今天也向前一点。`;
        switchView(true);
        await loadTasks();
    } catch {
        logout(false);
    }
}

document.querySelectorAll("[data-auth-mode]").forEach((button) => {
    button.addEventListener("click", () => setAuthMode(button.dataset.authMode));
});

$("#loginForm").addEventListener("submit", handleLogin);
$("#registerForm").addEventListener("submit", handleRegister);
$("#logoutButton").addEventListener("click", () => logout(true));
$("#filterForm").addEventListener("submit", (event) => {
    event.preventDefault();
    loadTasks();
});
$("#refreshButton").addEventListener("click", loadTasks);
$("#createTaskButton").addEventListener("click", () => openEditor());
$("#emptyCreateButton").addEventListener("click", () => openEditor());
$("#closeEditorButton").addEventListener("click", resetEditor);
$("#cancelEditButton").addEventListener("click", resetEditor);
$("#taskForm").addEventListener("submit", handleTaskSubmit);
$("#taskList").addEventListener("click", handleTaskAction);

restoreSession();
