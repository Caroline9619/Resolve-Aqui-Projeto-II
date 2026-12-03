const API_URL = "http://localhost:8080";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");
    const usuarioSalvo = localStorage.getItem("usuarioLogado");

    // Verificar se existe um gestor autenticado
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

    // VOLTAR AO PAINEL DA GESTÃO
    document.getElementById("btnVoltar").addEventListener("click", function () {
        window.location.href = "gestao-ocorrencias.html";
    });

    // CADASTRAR SERVIDOR OU GESTOR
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

        try {
            const resposta = await fetch(`${API_URL}/api/usuarios/internos`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify(dados)
            });

            const resultado = await resposta.json().catch(() => ({}));

            if (!resposta.ok) {
                throw new Error(
                    resultado.message ||
                    resultado.mensagem ||
                    "Não foi possível cadastrar o usuário."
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