const API_URL = "http://localhost:8080";

document.getElementById("formPrimeiroGestor")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const dados = {
            nome: document.getElementById("nome").value.trim(),
            cpf: document.getElementById("cpf").value.trim(),
            email: document.getElementById("email").value.trim(),
            celular: document.getElementById("celular").value.trim(),
            senha: document.getElementById("senha").value
        };

        const chave = document.getElementById("chave").value;

        if (!chave.trim()) {
            alert("Informe a chave secreta de inicialização.");
            return;
        }

        try {
            const resposta = await fetch(
                `${API_URL}/api/usuarios/primeiro-gestor`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "X-Cadastro-Inicial": chave
                    },
                    body: JSON.stringify(dados)
                }
            );

            const resultado = await resposta.json().catch(() => ({}));

            if (!resposta.ok) {
                throw new Error(
                    resultado.message ||
                    resultado.mensagem ||
                    "Não foi possível cadastrar o primeiro Gestor."
                );
            }

            alert("Primeiro Gestor cadastrado com sucesso!");

            document.getElementById("formPrimeiroGestor").reset();

            window.location.href = "login.html";

        } catch (erro) {
            console.error("Erro no cadastro inicial:", erro);
            alert(erro.message);
        }
    });