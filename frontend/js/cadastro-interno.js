
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");
    const usuarioSalvo = localStorage.getItem("usuarioLogado");

    if (!token || !usuarioSalvo) {
        alert("Acesso permitido somente à Gestão Municipal.");
        window.location.href = "login.html";
        return;
    }

    let usuario;

    try {
        usuario = JSON.parse(usuarioSalvo);
    } catch (erro) {
        alert("Não foi possível verificar seu acesso.");
        window.location.href = "login.html";
        return;
    }

    if (usuario.perfil !== "GESTOR") {
        alert("Somente gestores podem cadastrar servidores e outros gestores.");
        window.location.href = "login.html";
        return;
    }

    const formulario = document.getElementById("formCadastroInterno");

    document.getElementById("btnVoltar").addEventListener("click", function () {
        window.location.href = "gestao-ocorrencias.html";
    });

    formulario.addEventListener("submit", async function (event) {

        event.preventDefault();

        const dados = {
            nome: document.getElementById("nome").value.trim(),
            cpf: document.getElementById("cpf").value.trim(),
            email: document.getElementById("email").value.trim(),
            celular: document.getElementById("celular").value.trim(),
            senha: document.getElementById("senha").value,
            perfil: document.getElementById("perfil").value
        };

        if (!dados.perfil) {
            alert("Selecione o tipo de usuário.");
            return;
        }

        if (dados.senha.length < 8) {
            alert("A senha deve ter pelo menos 8 caracteres.");
            document.getElementById("senha").focus();
            return;
        }

        try {
            const resposta = await fetch(`${API_URL}/api/usuarios/internos`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify(dados)
            });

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
                    mensagem || "Não foi possível cadastrar o usuário."
                );
            }

            alert("Usuário cadastrado com sucesso!");

            formulario.reset();

        } catch (erro) {
            console.error("Erro no cadastro interno:", erro);
            alert("Erro ao cadastrar: " + erro.message);
        }
    });

});
