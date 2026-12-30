
const API_URL = "https://resolve-aqui-api.onrender.com";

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

        if (dados.senha.length < 8) {
            alert("A senha deve ter pelo menos 8 caracteres.");
            document.getElementById("senha").focus();
            return;
        }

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

            const texto = await resposta.text();

            let mensagem = texto;

            try {
                const resultado = texto ? JSON.parse(texto) : {};

                mensagem =
                    resultado.message ||
                    resultado.mensagem ||
                    resultado.detail ||
                    texto;

            } catch {
                mensagem = texto;
            }

            if (!resposta.ok) {
                throw new Error(
                    mensagem || "Não foi possível cadastrar o primeiro Gestor."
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
