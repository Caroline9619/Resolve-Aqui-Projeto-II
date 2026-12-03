
const API_URL = "http://localhost:8080";

let ocorrencias = [];
let ocorrenciaAtiva = null;
let analisesServidor = [];

document.addEventListener("DOMContentLoaded", function () {

    carregarOcorrencias();

    document.getElementById("btnAtualizar")
        .addEventListener("click", atualizarOcorrencia);
        document.getElementById("btnConcluirGestao")
    .addEventListener("click", concluirOcorrenciaGestao);

    
    // Atualiza a tabela automaticamente a cada 10 segundos
    setInterval(function () {
        if (!document.hidden) {
            carregarOcorrencias();
        }
    }, 10000);

    // Carrega os órgãos externos cadastrados
carregarOrgaosGestao();

// Mostra ou esconde os campos conforme a decisão
document.getElementById("tipoDecisao")
    .addEventListener("change", controlarCamposDecisao);

    document.getElementById("orgaoGestao")
    .addEventListener("change", exibirContatoOrgaoGestao);

});

// CARREGAR ÓRGÃOS EXTERNOS
async function carregarOrgaosGestao() {

    const token = localStorage.getItem("token");
    const select = document.getElementById("orgaoGestao");

    try {

        const resposta = await fetch(`${API_URL}/api/orgaos`, {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar os órgãos.");
        }

        const orgaos = await resposta.json();

        select.innerHTML = '<option value="">Selecione um órgão</option>';

        orgaos.forEach(function (orgao) {

            const opcao = document.createElement("option");

            opcao.value = orgao.id;
            opcao.textContent = orgao.nome;

            select.appendChild(opcao);

        });

    } catch (erro) {

        console.error("Erro ao carregar órgãos:", erro);
        select.innerHTML = '<option value="">Erro ao carregar órgãos</option>';

    }
}


// CONTROLAR CAMPOS DA DECISÃO
function controlarCamposDecisao() {

    const decisao = document.getElementById("tipoDecisao").value;

    const campoOrgao = document.getElementById("campoOrgaoGestao");

    campoOrgao.hidden = decisao !== "ENCAMINHAR_ORGAO";

}

// EXIBIR CONTATOS DO ÓRGÃO SELECIONADO
async function exibirContatoOrgaoGestao() {

    const idOrgao = document.getElementById("orgaoGestao").value;
    const painel = document.getElementById("contatoOrgaoGestao");

    painel.innerHTML = "";

    if (!idOrgao) {
        return;
    }

    const token = localStorage.getItem("token");

    try {

        const resposta = await fetch(`${API_URL}/api/orgaos`, {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível consultar os contatos.");
        }

        const orgaos = await resposta.json();

        const orgao = orgaos.find(function (item) {
            return String(item.id) === String(idOrgao);
        });

        if (!orgao) {
            painel.textContent = "Órgão não encontrado.";
            return;
        }

        painel.innerHTML = `
            <p><strong>Responsável:</strong> ${orgao.responsavel || "Não informado"}</p>
            <p><strong>Telefone:</strong> ${orgao.telefone || "Não informado"}</p>
            <p><strong>E-mail:</strong> ${orgao.email || "Não informado"}</p>
            <p><strong>Endereço:</strong> ${orgao.endereco || "Não informado"}</p>
            <p><strong>Descrição:</strong> ${orgao.descricao || "Não informada"}</p>
        `;

    } catch (erro) {

        console.error("Erro ao consultar contatos:", erro);
        painel.textContent = "Não foi possível carregar os contatos do órgão.";

    }
}

// BUSCAR OCORRÊNCIAS NA API
// BUSCAR ANÁLISES REALIZADAS PELOS SERVIDORES
async function carregarAnalisesServidor() {

    const token = localStorage.getItem("token");

    try {

        const resposta = await fetch(`${API_URL}/api/analises`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar as análises dos servidores.");
        }

        analisesServidor = await resposta.json();

    } catch (erro) {

        console.error("Erro ao carregar análises:", erro);
        analisesServidor = [];

    }
}
async function carregarOcorrencias() {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }
await carregarAnalisesServidor();

    // Guarda a ocorrência que está selecionada
    const idSelecionado = ocorrenciaAtiva
        ? ocorrenciaAtiva.id
        : null;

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

        // Recupera a seleção após atualizar a tabela
        if (idSelecionado) {

            const atualizada = ocorrencias.find(function (item) {
                return String(item.id) === String(idSelecionado);
            });

            if (atualizada) {

                ocorrenciaAtiva = atualizada;

                const radio = document.querySelector(
                    `input[name="ocorrencia"][value="${idSelecionado}"]`
                );

                if (radio) {
                    radio.checked = true;
                }

                document.getElementById("statusAtual").textContent =
                    atualizada.status || "";

            } else {
                ocorrenciaAtiva = null;
            }
        }

    } catch (erro) {

        console.error("Erro ao carregar ocorrências:", erro);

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

// EXIBIR ANÁLISE REALIZADA PELO SERVIDOR
const painelAnalise = document.getElementById("painelAnaliseServidor");

const analiseServidor = analisesServidor.find(function (analise) {
    return String(analise.ocorrenciaId) === String(ocorrenciaAtiva.id);
});

if (analiseServidor && analiseServidor.solucaoServidor) {

    painelAnalise.hidden = false;

    document.getElementById("solucaoServidorGestao").value =
        analiseServidor.solucaoServidor || "Não informada";

    document.getElementById("profissionalServidorGestao").textContent =
        analiseServidor.profissionalResponsavel || "Não informado";

    document.getElementById("prazoServidorGestao").textContent =
        analiseServidor.prazoResolucao
            ? analiseServidor.prazoResolucao.split("-").reverse().join("/")
            : "Não informado";

    document.getElementById("justificativaServidorGestao").value =
        analiseServidor.justificativaEncaminhamento || "Não houve encaminhamento à Gestão Municipal.";

} else {

    painelAnalise.hidden = true;

    document.getElementById("solucaoServidorGestao").value = "";
    document.getElementById("profissionalServidorGestao").textContent = "";
    document.getElementById("prazoServidorGestao").textContent = "";
    document.getElementById("justificativaServidorGestao").value = "";

}
    
   document.getElementById("solucao").value = "";
document.getElementById("novoPrazo").value = "";

document.getElementById("tipoDecisao").value = "";
document.getElementById("profissionalResponsavel").value = "";

document.getElementById("orgaoGestao").value = "";
document.getElementById("justificativaOrgaoGestao").value = "";
document.getElementById("contatoOrgaoGestao").innerHTML = "";

controlarCamposDecisao();
    
}

// ATUALIZAR OCORRÊNCIA
// REGISTRAR DECISÃO DA GESTÃO MUNICIPAL
// REGISTRAR DECISÃO DA GESTÃO MUNICIPAL
async function atualizarOcorrencia() {

    if (!ocorrenciaAtiva) {
        alert("Selecione uma ocorrência primeiro.");
        return;
    }

    const tipoDecisao = document.getElementById("tipoDecisao").value;
    const token = localStorage.getItem("token");

    if (!tipoDecisao) {
        alert("Selecione o tipo de decisão.");
        return;
    }

    try {

        // OPÇÃO 3: ENCAMINHAR PARA ÓRGÃO EXTERNO
        if (tipoDecisao === "ENCAMINHAR_ORGAO") {

            const orgaoId = document.getElementById("orgaoGestao").value;

            const justificativa = document
                .getElementById("justificativaOrgaoGestao")
                .value.trim();

            if (!orgaoId) {
                alert("Selecione o órgão responsável.");
                return;
            }

            if (!justificativa) {
                alert("Informe a justificativa do encaminhamento.");
                document.getElementById("justificativaOrgaoGestao").focus();
                return;
            }

            const resposta = await fetch(`${API_URL}/api/encaminhamentos`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify({
                    observacao: justificativa,
                    ocorrenciaId: ocorrenciaAtiva.id,
                    orgaoId: Number(orgaoId)
                })
            });

            const dados = await resposta.json();

            if (!resposta.ok) {
                throw new Error(
                    dados.message ||
                    dados.mensagem ||
                    "Não foi possível encaminhar a ocorrência."
                );
            }

            alert("Ocorrência encaminhada ao órgão externo com sucesso!");

        } else {

            // OPÇÕES 1 E 2: APROVAR OU DEFINIR OUTRA PROVIDÊNCIA

            const descricao = document.getElementById("solucao").value.trim();

            const profissionalResponsavel = document
                .getElementById("profissionalResponsavel")
                .value.trim();

            const prazoResolucao = document.getElementById("novoPrazo").value;

            if (!descricao) {
                alert("Descreva a providência definida pela Gestão.");
                document.getElementById("solucao").focus();
                return;
            }

            if (!profissionalResponsavel) {
                alert("Informe o profissional responsável.");
                document.getElementById("profissionalResponsavel").focus();
                return;
            }

            if (!prazoResolucao) {
                alert("Informe o prazo para resolução.");
                document.getElementById("novoPrazo").focus();
                return;
            }

            const resposta = await fetch(`${API_URL}/api/atendimentos`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify({
                    descricao: descricao,
                    ocorrenciaId: ocorrenciaAtiva.id,
                    tipoDecisao: tipoDecisao,
                    profissionalResponsavel: profissionalResponsavel,
                    prazoResolucao: prazoResolucao,
                    registradoPor: "Gestão Municipal"
                })
            });

            const dados = await resposta.json();

            if (!resposta.ok) {
                throw new Error(
                    dados.message ||
                    dados.mensagem ||
                    "Não foi possível registrar a decisão."
                );
            }

            alert("Decisão da Gestão Municipal registrada com sucesso!");
        }

        ocorrenciaAtiva = null;

        await carregarOcorrencias();

        document.getElementById("painelOcorrencia").classList.add("oculto");
        document.getElementById("painelVazio").classList.remove("oculto");

    } catch (erro) {

        console.error("Erro ao registrar decisão:", erro);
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

    localStorage.setItem(
        "ocorrenciaEncaminhadaId",
        ocorrenciaAtiva.id
    );

    window.location.href = "orgao-competente.html";

}

// CONCLUIR OCORRÊNCIA PELA GESTÃO MUNICIPAL
async function concluirOcorrenciaGestao() {

    if (!ocorrenciaAtiva) {
        alert("Selecione uma ocorrência primeiro.");
        return;
    }

    if (!["EM_ATENDIMENTO", "ENCAMINHADA"].includes(ocorrenciaAtiva.status)) {
        alert("A Gestão Municipal só pode concluir ocorrências em atendimento ou encaminhadas a órgãos externos.");
        return;
    }

    const resultado = prompt(
        "Descreva a solução final e confirme que a providência foi executada:"
    );

    if (resultado === null) return;

    if (!resultado.trim()) {
        alert("Informe a solução realizada.");
        return;
    }

    const token = localStorage.getItem("token");

    try {
        const resposta = await fetch(`${API_URL}/api/conclusoes`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },
            body: JSON.stringify({
                resultado: resultado.trim(),
                ocorrenciaId: ocorrenciaAtiva.id,
                concluidoPor: "Gestão Municipal"
            })
        });

        const dados = await resposta.json().catch(() => ({}));

        if (!resposta.ok) {
            throw new Error(
                dados.message ||
                dados.mensagem ||
                "Não foi possível concluir a ocorrência."
            );
        }

        alert("Ocorrência concluída pela Gestão Municipal com sucesso!");

        ocorrenciaAtiva = null;

        await carregarOcorrencias();

        document.getElementById("painelOcorrencia").classList.add("oculto");
        document.getElementById("painelVazio").classList.remove("oculto");

    } catch (erro) {
        console.error("Erro ao concluir ocorrência:", erro);
        alert(erro.message);
    }
}