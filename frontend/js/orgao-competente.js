
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    const formInstituicao = document.getElementById("formInstituicao");
    
        const listaOrgaos = document.getElementById("listaOrgaos");

       let orgaos = [];

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    // VERIFICAR RESPOSTA DA API
    async function verificarResposta(resposta) {

        if (resposta.ok) {
            if (resposta.status === 204) {
                return null;
            }

            return resposta.json();
        }

        const mensagem = await resposta.text();

        throw new Error(
            mensagem || "Ocorreu um erro na operação."
        );
    }

    // CARREGAR INSTITUIÇÕES
    // CARREGAR INSTITUIÇÕES
async function carregarOrgaos() {

    try {

        const resposta = await fetch(`${API_URL}/api/orgaos`, {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        orgaos = await verificarResposta(resposta);

        montarListaOrgaos();

    } catch (erro) {

        console.error(erro);

        listaOrgaos.textContent =
            "Não foi possível carregar as instituições.";

        alert("Erro ao carregar instituições: " + erro.message);
    }
}
    // MOSTRAR INSTITUIÇÕES CADASTRADAS
    function montarListaOrgaos() {

        listaOrgaos.innerHTML = "";

        if (orgaos.length === 0) {

            listaOrgaos.textContent =
                "Nenhuma instituição cadastrada.";

            return;
        }

        orgaos.forEach(function (orgao) {

            const item = document.createElement("div");
            item.className = "item-orgao";

            const titulo = document.createElement("h3");
            titulo.textContent = orgao.nome;

            const tipo = document.createElement("p");
            tipo.textContent = "Tipo: " + (orgao.secretaria || "Não informado");

            const responsavel = document.createElement("p");
            responsavel.textContent =
                "Responsável: " + (orgao.responsavel || "Não informado");

            const telefone = document.createElement("p");
            telefone.textContent =
                "Telefone: " + (orgao.telefone || "Não informado");

            const email = document.createElement("p");
            email.textContent =
                "E-mail: " + (orgao.email || "Não informado");

            const endereco = document.createElement("p");
            endereco.textContent =
                "Endereço: " + (orgao.endereco || "Não informado");

            const descricao = document.createElement("p");
            descricao.textContent =
                "Descrição: " + (orgao.descricao || "Não informada");

            const acoes = document.createElement("div");
            acoes.className = "acoes-orgao";

            const btnEditar = document.createElement("button");
            btnEditar.type = "button";
            btnEditar.className = "btn-editar";
            btnEditar.innerHTML =
                '<i class="fa-solid fa-pen"></i> Editar';

            btnEditar.addEventListener("click", function () {
                editarOrgao(orgao.id);
            });

            const btnExcluir = document.createElement("button");
            btnExcluir.type = "button";
            btnExcluir.className = "btn-excluir";
            btnExcluir.innerHTML =
                '<i class="fa-solid fa-trash"></i> Excluir';

            btnExcluir.addEventListener("click", function () {
                excluirOrgao(orgao.id, orgao.nome);
            });

            acoes.appendChild(btnEditar);
            acoes.appendChild(btnExcluir);

            item.appendChild(titulo);
            item.appendChild(tipo);
            item.appendChild(responsavel);
            item.appendChild(telefone);
            item.appendChild(email);
            item.appendChild(endereco);
            item.appendChild(descricao);
            item.appendChild(acoes);

            listaOrgaos.appendChild(item);
        });
    }

        // CADASTRAR OU ATUALIZAR INSTITUIÇÃO
    formInstituicao.addEventListener("submit", async function (evento) {

        evento.preventDefault();

        const id = document.getElementById("orgaoEdicaoId").value;

        const dados = {

            nome: document.getElementById("nomeInstituicao").value.trim(),

            secretaria: document.getElementById("tipoInstituicao").value,

            responsavel: document.getElementById("responsavel").value.trim(),

            telefone: document.getElementById("telefone").value.trim(),

            email: document.getElementById("emailInstituicao").value.trim(),

            endereco: document.getElementById("endereco").value.trim(),

            descricao: document.getElementById("descricaoInstituicao").value.trim()
        };

        try {

            const resposta = await fetch(
                id
                    ? `${API_URL}/api/orgaos/${id}`
                    : `${API_URL}/api/orgaos`,
                {
                    method: id ? "PUT" : "POST",

                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },

                    body: JSON.stringify(dados)
                }
            );

            await verificarResposta(resposta);

            alert(
                id
                    ? "Instituição atualizada com sucesso!"
                    : "Instituição cadastrada com sucesso!"
            );

            formInstituicao.reset();

            document.getElementById("orgaoEdicaoId").value = "";

            document.getElementById("btnSalvarInstituicao").innerHTML =
                '<i class="fa-solid fa-floppy-disk"></i> Salvar Instituição';

            document.getElementById(
                "btnCancelarEdicao"
            ).classList.add("oculto");

            await carregarOrgaos();

        } catch (erro) {

            console.error(erro);

            alert("Não foi possível salvar a instituição: " + erro.message);
        }
    });

    // PREPARAR EDIÇÃO
    function editarOrgao(id) {

        const orgao = orgaos.find(function (item) {
            return String(item.id) === String(id);
        });

        if (!orgao) return;

        document.getElementById("orgaoEdicaoId").value = orgao.id;

        document.getElementById("nomeInstituicao").value =
            orgao.nome || "";

        document.getElementById("tipoInstituicao").value =
            orgao.secretaria || "";

        document.getElementById("responsavel").value =
            orgao.responsavel || "";

        document.getElementById("telefone").value =
            orgao.telefone || "";

        document.getElementById("emailInstituicao").value =
            orgao.email || "";

        document.getElementById("endereco").value =
            orgao.endereco || "";

        document.getElementById("descricaoInstituicao").value =
            orgao.descricao || "";

        document.getElementById("btnSalvarInstituicao").innerHTML =
            '<i class="fa-solid fa-pen"></i> Atualizar Instituição';

        document.getElementById(
            "btnCancelarEdicao"
        ).classList.remove("oculto");

        document.getElementById("nomeInstituicao").focus();

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    }

    // CANCELAR EDIÇÃO
    document.getElementById(
        "btnCancelarEdicao"
    ).addEventListener("click", function () {

        formInstituicao.reset();

        document.getElementById("orgaoEdicaoId").value = "";

        document.getElementById("btnSalvarInstituicao").innerHTML =
            '<i class="fa-solid fa-floppy-disk"></i> Salvar Instituição';

        this.classList.add("oculto");
    });

    // EXCLUIR INSTITUIÇÃO
    async function excluirOrgao(id, nome) {

        const confirmar = confirm(
            `Deseja realmente excluir a instituição "${nome}"?`
        );

        if (!confirmar) return;

        try {

            const resposta = await fetch(
                `${API_URL}/api/orgaos/${id}`,
                {
                    method: "DELETE",

                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            await verificarResposta(resposta);

            alert("Instituição excluída com sucesso!");

            await carregarOrgaos();

        } catch (erro) {

            console.error(erro);

            alert(
                "Não foi possível excluir a instituição.\n\n" +
                erro.message
            );
        }
    }

    
        // INICIAR PÁGINA
    carregarOrgaos();

});
