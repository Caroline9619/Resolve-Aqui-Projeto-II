
const API_URL = "https://resolve-aqui-api.onrender.com";

// Guarda as movimentações recebidas do backend
let historicosCarregados = [];
// Guarda os dados completos da ocorrência
let ocorrenciaCarregada = null;

// Aguarda o carregamento da página
document.addEventListener("DOMContentLoaded", async function () {

    const protocolo = localStorage.getItem("protocoloGerado");

    const elementoProtocolo = document.getElementById("protocolo");
    const botaoRelatorio = document.getElementById("btnRelatorio");

    if (protocolo && elementoProtocolo) {
        elementoProtocolo.textContent = protocolo;
    }

    // Consulta o histórico
  await Promise.all([
    carregarHistorico(),
    carregarDadosOcorrencia()
]);

    // Gera o relatório PDF
    if (botaoRelatorio) {
        botaoRelatorio.addEventListener("click", gerarPDF);
    }

});

// Formata a data recebida pelo backend
function formatarData(data) {

    let dataObjeto;

    if (Array.isArray(data)) {

        dataObjeto = new Date(
            data[0],
            data[1] - 1,
            data[2],
            data[3] || 0,
            data[4] || 0,
            data[5] || 0
        );

    } else {

        dataObjeto = new Date(data);

    }

    if (isNaN(dataObjeto.getTime())) {
        return "Data não disponível";
    }

    return dataObjeto.toLocaleString("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });

}
// Busca os dados completos da ocorrência
async function carregarDadosOcorrencia() {

    const protocolo = localStorage.getItem("protocoloGerado");
    const token = localStorage.getItem("token");

    if (!protocolo || !token) {
        console.error("Protocolo ou token não encontrado.");
        return;
    }

    try {

        const resposta = await fetch(
            `${API_URL}/api/ocorrencias/minhas`,
            {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        if (!resposta.ok) {
            throw new Error(`Erro HTTP: ${resposta.status}`);
        }

        const ocorrencias = await resposta.json();

        ocorrenciaCarregada = ocorrencias.find(
            ocorrencia => ocorrencia.protocolo === protocolo
        );

        if (!ocorrenciaCarregada) {
            console.error("Ocorrência não encontrada.");
        }

    } catch (erro) {

        console.error("Erro ao carregar dados da ocorrência:", erro);

    }
}

// Busca o histórico no backend
async function carregarHistorico() {

    const protocolo = localStorage.getItem("protocoloGerado");
    const token = localStorage.getItem("token");

    const tabela = document.querySelector("#tabelaHistorico tbody");

    if (!tabela) {
        console.error("Tabela de histórico não encontrada.");
        return;
    }

    tabela.innerHTML = "";

    if (!protocolo) {

        tabela.innerHTML = `
            <tr>
                <td colspan="4">
                    Nenhum protocolo encontrado.
                </td>
            </tr>
        `;

        return;
    }

    if (!token) {

        alert("Sua sessão expirou. Faça login novamente.");

        window.location.href = "login.html";

        return;
    }

    tabela.innerHTML = `
        <tr>
            <td colspan="4">Carregando histórico...</td>
        </tr>
    `;

    try {

        const resposta = await fetch(
            `${API_URL}/api/historico/${encodeURIComponent(protocolo)}`,
            {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        if (resposta.status === 401) {

            localStorage.removeItem("token");
            localStorage.removeItem("usuarioLogado");

            alert("Sua sessão expirou. Faça login novamente.");

            window.location.href = "login.html";

            return;
        }

        if (!resposta.ok) {
            throw new Error(`Erro HTTP: ${resposta.status}`);
        }

        historicosCarregados = await resposta.json();

        tabela.innerHTML = "";

        if (!historicosCarregados.length) {

            tabela.innerHTML = `
                <tr>
                    <td colspan="4">
                        Nenhuma movimentação registrada até o momento.
                    </td>
                </tr>
            `;

            return;
        }

        historicosCarregados.forEach(function (historico) {

            const linha = document.createElement("tr");

            const colunaData = document.createElement("td");
            const colunaPerfil = document.createElement("td");
            const colunaAcao = document.createElement("td");
            const colunaStatus = document.createElement("td");

            colunaData.textContent =
                formatarData(historico.dataMovimentacao);

            colunaPerfil.textContent =
                historico.perfil || "Não informado";

            colunaAcao.textContent =
                historico.acaoRealizada || "Sem descrição";

            colunaStatus.textContent =
                historico.statusFinal || "Não informado";

            linha.appendChild(colunaData);
            linha.appendChild(colunaPerfil);
            linha.appendChild(colunaAcao);
            linha.appendChild(colunaStatus);

            tabela.appendChild(linha);

        });

    } catch (erro) {

        console.error("Erro ao carregar histórico:", erro);

        tabela.innerHTML = `
            <tr>
                <td colspan="4">
                    Não foi possível carregar o histórico.
                    Verifique sua conexão com o servidor.
                </td>
            </tr>
        `;

    }

}

// Gera o relatório PDF
function gerarPDF() {

    if (!historicosCarregados.length) {

        alert("Não existem movimentações para gerar o relatório.");

        return;
    }

    if (!window.jspdf) {

        alert("A biblioteca de PDF não foi carregada.");

        return;
    }

    const { jsPDF } = window.jspdf;

    const doc = new jsPDF();

    const protocolo =
        document.getElementById("protocolo").textContent;

    const larguraPagina = doc.internal.pageSize.getWidth();

    const margem = 14;

    const larguraUtil = larguraPagina - margem * 2;

    // Cabeçalho
    doc.setFillColor(18, 53, 91);

    doc.rect(0, 0, larguraPagina, 42, "F");

    doc.setTextColor(255, 255, 255);

    doc.setFont("helvetica", "bold");
    doc.setFontSize(20);

    doc.text("RESOLVE AQUI", margem, 17);

    doc.setFont("helvetica", "normal");
    doc.setFontSize(11);

    doc.text(
        "Gestão de Demandas Municipais",
        margem,
        25
    );

    doc.setFont("helvetica", "bold");
    doc.setFontSize(14);

    doc.text(
        "RELATÓRIO DO HISTÓRICO DA OCORRÊNCIA",
        margem,
        35
    );

    
    // Identificação da ocorrência
    doc.setTextColor(18, 53, 91);

    doc.setFont("helvetica", "bold");
    doc.setFontSize(12);

    doc.text("Dados da ocorrência", margem, 55);

    doc.setDrawColor(18, 53, 91);
    doc.line(margem, 59, larguraPagina - margem, 59);

    const dados = ocorrenciaCarregada || {};

    let yDados = 68;

    doc.setFontSize(9);
    doc.setTextColor(50, 50, 50);

    function adicionarInformacao(rotulo, valor) {

        doc.setFont("helvetica", "bold");
        doc.text(rotulo, margem, yDados);

        doc.setFont("helvetica", "normal");

        const texto = doc.splitTextToSize(
            String(valor || "Não informado"),
            larguraUtil - 38
        );

        doc.text(texto, margem + 38, yDados);

        yDados += Math.max(6, texto.length * 5) + 2;
    }

    adicionarInformacao("Protocolo:", protocolo);

    adicionarInformacao(
        "Emissão:",
        new Date().toLocaleString("pt-BR")
    );

    adicionarInformacao(
        "Movimentações:",
        historicosCarregados.length
    );

    adicionarInformacao("Título:", dados.titulo);

    adicionarInformacao("Categoria:", dados.categoria);

    adicionarInformacao("Prioridade:", dados.prioridade);

    adicionarInformacao("Status atual:", dados.status);

    adicionarInformacao("Localização:", dados.localizacao);

    
adicionarInformacao("Descrição:", dados.descricao);

// Quadros de destaque: prioridade e status
yDados += 5;

const larguraQuadro = (larguraUtil - 8) / 2;
const alturaQuadro = 17;

// Quadro da prioridade
const prioridade = String(dados.prioridade || "Não informada");

doc.setFillColor(255, 243, 224);
doc.roundedRect(
    margem,
    yDados,
    larguraQuadro,
    alturaQuadro,
    2,
    2,
    "F"
);

doc.setFont("helvetica", "bold");
doc.setFontSize(8);
doc.setTextColor(130, 75, 0);
doc.text("PRIORIDADE", margem + 4, yDados + 6);

doc.setFontSize(10);
doc.text(prioridade, margem + 4, yDados + 12);

// Quadro do status
const status = String(dados.status || "Não informado");

doc.setFillColor(230, 239, 248);
doc.roundedRect(
    margem + larguraQuadro + 8,
    yDados,
    larguraQuadro,
    alturaQuadro,
    2,
    2,
    "F"
);

doc.setTextColor(18, 53, 91);
doc.setFontSize(8);
doc.text(
    "STATUS ATUAL",
    margem + larguraQuadro + 12,
    yDados + 6
);

doc.setFontSize(10);
doc.text(
    status,
    margem + larguraQuadro + 12,
    yDados + 12
);

yDados += alturaQuadro + 8;

// Título da seção de movimentações


    doc.setTextColor(18, 53, 91);
    doc.setFont("helvetica", "bold");
    doc.setFontSize(12);

    doc.text("Histórico de movimentações", margem, yDados);

    doc.setDrawColor(18, 53, 91);
    doc.line(
        margem,
        yDados + 4,
        larguraPagina - margem,
        yDados + 4
    );

    // Posição inicial da tabela
    let y = yDados + 12;

    const larguras = [35, 30, 85, 32];

    const titulos = ["Data", "Perfil", "Ação realizada", "Status"];

    function desenharCabecalhoTabela() {

        doc.setFillColor(18, 53, 91);

        doc.rect(margem, y - 6, larguraUtil, 11, "F");

        doc.setTextColor(255, 255, 255);

        doc.setFont("helvetica", "bold");
        doc.setFontSize(9);

        let x = margem;

        titulos.forEach(function (titulo, indice) {

            doc.text(titulo, x + 2, y + 1);

            x += larguras[indice];

        });

        y += 12;

    }

   
    // Linha do tempo visual
    let yLinhaTempo = y + 5;

    doc.setFont("helvetica", "bold");
    doc.setFontSize(10);
    doc.setTextColor(18, 53, 91);

    doc.text("Linha do tempo", margem, yLinhaTempo);

    yLinhaTempo += 9;

    historicosCarregados.forEach(function (historico, indice) {

        // Linha vertical de conexão
        if (indice < historicosCarregados.length - 1) {
            doc.setDrawColor(160, 180, 200);
            doc.setLineWidth(0.5);

            doc.line(
                margem + 3,
                yLinhaTempo + 2,
                margem + 3,
                yLinhaTempo + 18
            );
        }

        // Marcador da movimentação
        doc.setFillColor(18, 53, 91);
        doc.circle(margem + 3, yLinhaTempo + 2, 2, "F");

        doc.setFont("helvetica", "bold");
        doc.setFontSize(8);
        doc.setTextColor(18, 53, 91);

        doc.text(
            historico.perfil || "Responsável não informado",
            margem + 9,
            yLinhaTempo + 3
        );

        doc.setFont("helvetica", "normal");
        doc.setTextColor(60, 60, 60);

        doc.text(
            formatarData(historico.dataMovimentacao),
            margem + 9,
            yLinhaTempo + 8
        );

        const acao = doc.splitTextToSize(
            historico.acaoRealizada || "Sem descrição",
            larguraUtil - 15
        );

        doc.text(
            acao,
            margem + 9,
            yLinhaTempo + 13
        );

        yLinhaTempo += Math.max(22, acao.length * 5 + 15);
    });

    // Posiciona a tabela depois da linha do tempo
    y = yLinhaTempo + 3;

    // Desenha o cabeçalho da tabela após a linha do tempo
desenharCabecalhoTabela();

    // Linhas da tabela
    
historicosCarregados.forEach(function (historico, indice) {

    const acao = doc.splitTextToSize(
        historico.acaoRealizada || "Sem descrição",
        larguraUtil - 15
    );

    const alturaBloco = Math.max(22, acao.length * 5 + 15);

    // Verifica se precisa iniciar uma nova página
    if (yLinhaTempo + alturaBloco > 265) {

        doc.addPage();

        yLinhaTempo = 20;

        doc.setFont("helvetica", "bold");
        doc.setFontSize(10);
        doc.setTextColor(18, 53, 91);

        doc.text("Linha do tempo (continuação)", margem, yLinhaTempo);

        yLinhaTempo += 10;
    }

    // Marcador da movimentação
    doc.setFillColor(18, 53, 91);
    doc.circle(margem + 3, yLinhaTempo + 2, 2, "F");

    // Perfil responsável
    doc.setFont("helvetica", "bold");
    doc.setFontSize(8);
    doc.setTextColor(18, 53, 91);

    doc.text(
        historico.perfil || "Responsável não informado",
        margem + 9,
        yLinhaTempo + 3
    );

    // Data da movimentação
    doc.setFont("helvetica", "normal");
    doc.setTextColor(60, 60, 60);

    doc.text(
        formatarData(historico.dataMovimentacao),
        margem + 9,
        yLinhaTempo + 8
    );

    // Descrição da ação
    doc.text(
        acao,
        margem + 9,
        yLinhaTempo + 13
    );

    yLinhaTempo += alturaBloco + 5;

});

    // Rodapé
    const totalPaginas = doc.internal.getNumberOfPages();

    for (let pagina = 1; pagina <= totalPaginas; pagina++) {

        doc.setPage(pagina);

        const alturaPagina = doc.internal.pageSize.getHeight();

        doc.setDrawColor(200, 210, 220);

        doc.line(
            margem,
            alturaPagina - 15,
            larguraPagina - margem,
            alturaPagina - 15
        );

        doc.setFontSize(8);
        doc.setTextColor(100, 100, 100);

        doc.text(
            "Resolve Aqui - Relatório de acompanhamento",
            margem,
            alturaPagina - 9
        );

        doc.text(
            `Página ${pagina} de ${totalPaginas}`,
            larguraPagina - margem,
            alturaPagina - 9,
            { align: "right" }
        );

    }

    doc.save("Historico_Ocorrencia_" + protocolo + ".pdf");

}
