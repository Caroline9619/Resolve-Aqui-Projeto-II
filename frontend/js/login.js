
// ENDEREÇO DA API
const API_URL = "https://resolve-aqui-api.onrender.com";

// ELEMENTOS DA TELA
const btnCidadao = document.getElementById("btnCidadao");
const btnGestor = document.getElementById("btnGestor");

const usuario = document.getElementById("usuario");
const senha = document.getElementById("senha");

// FUNÇÃO DE LOGIN
async function realizarLogin(tipoAcesso) {

    const identificador = usuario.value.trim();
    const senhaDigitada = senha.value;

    if (identificador === "") {
        alert("Digite seu e-mail ou CPF.");
        usuario.focus();
        return;
    }

    if (senhaDigitada.trim() === "") {
        alert("Digite sua senha.");
        senha.focus();
        return;
    }

    try {

        const resposta = await fetch(`${API_URL}/api/usuarios/login`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                identificador: identificador,
                senha: senhaDigitada
            })
        });

        const resultado = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                resultado.mensagem ||
                resultado.message ||
                "E-mail/CPF ou senha inválidos."
            );
        }

        // IDENTIFICA O PERFIL RETORNADO PELA API
        const perfil = String(resultado.perfil || "").toUpperCase();

        // CONFERE SE O TIPO DE ACESSO ESCOLHIDO É COMPATÍVEL
        if (tipoAcesso === "CIDADAO" && perfil !== "CIDADAO") {
            throw new Error("Esta conta não é de cidadão. Escolha o acesso de servidor/gestor.");
        }

        if (
            tipoAcesso === "GESTOR" &&
            perfil !== "GESTOR" &&
            perfil !== "SERVIDOR"
        ) {
            throw new Error("Esta conta não possui acesso de servidor ou gestor.");
        }

        // GUARDA O TOKEN E OS DADOS DO USUÁRIO
        localStorage.setItem("token", resultado.token);

        localStorage.setItem("usuarioLogado", JSON.stringify({
            id: resultado.id,
            nome: resultado.nome,
            email: resultado.email,
            perfil: perfil
        }));

        // DIRECIONA CONFORME O PERFIL
        if (perfil === "CIDADAO") {
            window.location.href = "perfil.html";

        } else if (perfil === "SERVIDOR") {
            window.location.href = "ocorrencias-servidor.html";

        } else if (perfil === "GESTOR") {
            window.location.href = "gestao-ocorrencias.html";

        } else {
            throw new Error("Perfil de usuário não reconhecido.");
        }

    } catch (erro) {

        console.error("Erro no login:", erro);

        alert(
            erro.message ||
            "Não foi possível conectar à API."
        );
    }
}

// BOTÃO DO CIDADÃO
btnCidadao.addEventListener("click", function () {
    realizarLogin("CIDADAO");
});

// BOTÃO DO SERVIDOR/GESTOR
btnGestor.addEventListener("click", function () {
    realizarLogin("GESTOR");
});
