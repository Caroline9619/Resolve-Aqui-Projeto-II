
const API_URL = "https://resolve-aqui-api.onrender.com";

let ocorrencias = [];
let ocorrenciaAtiva = null;
let analisesServidor = [];
let atendimentosGestao = [];
let atualizandoOcorrencia = false;
let concluindoOcorrenciaGestao = false;

document.addEventListener("DOMContentLoaded", function () {

    carregarOcorrencias();
    carregarSolicitacoesExclusao();
    carregarSolicitacoesDados();

const btnVerAtrasadasGestao = document.getElementById("btnVerAtrasadasGestao");

btnVerAtrasadasGestao.addEventListener("click", function () {
    const secaoAtrasadas = document.getElementById("secaoAtrasadasGestao");

    secaoAtrasadas.open = true;

    secaoAtrasadas.scrollIntoView({
        behavior: "smooth",
        block: "start"
    });
});

    document.getElementById("btnAtualizar")
        .addEventListener("click", atualizarOcorrencia);

    document.getElementById("btnConcluirGestao")
        .addEventListener("click", concluirOcorrenciaGestao);

    // Atualiza a tabela automaticamente a cada 10 segundos
    setInterval(function () {
    if (!document.hidden) {
        carregarOcorrencias();
        carregarSolicitacoesExclusao();
        carregarSolicitacoesDados();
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

// BUSCAR ATENDIMENTOS REGISTRADOS PELA GESTÃO
async function carregarAtendimentosGestao() {

    const token = localStorage.getItem("token");

    try {

        const resposta = await fetch(`${API_URL}/api/atendimentos`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar os atendimentos.");
        }

        const atendimentos = await resposta.json();

        // Considera somente os atendimentos registrados pela Gestão
        atendimentosGestao = atendimentos.filter(function (atendimento) {
            return atendimento.registradoPor === "Gestão Municipal";
        });

    } catch (erro) {

        console.error("Erro ao carregar atendimentos:", erro);
        atendimentosGestao = [];

    }

}


// CARREGAR SOLICITAÇÕES DE EXCLUSÃO DE CONTA
async function carregarSolicitacoesExclusao() {

    const token = localStorage.getItem("token");

    const tabela = document.getElementById("tabelaSolicitacoesExclusao");
    const contador = document.getElementById("qtdSolicitacoesExclusao");

    try {

        const resposta = await fetch(
            `${API_URL}/api/solicitacoes-exclusao/gestao`,
            {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar as solicitações.");
        }

        const solicitacoes = await resposta.json();

        tabela.innerHTML = "";
        contador.textContent = solicitacoes.length;

        if (solicitacoes.length === 0) {

            const linha = document.createElement("tr");
            const coluna = document.createElement("td");

            coluna.colSpan = 5;
            coluna.textContent = "Nenhuma solicitação de exclusão registrada.";

            linha.appendChild(coluna);
            tabela.appendChild(linha);

            return;
        }

        solicitacoes.forEach(function (solicitacao) {

            const linha = document.createElement("tr");

            const protocolo = document.createElement("td");
            protocolo.textContent = solicitacao.id;

            const data = document.createElement("td");
            data.textContent = solicitacao.dataSolicitacao
                ? new Date(solicitacao.dataSolicitacao).toLocaleString("pt-BR")
                : "Não informada";

            const motivo = document.createElement("td");
            motivo.textContent = solicitacao.motivo || "Não informado";

            const status = document.createElement("td");
            status.textContent = solicitacao.status;

            const acoes = document.createElement("td");

            if (solicitacao.status === "PENDENTE") {

                const btnAprovar = document.createElement("button");
                btnAprovar.textContent = "Aprovar";
                btnAprovar.className = "btn-aprovar";

                btnAprovar.addEventListener("click", function () {
                    analisarSolicitacaoExclusao(solicitacao.id, "APROVADA");
                });

                const btnRecusar = document.createElement("button");
                btnRecusar.textContent = "Recusar";
                btnRecusar.className = "btn-recusar";

                btnRecusar.addEventListener("click", function () {
                    analisarSolicitacaoExclusao(solicitacao.id, "RECUSADA");
                });

                acoes.appendChild(btnAprovar);
                acoes.appendChild(btnRecusar);

            } else {

                acoes.textContent = "Solicitação analisada";

            }

            linha.appendChild(protocolo);
            linha.appendChild(data);
            linha.appendChild(motivo);
            linha.appendChild(status);
            linha.appendChild(acoes);

            tabela.appendChild(linha);

        });

    } catch (erro) {

        console.error("Erro ao carregar solicitações:", erro);

        tabela.innerHTML = `
            <tr>
                <td colspan="5">
                    Não foi possível carregar as solicitações.
                </td>
            </tr>
        `;

    }
}

// CARREGAR SOLICITAÇÕES DE ACESSO AOS DADOS PESSOAIS
async function carregarSolicitacoesDados() {

    const token = localStorage.getItem("token");

    const tabela = document.getElementById("tabelaSolicitacoesDados");
    const contador = document.getElementById("qtdSolicitacoesDados");

    try {

        const resposta = await fetch(
            `${API_URL}/api/solicitacoes-dados/gestao`,
            {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar as solicitações de acesso aos dados.");
        }

        const solicitacoes = await resposta.json();

        tabela.innerHTML = "";
        contador.textContent = solicitacoes.length;

        if (solicitacoes.length === 0) {

            const linha = document.createElement("tr");
            const coluna = document.createElement("td");

            coluna.colSpan = 4;
            coluna.textContent = "Nenhuma solicitação de acesso aos dados registrada.";

            linha.appendChild(coluna);
            tabela.appendChild(linha);

            return;
        }

        solicitacoes.forEach(function (solicitacao) {

            const linha = document.createElement("tr");

            const protocolo = document.createElement("td");
            protocolo.textContent = solicitacao.id;

            const data = document.createElement("td");
            data.textContent = solicitacao.dataSolicitacao
                ? new Date(solicitacao.dataSolicitacao).toLocaleString("pt-BR")
                : "Não informada";

            const tipo = document.createElement("td");
            tipo.textContent = solicitacao.tipo || "Não informado";

            const status = document.createElement("td");
status.textContent = solicitacao.status || "Não informado";

const acoes = document.createElement("td");

if (solicitacao.status === "PENDENTE") {

    const btnAprovar = document.createElement("button");
    btnAprovar.textContent = "Aprovar";
    btnAprovar.className = "btn-aprovar";

    btnAprovar.addEventListener("click", function () {
        analisarSolicitacaoDados(solicitacao.id, "APROVADA");
    });

    const btnRecusar = document.createElement("button");
    btnRecusar.textContent = "Recusar";
    btnRecusar.className = "btn-recusar";

    btnRecusar.addEventListener("click", function () {
        analisarSolicitacaoDados(solicitacao.id, "RECUSADA");
    });

    acoes.appendChild(btnAprovar);
    acoes.appendChild(btnRecusar);

} else {

    acoes.textContent = "Solicitação analisada";

}

linha.appendChild(protocolo);
linha.appendChild(data);
linha.appendChild(tipo);
linha.appendChild(status);
linha.appendChild(acoes);

tabela.appendChild(linha);

        });

    } catch (erro) {

        console.error("Erro ao carregar solicitações de acesso aos dados:", erro);

        tabela.innerHTML = `
            <tr>
                <td colspan="4">Não foi possível carregar as solicitações.</td>
            </tr>
        `;

    }
}

// APROVAR OU RECUSAR SOLICITAÇÃO DE ACESSO AOS DADOS
async function analisarSolicitacaoDados(id, decisao) {

    const token = localStorage.getItem("token");

    const mensagem = decisao === "APROVADA"
        ? "Deseja aprovar esta solicitação de acesso aos dados?"
        : "Deseja recusar esta solicitação de acesso aos dados?";

    if (!confirm(mensagem)) {
        return;
    }

    try {

        const resposta = await fetch(
            `${API_URL}/api/solicitacoes-dados/${id}/decisao`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify({
                    decisao: decisao
                })
            }
        );

        const dados = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                dados.message ||
                dados.mensagem ||
                "Não foi possível registrar a decisão."
            );
        }

        alert(
            decisao === "APROVADA"
                ? "Solicitação aprovada com sucesso!"
                : "Solicitação recusada com sucesso!"
        );

        carregarSolicitacoesDados();

    } catch (erro) {

        console.error("Erro ao analisar solicitação de dados:", erro);
        alert(erro.message || "Erro ao analisar a solicitação.");

    }
}

// APROVAR OU RECUSAR SOLICITAÇÃO
async function analisarSolicitacaoExclusao(id, decisao) {

    const token = localStorage.getItem("token");

    const mensagem = decisao === "APROVADA"
        ? "Deseja aprovar esta solicitação?"
        : "Deseja recusar esta solicitação?";

    if (!confirm(mensagem)) {
        return;
    }

    try {

        const resposta = await fetch(
            `${API_URL}/api/solicitacoes-exclusao/${id}/decisao`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify({
                    decisao: decisao
                })
            }
        );

        if (!resposta.ok) {
            const erro = await resposta.json().catch(() => ({}));

            throw new Error(
                erro.message || erro.error || "Não foi possível registrar a decisão."
            );
        }

        alert(
            decisao === "APROVADA"
                ? "Solicitação aprovada com sucesso!"
                : "Solicitação recusada com sucesso!"
        );

        carregarSolicitacoesExclusao();

    } catch (erro) {

        console.error("Erro ao analisar solicitação:", erro);
        alert(erro.message || "Erro ao analisar a solicitação.");

    }
}

// CALCULAR ALERTAS DE PRAZO
function atualizarAlertas() {

    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);

    const limiteProximo = new Date(hoje);
    limiteProximo.setDate(limiteProximo.getDate() + 3);

    const prazosPorOcorrencia = new Map();

    // Adiciona os prazos das análises dos servidores
    analisesServidor.forEach(function (analise) {

        if (!analise.prazoResolucao || !analise.ocorrenciaId) {
            return;
        }

        prazosPorOcorrencia.set(
            String(analise.ocorrenciaId),
            analise.prazoResolucao
        );

    });

    // Adiciona os prazos dos atendimentos da Gestão
    atendimentosGestao.forEach(function (atendimento) {

        if (!atendimento.prazoResolucao || !atendimento.ocorrenciaId) {
            return;
        }

        const id = String(atendimento.ocorrenciaId);
        const prazoAtual = prazosPorOcorrencia.get(id);

        // Mantém o prazo mais recente registrado
        if (!prazoAtual || atendimento.prazoResolucao > prazoAtual) {
            prazosPorOcorrencia.set(id, atendimento.prazoResolucao);
        }

    });

    let quantidadeAtrasadas = 0;
    let quantidadeVencendo = 0;

    ocorrencias.forEach(function (ocorrencia) {

        if (ocorrencia.status === "CONCLUIDA") {
            return;
        }

        const prazo = prazosPorOcorrencia.get(String(ocorrencia.id));

        if (!prazo) {
            return;
        }

        const partes = prazo.split("-");

        const dataPrazo = new Date(
            Number(partes[0]),
            Number(partes[1]) - 1,
            Number(partes[2])
        );

        if (dataPrazo < hoje) {

            quantidadeAtrasadas++;

        } else if (dataPrazo <= limiteProximo) {

            quantidadeVencendo++;

        }

    });

    document.getElementById("qtdAtrasadas").textContent =
        quantidadeAtrasadas;

    document.getElementById("qtdVencendo").textContent =
        quantidadeVencendo;

}


// BUSCAR OCORRÊNCIAS NA API
async function carregarOcorrencias() {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    await carregarAnalisesServidor();
    await carregarAtendimentosGestao();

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

atualizarAlertas();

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


 // MONTAR AS TABELAS POR SITUAÇÃO
function montarTabela(lista) {

    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);

    // Organizar os prazos por ocorrência
    const prazosPorOcorrencia = new Map();

    analisesServidor.forEach(function (analise) {

        if (analise.prazoResolucao && analise.ocorrenciaId) {
            prazosPorOcorrencia.set(
                String(analise.ocorrenciaId),
                analise.prazoResolucao
            );
        }

    });

    atendimentosGestao.forEach(function (atendimento) {

        if (!atendimento.prazoResolucao || !atendimento.ocorrenciaId) {
            return;
        }

        const id = String(atendimento.ocorrenciaId);
        const prazoAtual = prazosPorOcorrencia.get(id);

        if (!prazoAtual || atendimento.prazoResolucao > prazoAtual) {
            prazosPorOcorrencia.set(id, atendimento.prazoResolucao);
        }

    });

    // Separar as ocorrências
    const aguardando = lista.filter(function (ocorrencia) {
    return (
        ocorrencia.status === "REGISTRADA" ||
        ocorrencia.status === "EM_ANALISE"
    );
});
    const encaminhadas = lista.filter(function (ocorrencia) {
        return ocorrencia.status === "ENCAMINHADA";
    });

    const emAtendimento = lista.filter(function (ocorrencia) {
        return ocorrencia.status === "EM_ATENDIMENTO";
    });

    const concluidas = lista.filter(function (ocorrencia) {
        return ocorrencia.status === "CONCLUIDA";
    });

    // Identificar ocorrências atrasadas
    const atrasadas = lista.filter(function (ocorrencia) {

        if (ocorrencia.status === "CONCLUIDA") {
            return false;
        }

        const prazo = prazosPorOcorrencia.get(String(ocorrencia.id));

        if (!prazo) {
            return false;
        }

        const partes = prazo.split("-");

        const dataPrazo = new Date(
            Number(partes[0]),
            Number(partes[1]) - 1,
            Number(partes[2])
        );

        dataPrazo.setHours(0, 0, 0, 0);

        return dataPrazo < hoje;

    });

    // Atualizar cada tabela
    preencherTabelaGestao("tabelaAguardandoGestao", aguardando);
    preencherTabelaGestao("tabelaEncaminhadasGestao", encaminhadas);
    preencherTabelaGestao("tabelaAtendimentoGestao", emAtendimento);
    preencherTabelaGestao("tabelaAtrasadasGestao", atrasadas);
    preencherTabelaGestao("tabelaConcluidasGestao", concluidas);

    // Atualizar contadores
    document.getElementById("qtdAguardandoGestao").textContent = aguardando.length;
    document.getElementById("qtdEncaminhadasGestao").textContent = encaminhadas.length;
    document.getElementById("qtdAtendimentoGestao").textContent = emAtendimento.length;
    document.getElementById("qtdListaAtrasadasGestao").textContent = atrasadas.length;
    document.getElementById("qtdConcluidasGestao").textContent = concluidas.length;

}


// PREENCHER UMA TABELA
function preencherTabelaGestao(idTabela, lista) {

    const corpoTabela = document.getElementById(idTabela);

    corpoTabela.innerHTML = "";

    if (lista.length === 0) {

        corpoTabela.innerHTML = `
            <tr>
                <td colspan="7">Nenhuma ocorrência nesta seção.</td>
            </tr>
        `;

        return;
    }

    lista.forEach(function (ocorrencia) {

        const linha = document.createElement("tr");

        linha.dataset.id = ocorrencia.id;

        linha.innerHTML = `
            <td>
                <input type="radio"
                    name="ocorrencia"
                    value="${ocorrencia.id}">
            </td>

            <td>${ocorrencia.protocolo || "Não informado"}</td>

            <td>${ocorrencia.descricao || ocorrencia.titulo || ""}</td>

            <td>${ocorrencia.localizacao || "Não informada"}</td>

            <td>
                ${ocorrencia.fotoVideo ? "Disponível" : "Sem anexo"}
            </td>

            <td>${ocorrencia.prioridade || "Não informada"}</td>

            <td>${ocorrencia.status || "Não informado"}</td>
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
            analiseServidor.justificativaEncaminhamento ||
            "Não houve encaminhamento à Gestão Municipal.";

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

async function atualizarOcorrencia() {

    if (!ocorrenciaAtiva) {
        alert("Selecione uma ocorrência primeiro.");
        return;
    }

    if (atualizandoOcorrencia) {
        return;
    }

    const tipoDecisao = document.getElementById("tipoDecisao").value;
    const token = localStorage.getItem("token");

    if (!tipoDecisao) {
        alert("Selecione o tipo de decisão.");
        return;
    }

    const btnAtualizar = document.getElementById("btnAtualizar");
    let textoOriginalAtualizar = "";
    let bloqueouBotao = false;

    try {

        // ENCAMINHAR PARA ÓRGÃO EXTERNO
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

            // BLOQUEAR CLIQUES DUPLICADOS
            atualizandoOcorrencia = true;
            textoOriginalAtualizar = btnAtualizar.innerHTML;
            btnAtualizar.disabled = true;
            btnAtualizar.textContent = "Atualizando...";
            bloqueouBotao = true;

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

            // APROVAR OU DEFINIR OUTRA PROVIDÊNCIA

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

            // BLOQUEAR CLIQUES DUPLICADOS
            atualizandoOcorrencia = true;
            textoOriginalAtualizar = btnAtualizar.innerHTML;
            btnAtualizar.disabled = true;
            btnAtualizar.textContent = "Atualizando...";
            bloqueouBotao = true;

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

    } finally {

        if (bloqueouBotao) {
            atualizandoOcorrencia = false;
            btnAtualizar.disabled = false;
            btnAtualizar.innerHTML = textoOriginalAtualizar;
        }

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

    if (concluindoOcorrenciaGestao) {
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
    const btnConcluir = document.getElementById("btnConcluirGestao");

    let textoOriginalConcluir = "";
    let bloqueouBotao = false;

    try {

        // BLOQUEAR CLIQUES DUPLICADOS
        concluindoOcorrenciaGestao = true;
        textoOriginalConcluir = btnConcluir.innerHTML;

        btnConcluir.disabled = true;
        btnConcluir.textContent = "Concluindo...";

        bloqueouBotao = true;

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

        // GUARDA OS DADOS PARA A PÁGINA DE RESULTADO
        localStorage.setItem(
            "resultadoGestao",
            JSON.stringify({
                id: ocorrenciaAtiva.id,
                protocolo: ocorrenciaAtiva.protocolo,
                categoria: ocorrenciaAtiva.categoria,
                cidadao: ocorrenciaAtiva.nomeUsuario ||
                    ocorrenciaAtiva.nomeCidadao ||
                    "Não informado",
                status: "CONCLUIDA",
                dataAnalise: new Date().toLocaleDateString("pt-BR"),
                resultado: resultado.trim()
            })
        );

        // ENCAMINHA PARA A PÁGINA DE RESULTADO
        window.location.href = "resultado-analise-gestao.html";

    } catch (erro) {

        console.error("Erro ao concluir ocorrência:", erro);
        alert(erro.message);

    } finally {

        if (bloqueouBotao) {
            concluindoOcorrenciaGestao = false;
            btnConcluir.disabled = false;
            btnConcluir.innerHTML = textoOriginalConcluir;
        }

    }

}
