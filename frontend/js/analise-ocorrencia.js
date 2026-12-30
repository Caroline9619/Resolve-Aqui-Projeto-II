
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    const protocoloSelecionado =
        localStorage.getItem("demandaSelecionada");

    const ocorrenciaId =
        localStorage.getItem("ocorrenciaIdSelecionada");

    const protocolo = document.getElementById("protocolo");
    const statusInicial = document.getElementById("statusInicial");
    const categoria = document.getElementById("categoria");
    const descricao = document.getElementById("descricao");

    const decisao = document.getElementById("decisao");
    const campoJustificativa =
        document.getElementById("campoJustificativa");

    const justificativa =
        document.getElementById("justificativa");

    const orientacao =
        document.getElementById("orientacaoDecisao");

    const btnSalvar = document.getElementById("btnSalvar");

    if (!token) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    if (!ocorrenciaId || !protocoloSelecionado) {
        alert("Não foi possível identificar a ocorrência selecionada.");
        window.location.href = "ocorrencias-servidor.html";
        return;
    }

    protocolo.textContent = protocoloSelecionado;

    // MOSTRAR OU ESCONDER A JUSTIFICATIVA

    decisao.addEventListener("change", function () {

        const encaminhar = decisao.value === "ENCAMINHAR";

        campoJustificativa.hidden = !encaminhar;

        orientacao.textContent = encaminhar
            ? "Explique por que a ocorrência precisa de uma decisão superior."
            : "O servidor assumirá a responsabilidade pela resolução.";

    });

    // CARREGAR DADOS DA OCORRÊNCIA

    async function carregarDadosOcorrencia() {

        try {

            const resposta = await fetch(
                `${API_URL}/api/ocorrencias`,
                {
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            if (!resposta.ok) {
                throw new Error("Não foi possível carregar os dados da ocorrência.");
            }

            const lista = await resposta.json();

            const ocorrencia = lista.find(
                item => String(item.id) === String(ocorrenciaId)
            );

            if (!ocorrencia) {
                throw new Error("Ocorrência não encontrada.");
            }

            protocolo.textContent = ocorrencia.protocolo || protocoloSelecionado;
            categoria.textContent = ocorrencia.categoria || "Não informada";
            descricao.textContent = ocorrencia.descricao || "Sem descrição.";

            const statusFormatado = {
                REGISTRADA: "Recebida",
                EM_ANALISE: "Em análise",
                ENCAMINHADA: "Encaminhada",
                EM_ATENDIMENTO: "Em atendimento",
                CONCLUIDA: "Concluída"
            };

            statusInicial.textContent =
                statusFormatado[ocorrencia.status] || ocorrencia.status;

        } catch (erro) {

            console.error(erro);
            alert(erro.message);

        }
    }

    carregarDadosOcorrencia();

    // SALVAR ANÁLISE

    btnSalvar.addEventListener("click", async function () {

        const solucaoServidor =
            document.getElementById("solucaoServidor").value.trim();

        const profissionalResponsavel =
            document.getElementById("profissionalResponsavel").value.trim();

        const prazoResolucao =
            document.getElementById("prazo").value;

        const decisaoSelecionada = decisao.value;

        const justificativaTexto = justificativa.value.trim();

        if (!solucaoServidor) {
            alert("Descreva a solução ou providência que será realizada.");
            return;
        }

        if (!profissionalResponsavel) {
            alert("Informe o profissional responsável.");
            return;
        }

        if (!prazoResolucao) {
            alert("Informe a data prevista para resolução.");
            return;
        }

        if (prazoResolucao < new Date().toLocaleDateString("en-CA")) {
            alert("O prazo de resolução não pode ser uma data passada.");
            return;
        }

        if (!decisaoSelecionada) {
            alert("Selecione como a ocorrência será tratada.");
            return;
        }

        if (
            decisaoSelecionada === "ENCAMINHAR" &&
            !justificativaTexto
        ) {
            alert("Informe a justificativa para a Gestão Municipal.");
            return;
        }

        const dados = {
            resultado: solucaoServidor,
            observacao: justificativaTexto,
            ocorrenciaId: Number(ocorrenciaId),
            solucaoServidor: solucaoServidor,
            profissionalResponsavel: profissionalResponsavel,
            prazoResolucao: prazoResolucao,
            decisao: decisaoSelecionada,
            justificativaEncaminhamento:
                decisaoSelecionada === "ENCAMINHAR"
                    ? justificativaTexto
                    : null
        };

        try {

            btnSalvar.disabled = true;
            btnSalvar.textContent = "Salvando...";

            const resposta = await fetch(
                `${API_URL}/api/analises`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify(dados)
                }
            );

            if (!resposta.ok) {

                const mensagem = await resposta.text();

                throw new Error(
                    mensagem || "Não foi possível salvar a análise."
                );
            }

            if (decisaoSelecionada === "RESOLVER") {

                alert(
                    "Análise registrada com sucesso!\n\n" +
                    "O servidor assumiu a resolução da ocorrência."
                );

            } else {

                alert(
                    "Solicitação enviada à Gestão Municipal!\n\n" +
                    "A justificativa foi registrada no histórico."
                );

            }

            window.location.href = "ocorrencias-servidor.html";

        } catch (erro) {

            console.error("Erro ao salvar análise:", erro);

            alert("Erro ao salvar: " + erro.message);

            btnSalvar.disabled = false;
            btnSalvar.innerHTML =
                '<i class="fa-solid fa-floppy-disk"></i> Salvar Análise';

        }

    });

});
