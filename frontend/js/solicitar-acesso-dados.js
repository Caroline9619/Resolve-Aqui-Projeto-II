
const API_URL = "http://localhost:8080";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");
    const botao = document.getElementById("btnSolicitarAcesso");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    botao.addEventListener("click", async function () {

        if (!confirm("Deseja realmente solicitar acesso aos seus dados pessoais?")) {
            return;
        }

        botao.disabled = true;
        botao.innerHTML =
            '<i class="fa-solid fa-spinner fa-spin"></i> Enviando...';

        try {

            const resposta = await fetch(
                `${API_URL}/api/solicitacoes-dados/acesso`,
                {
                    method: "POST",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            if (!resposta.ok) {
                throw new Error(
                    "Não foi possível registrar sua solicitação."
                );
            }

            const resultado = await resposta.json();

            alert(
                "Solicitação registrada com sucesso!\n" +
                "Protocolo: " + resultado.id +
                "\nStatus: " + resultado.status
            );

        } catch (erro) {

            console.error("Erro:", erro);
            alert(erro.message || "Erro ao enviar a solicitação.");

        } finally {

            botao.disabled = false;
            botao.innerHTML =
                '<i class="fa-solid fa-paper-plane"></i> Solicitar acesso aos meus dados';
        }
    });

});