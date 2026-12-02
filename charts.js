"use strict";

let protectionChart = null;
let incidentsChart = null;

const chartColors = {
    green: "#15966a",
    orange: "#e69a43",
    red: "#d85b5b",
    graphite: "#52615b",
    grid: "#edf1ef"
};

function initializeCharts() {
    if (typeof Chart === "undefined") {
        console.error("Chart.js não foi carregado.");
        return;
    }

    createProtectionChart();
    createIncidentsChart();
}

function createProtectionChart() {
    const canvas = document.getElementById("protectionChart");

    if (!canvas) {
        return;
    }

    if (protectionChart) {
        protectionChart.destroy();
    }

    protectionChart = new Chart(canvas, {
        type: "doughnut",

        data: {
            labels: [
                "Limpos / mascarados",
                "CPFs bloqueados",
                "Ataques isolados"
            ],

            datasets: [{
                data: [0, 0, 0],

                backgroundColor: [
                    chartColors.green,
                    chartColors.orange,
                    chartColors.red
                ],

                borderColor: "#ffffff",
                borderWidth: 4,
                hoverOffset: 7
            }]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,

            cutout: "70%",

            plugins: {
                legend: {
                    display: false
                },

                tooltip: {
                    backgroundColor: "#202b28",
                    padding: 12,
                    cornerRadius: 8
                }
            }
        }
    });
}

function createIncidentsChart() {
    const canvas = document.getElementById("incidentsChart");

    if (!canvas) {
        return;
    }

    if (incidentsChart) {
        incidentsChart.destroy();
    }

    incidentsChart = new Chart(canvas, {
        type: "bar",

        data: {
            labels: [
                "CPF falso",
                "Dados mascarados",
                "Injection"
            ],

            datasets: [{
                label: "Ocorrências",

                data: [0, 0, 0],

                backgroundColor: [
                    chartColors.orange,
                    chartColors.green,
                    chartColors.red
                ],

                borderRadius: 7,
                borderSkipped: false,
                maxBarThickness: 48
            }]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,

            plugins: {
                legend: {
                    display: false
                },

                tooltip: {
                    backgroundColor: "#202b28",
                    padding: 12,
                    cornerRadius: 8
                }
            },

            scales: {
                x: {
                    grid: {
                        display: false
                    },

                    border: {
                        display: false
                    },

                    ticks: {
                        color: chartColors.graphite,
                        font: {
                            family: "DM Sans",
                            size: 10
                        }
                    }
                },

                y: {
                    beginAtZero: true,

                    ticks: {
                        precision: 0,
                        color: "#89958f",
                        font: {
                            family: "DM Sans",
                            size: 10
                        }
                    },

                    grid: {
                        color: chartColors.grid,
                        drawBorder: false
                    },

                    border: {
                        display: false
                    }
                }
            }
        }
    });
}

function updateProtectionChart(metrics) {
    if (!protectionChart || !metrics) {
        return;
    }

    protectionChart.data.datasets[0].data = [
        Number(metrics.cleanOrMasked) || 0,
        Number(metrics.invalidCpfBlocked) || 0,
        Number(metrics.attacksQuarantined) || 0
    ];

    protectionChart.update();
}

function updateIncidentsChart(metrics) {
    if (!incidentsChart || !metrics) {
        return;
    }

    incidentsChart.data.datasets[0].data = [
        Number(metrics.cpfFakeBlocked) || 0,
        Number(metrics.sensitiveDataMasked) || 0,
        Number(metrics.injectionDetected) || 0
    ];

    incidentsChart.update();
}

function updateAllCharts(metrics) {
    updateProtectionChart(metrics);
    updateIncidentsChart(metrics);
}

document.addEventListener("DOMContentLoaded", initializeCharts);
