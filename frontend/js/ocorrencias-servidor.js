
const API_URL = "http://localhost:8080";

let ocorrencias = [];

document.addEventListener("DOMContentLoaded", function () {

    const prioridade = document.getElementById("filtroPrioridade");
    const categoria = document.getElementById("filtroCategoria");
    const status = document.getElementById("filtroStatus");

    const btnAnalisar = document.getElementById("btnAnalisar");
    const btnPrioridades = document.getElementById("btnVerPrioridades");
    const btnConcluir = document.getElementById("btnConcluir");

    carregarOcorrencias();

    prioridade.addEventListener("change", aplicarFiltros);
    categoria.addEventListener("change", aplicarFiltros);
    status.addEventListener("change", aplicarFiltros);

    // ABRIR ANÁLISE DA OCORRÊNCIA SELECIONADA
    btnAnalisar.addEventListener("click", function () {

        const selecionada = document.querySelector(
            'input[name="demandaSelecionada"]:checked'
        );

        if (!selecionada) {
            alert("Selecione uma demanda para analisar.");
            return;
        }

        localStorage.setItem(
            "demandaSelecionada",
            selecionada.dataset.protocolo
        );

        localStorage.setItem(
            "ocorrenciaIdSelecionada",
            selecionada.value
        );

        window.location.href = "analise-ocorrencia.html";
    });

// CONCLUIR OCORRÊNCIA
btnConcluir.addEventListener("click", async function () {

    const selecionada = document.querySelector(
        'input[name="demandaSelecionada"]:checked'
    );

    if (!selecionada) {
        alert("Selecione uma ocorrência para concluir.");
        return;
    }

    const ocorrencia = ocorrencias.find(
        item => String(item.id) === String(selecionada.value)
    );

    if (!ocorrencia) {
        alert("Não foi possível localizar a ocorrência.");
        return;
    }

    if (ocorrencia.status !== "EM_ATENDIMENTO") {
        alert("O servidor só pode concluir ocorrências que estejam em atendimento.");
        return;
    }

    const resultado = prompt(
        "Descreva a solução realizada para concluir esta ocorrência:"
    );

    if (resultado === null) {
        return;
    }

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
                ocorrenciaId: ocorrencia.id,
                concluidoPor: "Servidor"
            })
        });

        if (!resposta.ok) {
            const mensagem = await resposta.text();
            throw new Error(mensagem || "Não foi possível concluir a ocorrência.");
        }

        alert("Ocorrência concluída com sucesso!");

        await carregarOcorrencias();

    } catch (erro) {

        console.error("Erro ao concluir ocorrência:", erro);
        alert("Erro ao concluir ocorrência: " + erro.message);

    }

});

    btnPrioridades.addEventListener("click", function () {
        document.querySelector(".filtros-card").scrollIntoView({
            behavior: "smooth"
        });
    });

    // ATUALIZAÇÃO AUTOMÁTICA
    setInterval(function () {
        if (!document.hidden) {
            carregarOcorrencias();
        }
    }, 10000);

});


// BUSCAR OCORRÊNCIAS NA API

async function carregarOcorrencias() {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    const selecionada = document.querySelector(
        'input[name="demandaSelecionada"]:checked'
    );

    const protocoloSelecionado = selecionada
        ? selecionada.dataset.protocolo
        : null;

    try {

        const resposta = await fetch(`${API_URL}/api/ocorrencias`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (resposta.status === 401) {
            throw new Error("Sessão expirada. Entre novamente.");
        }

        if (resposta.status === 403) {
            throw new Error("Seu usuário não tem permissão para consultar as ocorrências.");
        }

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar as ocorrências.");
        }

        ocorrencias = await resposta.json();

        aplicarFiltros(protocoloSelecionado);

    } catch (erro) {

        console.error("Erro ao carregar ocorrências:", erro);

        const tabela = document.getElementById("tabelaOcorrencias");

        tabela.innerHTML = `
            <tr>
                <td colspan="5">${erro.message}</td>
            </tr>
        `;
    }
}


// FORMATAR PRIORIDADE

function formatarPrioridade(valor) {

    const prioridades = {
        BAIXA: "Baixa",
        MEDIA: "Média",
        ALTA: "Alta",
        CRITICA: "Crítica"
    };

    return prioridades[valor] || valor || "Não informada";
}


// FORMATAR STATUS

function formatarStatus(valor) {

    const status = {
        REGISTRADA: "Recebida",
        RECEBIDA: "Recebida",
        EM_ANALISE: "Em análise",
        EM_ATENDIMENTO: "Em atendimento",
        ENCAMINHADA: "Encaminhada",
        CONCLUIDA: "Concluída"
    };

    return status[valor] || valor || "Não informado";
}


// APLICAR FILTROS

function aplicarFiltros(protocoloSelecionado = null) {

    const prioridade = document.getElementById("filtroPrioridade").value;
    const categoria = document.getElementById("filtroCategoria").value;
    const status = document.getElementById("filtroStatus").value;

    const normalizar = texto => String(texto || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim();

    const filtradas = ocorrencias.filter(ocorrencia => {

        const prioridadeOcorrencia =
            formatarPrioridade(ocorrencia.prioridade);

        const statusOcorrencia =
            formatarStatus(ocorrencia.status);

        const prioridadeOK =
            prioridade === "Todas" ||
            normalizar(prioridadeOcorrencia) === normalizar(prioridade);

        const categoriaOK =
            categoria === "Todas" ||
            normalizar(ocorrencia.categoria) === normalizar(categoria);

        const statusOK =
            status === "Todos" ||
            normalizar(statusOcorrencia) === normalizar(status);

        return prioridadeOK && categoriaOK && statusOK;
    });

    montarTabela(filtradas, protocoloSelecionado);
}


// MONTAR TABELA

function montarTabela(lista, protocoloSelecionado = null) {

    const tabela = document.getElementById("tabelaOcorrencias");

    tabela.innerHTML = "";

    if (lista.length === 0) {

        tabela.innerHTML = `
            <tr>
                <td colspan="5">Nenhuma ocorrência encontrada.</td>
            </tr>
        `;

        return;
    }

    lista.forEach(ocorrencia => {

        const protocolo = ocorrencia.protocolo || "";

        const prioridade = formatarPrioridade(ocorrencia.prioridade);
        const status = formatarStatus(ocorrencia.status);

        const linha = document.createElement("tr");

        linha.innerHTML = `
            <td>
                <input
                    type="radio"
                    name="demandaSelecionada"
                    value="${ocorrencia.id}"
                    data-protocolo="${protocolo}"
                    ${protocolo === protocoloSelecionado ? "checked" : ""}
                >
            </td>

            <td>${protocolo}</td>

            <td>${ocorrencia.categoria || "Não informada"}</td>

            <td>
                <span class="prioridade">
                    ${prioridade}
                </span>
            </td>

            <td>
                <span class="status">
                    ${status}
                </span>
            </td>
        `;

        tabela.appendChild(linha);
    });
}
