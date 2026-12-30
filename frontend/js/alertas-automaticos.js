const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    const campos = [
        "alertaRegistrada",
        "alertaAnalise",
        "alertaEncaminhada",
        "alertaAtendimento",
        "alertaConcluida",
        "alertaVencimento",
        "alertaAtraso"
    ];

    // CARREGAR PREFERÊNCIAS

    async function carregarPreferencias() {

        try {

            const resposta = await fetch(
                `${API_URL}/api/preferencias-alertas`,
                {
                    method: "GET",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            if (!resposta.ok) {
                throw new Error("Não foi possível carregar as preferências.");
            }

            const preferencias = await resposta.json();

            campos.forEach(function (id) {
                document.getElementById(id).checked = preferencias[id];
            });

        } catch (erro) {

            console.error(erro);
            alert("Erro ao carregar suas preferências de alertas.");

        }
    }

    // SALVAR PREFERÊNCIAS

    document.getElementById("btnSalvarAlertas")
        .addEventListener("click", async function () {

            const preferencias = {};

            campos.forEach(function (id) {
                preferencias[id] = document.getElementById(id).checked;
            });

            try {

                const resposta = await fetch(
                    `${API_URL}/api/preferencias-alertas`,
                    {
                        method: "PUT",
                        headers: {
                            "Content-Type": "application/json",
                            "Authorization": `Bearer ${token}`
                        },
                        body: JSON.stringify(preferencias)
                    }
                );

                if (!resposta.ok) {
                    throw new Error("Não foi possível salvar as preferências.");
                }

                alert("Preferências de alertas salvas com sucesso!");

            } catch (erro) {

                console.error(erro);
                alert("Erro ao salvar suas preferências. Tente novamente.");

            }

        });

    carregarPreferencias();

});