
const API_URL = "https://resolve-aqui-api.onrender.com";

let ocorrencias = [];
let analisesServidor = [];
let atendimentos = [];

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

    // ANALISAR OCORRÊNCIA
    btnAnalisar.addEventListener("click", function () {

        const selecionada = document.querySelector(
            'input[name="demandaSelecionada"]:checked'
        );

        if (!selecionada) {
            alert("Selecione uma ocorrência para analisar.");
            return;
        }

        const ocorrencia = ocorrencias.find(
            item => String(item.id) === String(selecionada.value)
        );

        if (!ocorrencia) {
            alert("Não foi possível localizar a ocorrência.");
            return;
        }

        if (
            ocorrencia.status !== "REGISTRADA" &&
            ocorrencia.status !== "RECEBIDA" &&
            ocorrencia.status !== "EM_ANALISE"
        ) {
            alert("Esta ocorrência não está disponível para análise.");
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

            btnConcluir.disabled = true;
            btnConcluir.textContent = "Concluindo...";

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
                throw new Error(
                    mensagem || "Não foi possível concluir a ocorrência."
                );
            }

            localStorage.setItem("resultadoServidor", JSON.stringify({
                categoria: ocorrencia.categoria || "Não informada",
                protocolo: ocorrencia.protocolo || "",
                cidadao: ocorrencia.nomeCidadao ||
                         ocorrencia.nomeUsuario ||
                         "Não informado",
                status: "Concluída",
                encaminhado: false,
                resultado: resultado.trim()
            }));

            alert("Ocorrência concluída com sucesso!");

            window.location.href = "resultado-analise-servidor.html";

        } catch (erro) {

            console.error("Erro ao concluir ocorrência:", erro);
            alert("Erro ao concluir ocorrência: " + erro.message);

            btnConcluir.disabled = false;
            btnConcluir.textContent = "Concluir Ocorrência";

        }

    });

    // VISUALIZAR OCORRÊNCIAS ATRASADAS
   btnPrioridades.addEventListener("click", function () {

    const secaoAtrasadas = document.getElementById("secaoAtrasadas");

    secaoAtrasadas.open = true;

    secaoAtrasadas.scrollIntoView({
        behavior: "smooth",
        block: "start"
    });

});

    // ATUALIZAÇÃO AUTOMÁTICA
    setInterval(function () {

        if (!document.hidden) {
            carregarOcorrencias();
        }

    }, 10000);

});


// BUSCAR ANÁLISES
async function carregarAnalisesServidor() {

    const token = localStorage.getItem("token");

    const resposta = await fetch(`${API_URL}/api/analises`, {
        headers: {
            "Authorization": `Bearer ${token}`
        }
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível carregar os prazos das análises.");
    }

    analisesServidor = await resposta.json();

}


// BUSCAR ATENDIMENTOS
async function carregarAtendimentos() {

    const token = localStorage.getItem("token");

    const resposta = await fetch(`${API_URL}/api/atendimentos`, {
        headers: {
            "Authorization": `Bearer ${token}`
        }
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível carregar os prazos dos atendimentos.");
    }

    atendimentos = await resposta.json();

}


// OBTER PRAZOS POR OCORRÊNCIA
function obterPrazosPorOcorrencia() {

    const prazos = new Map();

    analisesServidor.forEach(function (analise) {

        if (!analise.prazoResolucao || !analise.ocorrenciaId) {
            return;
        }

        const id = String(analise.ocorrenciaId);
        const prazoAtual = prazos.get(id);

        if (!prazoAtual || analise.prazoResolucao > prazoAtual) {
            prazos.set(id, analise.prazoResolucao);
        }

    });

    atendimentos
        .filter(atendimento =>
            atendimento.registradoPor === "Gestão Municipal"
        )
        .forEach(function (atendimento) {

            if (!atendimento.prazoResolucao || !atendimento.ocorrenciaId) {
                return;
            }

            const id = String(atendimento.ocorrenciaId);
            const prazoAtual = prazos.get(id);

            if (!prazoAtual || atendimento.prazoResolucao > prazoAtual) {
                prazos.set(id, atendimento.prazoResolucao);
            }

        });

    return prazos;

}


// VERIFICAR SE O PRAZO ESTÁ ATRASADO
function prazoEstaAtrasado(ocorrencia, prazos) {

    if (ocorrencia.status === "CONCLUIDA") {
        return false;
    }

    const prazo = prazos.get(String(ocorrencia.id));

    if (!prazo) {
        return false;
    }

    const partes = prazo.split("-");

    const dataPrazo = new Date(
        Number(partes[0]),
        Number(partes[1]) - 1,
        Number(partes[2])
    );

    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);

    return dataPrazo < hoje;

}


// ATUALIZAR ALERTAS
function atualizarAlertas() {

    const prazos = obterPrazosPorOcorrencia();

    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);

    const limiteProximo = new Date(hoje);
    limiteProximo.setDate(limiteProximo.getDate() + 3);

    let atrasadas = 0;
    let vencendo = 0;

    ocorrencias.forEach(function (ocorrencia) {

        if (ocorrencia.status === "CONCLUIDA") {
            return;
        }

        const prazo = prazos.get(String(ocorrencia.id));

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
            atrasadas++;
        } else if (dataPrazo <= limiteProximo) {
            vencendo++;
        }

    });

    document.getElementById("qtdAtrasadas").textContent = atrasadas;
    document.getElementById("qtdVencendo").textContent = vencendo;

}


// CARREGAR OCORRÊNCIAS DA API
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

    const idSelecionado = selecionada
        ? selecionada.value
        : null;

    try {

        await carregarAnalisesServidor();
        await carregarAtendimentos();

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

        atualizarAlertas();

        aplicarFiltros(protocoloSelecionado, idSelecionado);

    } catch (erro) {

        console.error("Erro ao carregar ocorrências:", erro);

        const tabelas = [
            "tabelaRegistradas",
            "tabelaEmAnalise",
            "tabelaEncaminhadas",
            "tabelaEmAtendimento",
            "tabelaAtrasadas",
            "tabelaConcluidas"
        ];

        tabelas.forEach(function (id) {

            document.getElementById(id).innerHTML = `
                <tr>
                    <td colspan="5">${erro.message}</td>
                </tr>
            `;

        });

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


// APLICAR FILTROS E DISTRIBUIR AS OCORRÊNCIAS
function aplicarFiltros(
    protocoloSelecionado = null,
    idSelecionado = null
) {

    const prioridade = document.getElementById("filtroPrioridade").value;
    const categoria = document.getElementById("filtroCategoria").value;
    const status = document.getElementById("filtroStatus").value;

    const normalizar = texto => String(texto || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim();

    const filtradas = ocorrencias.filter(function (ocorrencia) {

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

    const prazos = obterPrazosPorOcorrencia();

    const registradas = filtradas.filter(item =>
        item.status === "REGISTRADA" ||
        item.status === "RECEBIDA"
    );

    const emAnalise = filtradas.filter(item =>
        item.status === "EM_ANALISE"
    );

    const encaminhadas = filtradas.filter(item =>
        item.status === "ENCAMINHADA"
    );

    const emAtendimento = filtradas.filter(item =>
        item.status === "EM_ATENDIMENTO"
    );

    const concluidas = filtradas.filter(item =>
        item.status === "CONCLUIDA"
    );

    const atrasadas = filtradas.filter(item =>
        prazoEstaAtrasado(item, prazos)
    );

    montarTabela("tabelaRegistradas", registradas, protocoloSelecionado, idSelecionado);
    montarTabela("tabelaEmAnalise", emAnalise, protocoloSelecionado, idSelecionado);
    montarTabela("tabelaEncaminhadas", encaminhadas, protocoloSelecionado, idSelecionado);
    montarTabela("tabelaEmAtendimento", emAtendimento, protocoloSelecionado, idSelecionado);
    montarTabela("tabelaAtrasadas", atrasadas, protocoloSelecionado, idSelecionado);
    montarTabela("tabelaConcluidas", concluidas, protocoloSelecionado, idSelecionado);

    document.getElementById("qtdRegistradas").textContent = registradas.length;
    document.getElementById("qtdEmAnalise").textContent = emAnalise.length;
    document.getElementById("qtdEncaminhadas").textContent = encaminhadas.length;
    document.getElementById("qtdEmAtendimento").textContent = emAtendimento.length;
    document.getElementById("qtdListaAtrasadas").textContent = atrasadas.length;
    document.getElementById("qtdConcluidas").textContent = concluidas.length;

}


// MONTAR CADA TABELA
function montarTabela(
    idTabela,
    lista,
    protocoloSelecionado = null,
    idSelecionado = null
) {

    const tabela = document.getElementById(idTabela);

    tabela.innerHTML = "";

    if (lista.length === 0) {

        tabela.innerHTML = `
            <tr>
                <td colspan="5">Nenhuma ocorrência encontrada.</td>
            </tr>
        `;

        return;
    }

    lista.forEach(function (ocorrencia) {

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
                    ${String(ocorrencia.id) === String(idSelecionado) ||
                      (!idSelecionado && protocolo === protocoloSelecionado)
                        ? "checked"
                        : ""}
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
