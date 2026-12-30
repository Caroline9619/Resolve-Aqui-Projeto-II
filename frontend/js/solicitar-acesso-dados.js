
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");
    const botao = document.getElementById("btnSolicitarAcesso");
    const tabela = document.getElementById("tabelaMinhasSolicitacoes");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    // CARREGAR MINHAS SOLICITAÇÕES
    async function carregarMinhasSolicitacoes() {

        try {
            const resposta = await fetch(
                `${API_URL}/api/solicitacoes-dados/minhas`,
                {
                    method: "GET",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            if (!resposta.ok) {
                throw new Error(
                    "Não foi possível carregar suas solicitações."
                );
            }

            const solicitacoes = await resposta.json();

            tabela.innerHTML = "";

            if (solicitacoes.length === 0) {
                tabela.innerHTML = `
                    <tr>
                        <td colspan="3">
                            Você ainda não possui solicitações de acesso aos dados.
                        </td>
                    </tr>
                `;
                return;
            }

            solicitacoes.forEach(function (solicitacao) {

                const linha = document.createElement("tr");

                const protocolo = document.createElement("td");
                protocolo.textContent = solicitacao.id;

                const data = document.createElement("td");
                data.textContent = solicitacao.dataSolicitacao
                    ? new Date(solicitacao.dataSolicitacao)
                        .toLocaleString("pt-BR")
                    : "Não informada";

                const status = document.createElement("td");
                status.textContent = solicitacao.status || "Não informado";

                linha.appendChild(protocolo);
                linha.appendChild(data);
                linha.appendChild(status);

                tabela.appendChild(linha);
            });

        } catch (erro) {

            console.error("Erro ao carregar solicitações:", erro);

            tabela.innerHTML = `
                <tr>
                    <td colspan="3">
                        Não foi possível carregar suas solicitações.
                    </td>
                </tr>
            `;
        }
    }

    // SOLICITAR ACESSO AOS DADOS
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

            // ATUALIZAR O HISTÓRICO
            await carregarMinhasSolicitacoes();

        } catch (erro) {

            console.error("Erro:", erro);
            alert(erro.message || "Erro ao enviar a solicitação.");

        } finally {

            botao.disabled = false;
            botao.innerHTML =
                '<i class="fa-solid fa-paper-plane"></i> Solicitar acesso aos meus dados';
        }
    });

    // CARREGAR HISTÓRICO AO ABRIR A PÁGINA
    carregarMinhasSolicitacoes();

});