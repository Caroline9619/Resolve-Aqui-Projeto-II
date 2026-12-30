
// ENDEREÇO DA API
const API_URL = "https://resolve-aqui-api.onrender.com";

// ELEMENTOS DO FORMULÁRIO
const form = document.getElementById("cadastroForm");

const cpf = document.getElementById("cpf");
const celular = document.getElementById("celular");

const senha = document.getElementById("senha");
const confirmarSenha = document.getElementById("confirmarSenha");

// MÁSCARA DO CPF
cpf.addEventListener("input", () => {
    let valor = cpf.value.replace(/\D/g, "").substring(0, 11);

    if (valor.length > 9) {
        valor = valor.replace(
            /^(\d{3})(\d{3})(\d{3})(\d{1,2})$/,
            "$1.$2.$3-$4"
        );
    } else if (valor.length > 6) {
        valor = valor.replace(
            /^(\d{3})(\d{3})(\d+)$/,
            "$1.$2.$3"
        );
    } else if (valor.length > 3) {
        valor = valor.replace(
            /^(\d{3})(\d+)$/,
            "$1.$2"
        );
    }

    cpf.value = valor;
});

// MÁSCARA DO CELULAR
celular.addEventListener("input", () => {
    let valor = celular.value.replace(/\D/g, "").substring(0, 11);

    if (valor.length > 10) {
        valor = valor.replace(
            /^(\d{2})(\d{5})(\d{4})$/,
            "($1) $2-$3"
        );
    } else if (valor.length > 6) {
        valor = valor.replace(
            /^(\d{2})(\d{4})(\d+)$/,
            "($1) $2-$3"
        );
    } else if (valor.length > 2) {
        valor = valor.replace(
            /^(\d{2})(\d+)$/,
            "($1) $2"
        );
    }

    celular.value = valor;
});

// ENVIO DO CADASTRO
form.addEventListener("submit", async (event) => {

    event.preventDefault();

    // CONFERE SE AS SENHAS SÃO IGUAIS
    if (senha.value !== confirmarSenha.value) {
        alert("As senhas não coincidem.");
        confirmarSenha.focus();
        return;
    }

    // CONFERE O TAMANHO DA SENHA
    if (senha.value.length < 8) {
        alert("A senha deve ter pelo menos 8 caracteres.");
        senha.focus();
        return;
    }

    // ORGANIZA OS DADOS
    const usuario = {
        nome: document.getElementById("nome").value.trim(),
        email: document.getElementById("email").value.trim(),
        cpf: cpf.value.trim(),
        celular: celular.value.trim(),
        senha: senha.value
    };

    try {

        const resposta = await fetch(`${API_URL}/api/usuarios`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(usuario)
        });

        const texto = await resposta.text();

        let mensagem = texto;

        try {
            const resultado = texto ? JSON.parse(texto) : {};

            mensagem =
                resultado.mensagem ||
                resultado.message ||
                resultado.detail ||
                texto;

        } catch {
            // A API retornou texto simples.
            mensagem = texto;
        }

        if (!resposta.ok) {
            throw new Error(
                mensagem || "Não foi possível realizar o cadastro."
            );
        }

        alert("Cadastro realizado com sucesso! Agora você pode fazer login.");

        window.location.href = "login.html";

    } catch (erro) {

        console.error("Erro no cadastro:", erro);

        alert(
            erro.message ||
            "Não foi possível conectar à API. Verifique se ela está funcionando."
        );
    }
});
