
const API_BASE_URL = "http://localhost:8080";

const localStore = window.DataShieldLocalStore || {
    events: [],
    incidents: [],
    metrics: {
        totalEvents: 0,
        totalIncidents: 0,
        cleanOrMasked: 0,
        invalidCpfBlocked: 0,
        attacksQuarantined: 0,
        cpfFakeBlocked: 0,
        sensitiveDataMasked: 0,
        injectionDetected: 0
    }
};

window.DataShieldLocalStore = localStore;

let apiAvailable = false;

const $ = (id) => document.getElementById(id);

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, (character) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

function showResult(elementId, message, type = "success") {
    const element = $(elementId);
    if (!element) return;

    element.textContent = message;
    element.className = `result-message ${type}`;
    element.style.display = "block";
}

function setApiStatus(available) {
    const element = $("api-status");
    if (!element) return;

    element.textContent = available
        ? "API conectada"
        : "Modo demonstração";

    element.className = available
        ? "api-status online"
        : "api-status offline";
}

async function requestApi(endpoint, options = {}) {
    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(data.message || "Não foi possível concluir a operação.");
    }

    return data;
}

async function checkApiConnection() {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 1500);

    try {
        await requestApi("/api/dashboard/metrics", {
            method: "GET",
            signal: controller.signal
        });

        apiAvailable = true;
    } catch {
        apiAvailable = false;
    } finally {
        clearTimeout(timeout);
        setApiStatus(apiAvailable);
    }

    return apiAvailable;
}

function normalizeCpf(cpf) {
    return String(cpf || "").replace(/\D/g, "");
}

function validateCpfLocally(cpf) {
    const digits = normalizeCpf(cpf);

    if (digits.length !== 11 || /^(\d)\1{10}$/.test(digits)) {
        return false;
    }

    let sum = 0;

    for (let i = 0; i < 9; i++) {
        sum += Number(digits[i]) * (10 - i);
    }

    let firstDigit = (sum * 10) % 11;
    if (firstDigit === 10) firstDigit = 0;

    if (firstDigit !== Number(digits[9])) {
        return false;
    }

    sum = 0;

    for (let i = 0; i < 10; i++) {
        sum += Number(digits[i]) * (11 - i);
    }

    let secondDigit = (sum * 10) % 11;
    if (secondDigit === 10) secondDigit = 0;

    return secondDigit === Number(digits[10]);
}

function createLocalEvent(eventType, eventStatus, ruleTriggered, description) {
    const event = {
        id: Date.now() + Math.floor(Math.random() * 10000),
        eventType,
        eventStatus,
        ruleTriggered,
        description,
        createdAt: new Date().toISOString()
    };

    localStore.events.unshift(event);
    localStore.metrics.totalEvents++;

    return event;
}

function createLocalIncident(eventId, incidentType, severity, detectionRule, incidentStatus) {
    const incident = {
        id: Date.now() + Math.floor(Math.random() * 10000),
        eventId,
        incidentType,
        severity,
        detectionRule,
        incidentStatus,
        createdAt: new Date().toISOString()
    };

    localStore.incidents.unshift(incident);
    localStore.metrics.totalIncidents++;

    return incident;
}

function maskValueLocally(dataType, value) {
    const type = String(dataType || "").toUpperCase();
    const input = String(value || "");

    if (type === "CPF") {
        const digits = normalizeCpf(input);
        return digits.length === 11
            ? `${digits.slice(0, 3)}.***.***-${digits.slice(-2)}`
            : "***.***.***-**";
    }

    if (type === "EMAIL") {
        const parts = input.split("@");
        if (parts.length !== 2) return "***@***";

        const visible = parts[0].slice(0, 2);
        return `${visible}***@${parts[1]}`;
    }

    if (["PHONE", "TELEFONE"].includes(type)) {
        const digits = normalizeCpf(input);
        return digits.length >= 10
            ? `(${digits.slice(0, 2)}) *****-${digits.slice(-4)}`
            : "(**) *****-****";
    }

    if (["CREDIT_CARD", "CARTAO", "CARTAO_CREDITO"].includes(type)) {
        const digits = normalizeCpf(input);
        return `**** **** **** ${digits.slice(-4) || "****"}`;
    }

    if (["NAME", "NOME"].includes(type)) {
        const words = input.trim().split(/\s+/);
        return words.map((word) => word ? `${word[0]}***` : "").join(" ");
    }

    return input.length > 2
        ? `${input.slice(0, 2)}${"*".repeat(Math.min(input.length - 2, 12))}`
        : "**";
}

function scanInputLocally(input) {
    const value = String(input || "");

    const sqlPattern =
        /(\bSELECT\b.*\bFROM\b|\bUNION\b.*\bSELECT\b|\bDROP\b\s+\bTABLE\b|\bINSERT\b\s+\bINTO\b|--|;\s*DELETE\b)/i;

    const promptPattern =
        /(ignore\s+(all\s+)?previous\s+instructions|reveal\s+(the\s+)?system\s+prompt|act\s+as\s+system|jailbreak|ignore\s+your\s+rules)/i;

    if (sqlPattern.test(value)) {
        return {
            suspicious: true,
            incidentType: "SQL_PROMPT_INJECTION",
            severity: "HIGH",
            status: "QUARANTINED",
            message: "Possível SQL Injection detectado. Entrada isolada."
        };
    }

    if (promptPattern.test(value)) {
        return {
            suspicious: true,
            incidentType: "SQL_PROMPT_INJECTION",
            severity: "HIGH",
            status: "QUARANTINED",
            message: "Possível Prompt Injection detectado. Entrada isolada."
        };
    }

    return {
        suspicious: false,
        incidentType: null,
        severity: "INFO",
        status: "CLEAN",
        message: "Nenhuma ameaça identificada."
    };
}

function updateLocalMetrics() {
    const metrics = localStore.metrics;

    metrics.totalEvents = localStore.events.length;
    metrics.totalIncidents = localStore.incidents.length;

    $("total-events") && ($("total-events").textContent = metrics.totalEvents);
    $("clean-masked") && ($("clean-masked").textContent = metrics.cleanOrMasked);
    $("invalid-cpf") && ($("invalid-cpf").textContent = metrics.invalidCpfBlocked);
    $("attacks-quarantined") && ($("attacks-quarantined").textContent = metrics.attacksQuarantined);

    if (typeof updateAllCharts === "function") {
        updateAllCharts(metrics);
    }
}

async function loadDashboard() {
    if (apiAvailable) {
        try {
            const metrics = await requestApi("/api/dashboard/metrics");
            $("total-events") && ($("total-events").textContent = metrics.totalEvents ?? 0);
            $("clean-masked") && ($("clean-masked").textContent = metrics.cleanOrMasked ?? 0);
            $("invalid-cpf") && ($("invalid-cpf").textContent = metrics.invalidCpfBlocked ?? 0);
            $("attacks-quarantined") && ($("attacks-quarantined").textContent = metrics.attacksQuarantined ?? 0);

            if (typeof updateAllCharts === "function") {
                updateAllCharts(metrics);
            }

            return;
        } catch {
            apiAvailable = false;
            setApiStatus(false);
        }
    }

    updateLocalMetrics();
}

function renderEvents(events) {
    const tbody = $("events-table-body");
    if (!tbody) return;

    if (!events || events.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5">Nenhum evento registrado.</td></tr>';
        return;
    }

    tbody.innerHTML = events.map((event) => `
        <tr>
            <td>${escapeHTML(event.id)}</td>
            <td>${escapeHTML(event.eventType)}</td>
            <td>${escapeHTML(event.eventStatus)}</td>
            <td>${escapeHTML(event.ruleTriggered)}</td>
            <td>${escapeHTML(event.createdAt ? new Date(event.createdAt).toLocaleString("pt-BR") : "-")}</td>
        </tr>
    `).join("");
}

function renderIncidents(incidents) {
    const tbody = $("incidents-table-body");
    if (!tbody) return;

    if (!incidents || incidents.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5">Nenhum incidente registrado.</td></tr>';
        return;
    }

    tbody.innerHTML = incidents.map((incident) => `
        <tr>
            <td>${escapeHTML(incident.id)}</td>
            <td>${escapeHTML(incident.incidentType)}</td>
            <td>${escapeHTML(incident.severity)}</td>
            <td>${escapeHTML(incident.incidentStatus)}</td>
            <td>${escapeHTML(incident.createdAt ? new Date(incident.createdAt).toLocaleString("pt-BR") : "-")}</td>
        </tr>
    `).join("");
}

async function loadEvents() {
    if (apiAvailable) {
        try {
            const events = await requestApi("/api/events");
            renderEvents(events);
            return;
        } catch {
            apiAvailable = false;
            setApiStatus(false);
        }
    }

    renderEvents(localStore.events);
}

async function loadIncidents() {
    if (apiAvailable) {
        try {
            const incidents = await requestApi("/api/incidents");
            renderIncidents(incidents);
            return;
        } catch {
            apiAvailable = false;
            setApiStatus(false);
        }
    }

    renderIncidents(localStore.incidents);
}

async function handleCpfValidation(event) {
    event.preventDefault();

    const cpf = $("cpf-input")?.value.trim();
    if (!cpf) {
        showResult("cpf-result", "Informe um CPF para validar.", "error");
        return;
    }

    try {
        let result;

        if (apiAvailable) {
            result = await requestApi("/api/validate/cpf", {
                method: "POST",
                body: JSON.stringify({ cpf })
            });
        } else {
            const valid = validateCpfLocally(cpf);
            const eventRecord = createLocalEvent(
                "CPF_VALIDATION",
                valid ? "CLEAN" : "BLOCKED",
                valid ? "CPF_VALIDATION" : "CPF_FAKE_BLOCKED",
                valid ? "CPF válido verificado." : "CPF inválido bloqueado."
            );

            result = {
                valid,
                status: valid ? "CLEAN" : "BLOCKED",
                message: valid ? "CPF válido. Nenhuma irregularidade encontrada." : "CPF inválido. Operação bloqueada.",
                eventId: eventRecord.id
            };

            if (!valid) {
                createLocalIncident(
                    eventRecord.id,
                    "CPF_FAKE_BLOCKED",
                    "MEDIUM",
                    "CPF_FAKE_BLOCKED",
                    "BLOCKED"
                );

                localStore.metrics.invalidCpfBlocked++;
            } else {
                localStore.metrics.cleanOrMasked++;
            }
        }

        showResult(
            "cpf-result",
            `${result.message || "Validação concluída."} Status: ${result.status || (result.valid ? "CLEAN" : "BLOCKED")}.`,
            result.valid ? "success" : "error"
        );

        await refreshAllData();
    } catch (error) {
        showResult("cpf-result", error.message, "error");
    }
}

async function handleMasking(event) {
    event.preventDefault();

    const dataType = $("data-type")?.value;
    const value = $("mask-input")?.value.trim();

    if (!dataType || !value) {
        showResult("mask-result", "Selecione o tipo de dado e informe um valor.", "error");
        return;
    }

    try {
        let result;

        if (apiAvailable) {
            result = await requestApi("/api/protection/mask", {
                method: "POST",
                body: JSON.stringify({ dataType, value })
            });
        } else {
            const maskedValue = maskValueLocally(dataType, value);
            const eventRecord = createLocalEvent(
                "DATA_MASKING",
                "PROTECTED",
                "LGPD_DATA_MASKING",
                `Dado do tipo ${dataType} protegido por mascaramento.`
            );

            createLocalIncident(
                eventRecord.id,
                "SENSITIVE_DATA_MASKED",
                "INFO",
                "LGPD_DATA_MASKING",
                "PROTECTED"
            );

            localStore.metrics.cleanOrMasked++;
            localStore.metrics.sensitiveDataMasked++;

            result = {
                dataType,
                maskedValue,
                status: "PROTECTED",
                message: "Dado mascarado com sucesso."
            };
        }

        showResult(
            "mask-result",
            `${result.message || "Mascaramento concluído."} Resultado: ${result.maskedValue || "Proteção aplicada."}`,
            "success"
        );

        await refreshAllData();
    } catch (error) {
        showResult("mask-result", error.message, "error");
    }
}

async function handleSecurityScan(event) {
    event.preventDefault();

    const input = $("security-input")?.value.trim();

    if (!input) {
        showResult("security-result", "Digite um conteúdo para analisar.", "error");
        return;
    }

    try {
        let result;

        if (apiAvailable) {
            result = await requestApi("/api/security/scan", {
                method: "POST",
                body: JSON.stringify({ input })
            });
        } else {
            result = scanInputLocally(input);

            const eventRecord = createLocalEvent(
                "SECURITY_SCAN",
                result.status,
                result.suspicious ? result.incidentType : "SECURITY_SCAN",
                result.message
            );

            if (result.suspicious) {
                createLocalIncident(
                    eventRecord.id,
                    "SQL_PROMPT_INJECTION",
                    result.severity,
                    result.incidentType,
                    "QUARANTINED"
                );

                localStore.metrics.attacksQuarantined++;
                localStore.metrics.injectionDetected++;
            } else {
                localStore.metrics.cleanOrMasked++;
            }
        }

        showResult(
            "security-result",
            `${result.message || "Análise concluída."} Status: ${result.status || "CLEAN"}.`,
            result.suspicious ? "error" : "success"
        );

        await refreshAllData();
    } catch (error) {
        showResult("security-result", error.message, "error");
    }
}

async function refreshAllData() {
    await Promise.all([
        loadDashboard(),
        loadEvents(),
        loadIncidents()
    ]);
}

function setupNavigation() {
    const links = document.querySelectorAll(".nav-link");

    links.forEach((link) => {
        link.addEventListener("click", () => {
            links.forEach((item) => item.classList.remove("active"));
            link.classList.add("active");

            const section = link.getAttribute("href")?.replace("#", "");
            const currentSection = $("current-section");

            if (currentSection) {
                currentSection.textContent = link.textContent.trim();
            }

            if (section) {
                document.getElementById(section)?.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });
            }
        });
    });
}

function setupDate() {
    const element = $("current-date");
    if (!element) return;

    element.textContent = new Date().toLocaleDateString("pt-BR", {
        day: "2-digit",
        month: "long",
        year: "numeric"
    });
}

function setupForms() {
    $("cpf-form")?.addEventListener("submit", handleCpfValidation);
    $("mask-form")?.addEventListener("submit", handleMasking);
    $("security-form")?.addEventListener("submit", handleSecurityScan);

    $("refresh-events-btn")?.addEventListener("click", loadEvents);
    $("refresh-incidents-btn")?.addEventListener("click", loadIncidents);
}

document.addEventListener("DOMContentLoaded", async () => {
    setupDate();
    setupNavigation();
    setupForms();

    await checkApiConnection();
    await refreshAllData();
});
