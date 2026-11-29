
const API_URL = "http://localhost:8080";

let ocorrencias = [];
let ocorrenciaAtiva = null;

document.addEventListener("DOMContentLoaded", function () {
    carregarOcorrencias();

    document.getElementById("btnAtualizar")
        .addEventListener("click", atualizarOcorrencia);

    document.getElementById("btnEncaminhar")
        .addEventListener("click", encaminharOcorrencia);
});

// BUSCAR OCORRÊNCIAS NA API
async function carregarOcorrencias() {
    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    try {
        const resposta = await fetch(`${API_URL}/api/ocorrencias`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar as ocorrências.");
        }

        ocorrencias = await resposta.json();

        montarTabela(ocorrencias);

    } catch (erro) {
        console.error("Erro ao carregar ocorrências:", erro);
        alert(erro.message);
    }
}

// MONTAR A TABELA COM OS DADOS DA API
function montarTabela(lista) {
    const corpoTabela = document.getElementById("corpoTabelaOcorrencias");

    corpoTabela.innerHTML = "";

    if (lista.length === 0) {
        corpoTabela.innerHTML = `
            <tr>
                <td colspan="7">Nenhuma ocorrência cadastrada.</td>
            </tr>
        `;
        return;
    }

    lista.forEach(function (ocorrencia) {
        const linha = document.createElement("tr");

        linha.dataset.id = ocorrencia.id;

        linha.innerHTML = `
            <td>
                <input type="radio" name="ocorrencia" value="${ocorrencia.id}">
            </td>

            <td>${ocorrencia.protocolo || "Não informado"}</td>

            <td>${ocorrencia.descricao || ocorrencia.titulo || ""}</td>

            <td>${ocorrencia.localizacao || "Não informada"}</td>

            <td>
                ${ocorrencia.fotoVideo ? "Disponível" : "Sem anexo"}
            </td>

            <td>${ocorrencia.prioridade || "Não informada"}</td>

            <td>${ocorrencia.status || "Recebida"}</td>
        `;

        corpoTabela.appendChild(linha);
    });

    corpoTabela.querySelectorAll("input[name='ocorrencia']")
        .forEach(function (radio) {
            radio.addEventListener("change", function () {
                selecionarOcorrencia(radio.value);
            });
        });
}

// SELECIONAR OCORRÊNCIA
function selecionarOcorrencia(id) {
    ocorrenciaAtiva = ocorrencias.find(function (item) {
        return String(item.id) === String(id);
    });

    if (!ocorrenciaAtiva) return;

    document.getElementById("painelVazio").classList.add("oculto");
    document.getElementById("painelOcorrencia").classList.remove("oculto");

    document.getElementById("protocolo").textContent =
        ocorrenciaAtiva.protocolo || "";

    document.getElementById("endereco").textContent =
        ocorrenciaAtiva.localizacao || "Não informado";

    document.getElementById("prioridade").textContent =
        ocorrenciaAtiva.prioridade || "";

    document.getElementById("statusAtual").textContent =
        ocorrenciaAtiva.status || "";

    document.getElementById("descricao").value =
        ocorrenciaAtiva.descricao || ocorrenciaAtiva.titulo || "";

    const listaAnexos = document.getElementById("listaAnexos");

    listaAnexos.innerHTML = "";

    if (ocorrenciaAtiva.fotoVideo) {
        const anexo = document.createElement("p");
        anexo.textContent = ocorrenciaAtiva.fotoVideo;
        listaAnexos.appendChild(anexo);
    } else {
        listaAnexos.textContent = "Nenhum anexo enviado.";
    }

    document.getElementById("solucao").value = "";
    document.getElementById("novoPrazo").value = "";
    document.getElementById("novoStatus").value = "";
}

// ATUALIZAR OCORRÊNCIA

async function atualizarOcorrencia() {
    if (!ocorrenciaAtiva) {
        alert("Selecione uma ocorrência primeiro.");
        return;
    }

    const resultado = document.getElementById("solucao").value.trim();
    const token = localStorage.getItem("token");

    if (!resultado) {
        alert("Descreva a solução ou o resultado da análise.");
        document.getElementById("solucao").focus();
        return;
    }

    try {
        const resposta = await fetch(`${API_URL}/api/analises`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },
            body: JSON.stringify({
                resultado: resultado,
                observacao: "",
                ocorrenciaId: ocorrenciaAtiva.id
            })
        });

        const dados = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                dados.message ||
                dados.mensagem ||
                "Não foi possível salvar a análise."
            );
        }

        alert("Análise registrada com sucesso!");

        await carregarOcorrencias();

        document.getElementById("painelOcorrencia").classList.add("oculto");
        document.getElementById("painelVazio").classList.remove("oculto");

        ocorrenciaAtiva = null;

    } catch (erro) {
        console.error("Erro ao registrar análise:", erro);
        alert(erro.message);
    }
}


// ENCAMINHAR OCORRÊNCIA
function encaminharOcorrencia() {
    if (!ocorrenciaAtiva) {
        alert("Selecione uma ocorrência primeiro.");
        return;
    }

    localStorage.setItem(
        "ocorrenciaEncaminhadaProtocolo",
        ocorrenciaAtiva.protocolo
    );

    window.location.href = "orgao-competente.html";
}
