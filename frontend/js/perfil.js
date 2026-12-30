
const API_URL = "https://resolve-aqui-api.onrender.com";

document.addEventListener("DOMContentLoaded", function () {

    const nomeUsuario = document.getElementById("nomeUsuario");
    const listaOcorrencias = document.getElementById("listaOcorrencias");

    // Recupera os dados do usuário que fez login
    const token = localStorage.getItem("token");
    const usuarioSalvo = localStorage.getItem("usuarioLogado");

    if (!token || !usuarioSalvo) {
        alert("Sua sessão expirou. Faça login novamente.");
        window.location.href = "login.html";
        return;
    }

    const usuario = JSON.parse(usuarioSalvo);

    // Exibe o nome do cidadão
    nomeUsuario.textContent = usuario.nome || "Cidadão";

    // Formata a data para o padrão brasileiro
    function formatarData(data) {

        if (!data) {
            return "Não informada";
        }

        const dataParte = data.split("T")[0];
        const partes = dataParte.split("-");

        if (partes.length !== 3) {
            return data;
        }

        return `${partes[2]}/${partes[1]}/${partes[0]}`;
    }

    // Traduz os status do backend
    function formatarStatus(status) {

        const statusMapeados = {
            REGISTRADA: {
                texto: "Registrada",
                classe: "status-recebida"
            },
            EM_ANALISE: {
                texto: "Em análise",
                classe: "status-analise"
            },
            ENCAMINHADA: {
                texto: "Encaminhada",
                classe: "status-analise"
            },
            EM_ATENDIMENTO: {
                texto: "Em atendimento",
                classe: "status-analise"
            },
            CONCLUIDA: {
                texto: "Concluída",
                classe: "status-resolvida"
            }
        };

        return statusMapeados[status] || {
            texto: status || "Não informado",
            classe: "status-recebida"
        };
    }

    // Traduz os valores de prioridade
    function formatarPrioridade(prioridade) {

        const prioridades = {
            BAIXA: "Baixa",
            MEDIA: "Média",
            ALTA: "Alta",
            CRITICA: "Crítica"
        };

        return prioridades[prioridade] || prioridade || "Não informada";
    }

    // Cria uma linha de informação no cartão
    function criarInformacao(rotulo, valor) {

        const paragrafo = document.createElement("p");
        const label = document.createElement("strong");

        label.textContent = rotulo + ": ";

        paragrafo.appendChild(label);
        paragrafo.appendChild(
            document.createTextNode(valor || "Não informado")
        );

        return paragrafo;
    }

    // Cria os cartões das ocorrências
    function exibirOcorrencias(ocorrencias) {

        listaOcorrencias.innerHTML = "";

        if (!ocorrencias || ocorrencias.length === 0) {

            listaOcorrencias.textContent =
                "Você ainda não registrou nenhuma ocorrência.";

            return;
        }

        ocorrencias.forEach(function (ocorrencia) {

            const card = document.createElement("div");
            card.className = "ocorrencia-card";

            const conteudo = document.createElement("div");
            conteudo.className = "ocorrencia-conteudo";

            // Título
            const titulo = document.createElement("h3");
            titulo.textContent = ocorrencia.titulo || "Ocorrência";

            // Informações
            const informacoes = document.createElement("div");
            informacoes.className = "informacoes";

            informacoes.appendChild(
                criarInformacao(
                    "Número de Protocolo",
                    ocorrencia.protocolo
                )
            );

            informacoes.appendChild(
                criarInformacao(
                    "Data",
                    formatarData(ocorrencia.dataRegistro)
                )
            );

            informacoes.appendChild(
                criarInformacao(
                    "Categoria",
                    ocorrencia.categoria
                )
            );

            informacoes.appendChild(
                criarInformacao(
                    "Prioridade",
                    formatarPrioridade(ocorrencia.prioridade)
                )
            );

            informacoes.appendChild(
                criarInformacao(
                    "Endereço",
                    ocorrencia.localizacao
                )
            );

            informacoes.appendChild(
                criarInformacao(
                    "Descrição",
                    ocorrencia.descricao
                )
            );

            // Status
            const statusInfo = formatarStatus(ocorrencia.status);

            const status = document.createElement("div");
            status.className = `status ${statusInfo.classe}`;
            status.textContent = statusInfo.texto;

            // Monta o cartão
            
// Monta o cartão
conteudo.appendChild(titulo);
conteudo.appendChild(informacoes);

card.appendChild(conteudo);
card.appendChild(status);

// Botão para emitir o histórico
const btnHistorico = document.createElement("button");

btnHistorico.type = "button";
btnHistorico.className = "btn-historico";
btnHistorico.textContent = "Emitir Histórico";

btnHistorico.addEventListener("click", function () {

    localStorage.setItem(
        "protocoloGerado",
        ocorrencia.protocolo
    );

    window.location.href = "historico-ocorrencia.html";

});

card.appendChild(btnHistorico);

listaOcorrencias.appendChild(card);


        });
    }

    // Busca as ocorrências do cidadão na API
    async function carregarOcorrencias() {

        try {

            const resposta = await fetch(
                `${API_URL}/api/ocorrencias/minhas`,
                {
                    method: "GET",
                    headers: {
                        "Authorization": `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            if (!resposta.ok) {

                if (resposta.status === 401) {

                    localStorage.removeItem("token");
                    localStorage.removeItem("usuarioLogado");

                    alert("Sua sessão expirou. Faça login novamente.");
                    window.location.href = "login.html";

                    return;
                }

                throw new Error(
                    "Não foi possível carregar suas ocorrências."
                );
            }

            const ocorrencias = await resposta.json();

            exibirOcorrencias(ocorrencias);

            console.log("Ocorrências carregadas:", ocorrencias);

        } catch (erro) {

            console.error("Erro ao carregar ocorrências:", erro);

            listaOcorrencias.textContent =
                "Não foi possível carregar suas ocorrências. Tente novamente.";
        }
    }

       // Carrega as ocorrências ao abrir o perfil
    carregarOcorrencias();

    // Atualiza a lista automaticamente a cada 10 segundos
    setInterval(function () {

        if (!document.hidden) {
            carregarOcorrencias();
        }

    }, 10000);

});