
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    const formPerfil = document.getElementById("formPerfil");
    const formSenha = document.getElementById("formSenha");

    // Carregar dados do usuário autenticado
    async function carregarPerfil() {
        try {
            const resposta = await fetch(`${API_URL}/api/usuarios/me`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${localStorage.getItem("token")}`
                }
            });

            if (!resposta.ok) {
                throw new Error("Não foi possível carregar o perfil.");
            }

            const usuario = await resposta.json();

            document.getElementById("nome").value = usuario.nome || "";
            document.getElementById("email").value = usuario.email || "";
            document.getElementById("cpf").value = usuario.cpf || "";
            document.getElementById("celular").value = usuario.celular || "";

        } catch (erro) {
            console.error(erro);
            alert("Erro ao carregar seus dados. Tente novamente.");
        }
    }

    // Salvar alterações do perfil
    formPerfil.addEventListener("submit", async function (evento) {
        evento.preventDefault();

        const dados = {
            nome: document.getElementById("nome").value.trim(),
            email: document.getElementById("email").value.trim(),
            celular: document.getElementById("celular").value.trim()
        };

        if (!dados.nome || !dados.email || !dados.celular) {
            alert("Preencha todos os campos obrigatórios.");
            return;
        }

        try {
            const resposta = await fetch(`${API_URL}/api/usuarios/me`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("token")}`
                },
                body: JSON.stringify(dados)
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.message || erro.error ||
                    "Não foi possível atualizar o perfil.");
            }

            const usuarioAtualizado = await resposta.json();

            // Atualiza o token e os dados da sessão
            localStorage.setItem("token", usuarioAtualizado.token);

            localStorage.setItem(
                "usuarioLogado",
                JSON.stringify(usuarioAtualizado)
            );

            alert("Perfil atualizado com sucesso!");

        } catch (erro) {
            console.error(erro);
            alert(erro.message || "Erro ao atualizar o perfil.");
        }
    });

    // Alterar senha
    formSenha.addEventListener("submit", async function (evento) {
        evento.preventDefault();

        const senhaAtual = document.getElementById("senhaAtual").value;
        const novaSenha = document.getElementById("novaSenha").value;
        const confirmarSenha = document.getElementById("confirmarSenha").value;

        if (!senhaAtual || !novaSenha || !confirmarSenha) {
            alert("Preencha todos os campos de senha.");
            return;
        }

        if (novaSenha.length < 8) {
            alert("A nova senha deve ter pelo menos 8 caracteres.");
            return;
        }

        if (novaSenha !== confirmarSenha) {
            alert("A confirmação da nova senha não corresponde.");
            return;
        }

        try {
            const resposta = await fetch(
                `${API_URL}/api/usuarios/me/senha`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${localStorage.getItem("token")}`
                    },
                    body: JSON.stringify({
                        senhaAtual: senhaAtual,
                        novaSenha: novaSenha
                    })
                }
            );

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.message || erro.error ||
                    "Não foi possível alterar a senha.");
            }

            alert("Senha alterada com sucesso!");

            formSenha.reset();

        } catch (erro) {
            console.error(erro);
            alert(erro.message || "Erro ao alterar a senha.");
        }
    });

    carregarPerfil();
});
