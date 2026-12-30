
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    const form = document.getElementById("formExclusao");
    const motivo = document.getElementById("motivoExclusao");
    const confirmacao = document.getElementById("confirmarExclusao");
    const botao = document.getElementById("btnSolicitarExclusao");

    form.addEventListener("submit", async function (evento) {

        evento.preventDefault();

        if (!confirmacao.checked) {
            alert("Confirme que deseja solicitar a exclusão da sua conta.");
            return;
        }

        const dados = {
            motivo: motivo.value.trim()
        };

        botao.disabled = true;
        botao.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Enviando...';

        try {

            const resposta = await fetch(
                `${API_URL}/api/solicitacoes-exclusao`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify(dados)
                }
            );

            if (!resposta.ok) {
                const erro = await resposta.json().catch(() => ({}));
                throw new Error(
                    erro.message ||
                    erro.error ||
                    "Não foi possível registrar sua solicitação."
                );
            }

            const resultado = await resposta.json();

            alert(
                "Solicitação registrada com sucesso!\n" +
                "Protocolo: " + resultado.id +
                "\nStatus: " + resultado.status
            );

            form.reset();

        } catch (erro) {

            console.error(erro);
            alert(erro.message || "Erro ao enviar a solicitação.");

        } finally {

            botao.disabled = false;
            botao.innerHTML = '<i class="fa-solid fa-trash-can"></i> Solicitar exclusão';

        }
    });
});