
const formulario = document.getElementById("ocorrenciaForm");

const API_URL = "https://resolve-aqui-api.onrender.com";

// Verifica se o cidadão está autenticado
const token = localStorage.getItem("token");

if (!token) {
    alert("Você precisa entrar na sua conta para registrar uma ocorrência.");
    window.location.href = "login.html";
}

// Envio do formulário
formulario.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    // Recupera os valores dos campos
    const titulo = document.getElementById("titulo").value.trim();
    const prioridade = document.getElementById("prioridade").value;
    const categoria = document.getElementById("categoria").value.trim();
    const descricao = document.getElementById("descricao").value.trim();
    const endereco = document.getElementById("endereco").value.trim();
    const anexos = document.getElementById("anexos").files;

    // Validação do título
    if (titulo === "") {
        alert("Informe o título da ocorrência.");
        document.getElementById("titulo").focus();
        return;
    }

    // Validação da prioridade
    if (prioridade === "") {
        alert("Selecione a prioridade da ocorrência.");
        document.getElementById("prioridade").focus();
        return;
    }

    // Validação da categoria
    if (categoria === "") {
        alert("Selecione a categoria da ocorrência.");
        document.getElementById("categoria").focus();
        return;
    }

    // Validação da descrição
    if (descricao.length < 20) {
        alert("A descrição deve conter pelo menos 20 caracteres.");
        document.getElementById("descricao").focus();
        return;
    }

    // Validação do endereço
    if (endereco === "") {
        alert("Informe o endereço da ocorrência.");
        document.getElementById("endereco").focus();
        return;
    }

    // Limite de arquivos
    if (anexos.length > 5) {
        alert("É permitido selecionar no máximo 5 arquivos.");
        return;
    }

    // Limite de tamanho dos arquivos
    for (let arquivo of anexos) {
        if (arquivo.size > 10 * 1024 * 1024) {
            alert(`O arquivo "${arquivo.name}" ultrapassa o limite de 10 MB.`);
            return;
        }
    }

    // Upload de arquivos ainda não implementado no backend
    if (anexos.length > 0) {
        alert(
            "O envio de anexos ainda não está disponível. " +
            "Retire os arquivos selecionados para continuar."
        );
        return;
    }

    // Monta os dados para a API
    const ocorrencia = {
        titulo: titulo,
        descricao: descricao,
        categoria: categoria,
        localizacao: endereco,
        fotoVideo: null,
        prioridade: prioridade,
        orgaoId: null
    };

    // Evita envios duplicados
    const botaoEnviar = formulario.querySelector('button[type="submit"]');

    botaoEnviar.disabled = true;
    botaoEnviar.textContent = "Enviando ocorrência...";

    try {

        // Envia os dados para a API
        const resposta = await fetch(`${API_URL}/api/ocorrencias`, {

            method: "POST",

            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },

            body: JSON.stringify(ocorrencia)

        });

        // Lê a resposta do backend
        const dados = await resposta.json();

        // Trata erros da API
        if (!resposta.ok) {

            if (resposta.status === 401) {
                alert("Sua sessão expirou. Entre novamente.");

                localStorage.removeItem("token");
                localStorage.removeItem("usuarioLogado");

                window.location.href = "login.html";
                return;
            }

            if (resposta.status === 403) {
                alert("Você não tem permissão para registrar ocorrências.");
                return;
            }

            throw new Error(
                dados.mensagem ||
                dados.message ||
                dados.erro ||
                "Não foi possível registrar a ocorrência."
            );
        }

        // Recupera a data enviada pelo backend
        let dataRegistro;

        if (Array.isArray(dados.dataRegistro)) {
            const [ano, mes, dia] = dados.dataRegistro;
            dataRegistro = new Date(ano, mes - 1, dia);

        } else if (dados.dataRegistro) {
            dataRegistro = new Date(dados.dataRegistro);

        } else {
            dataRegistro = new Date();
        }

        // Formata a data para o padrão brasileiro
        const dataFormatada = dataRegistro.toLocaleDateString("pt-BR");

        // Converte o status da API para o texto da tela
        const statusMapeado = {
            REGISTRADA: "Recebida",
            EM_ANALISE: "Em análise",
            ENCAMINHADA: "Encaminhada",
            EM_ATENDIMENTO: "Em atendimento",
            CONCLUIDA: "Concluída"
        };

        const statusExibido =
            statusMapeado[dados.status] || "Recebida";

        // Salva os dados para a página de devolutiva
        localStorage.setItem("protocoloGerado", dados.protocolo);
        localStorage.setItem("dataEnvio", dataFormatada);
        localStorage.setItem("statusOcorrencia", statusExibido);

        // Limpa o formulário
        formulario.reset();

        // Abre a página de confirmação
        window.location.href = "devolutiva-ocorrencia.html";

    } catch (erro) {

        console.error("Erro ao registrar ocorrência:", erro);

        alert(
            "Não foi possível enviar sua ocorrência.\n\n" +
            erro.message
        );

    } finally {

        // Reativa o botão
        botaoEnviar.disabled = false;

        botaoEnviar.innerHTML =
            '<i class="fa-solid fa-paper-plane"></i> Enviar Ocorrência';

    }

});
