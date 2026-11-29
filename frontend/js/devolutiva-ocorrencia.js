
document.addEventListener("DOMContentLoaded", function () {

    // Recupera os dados da ocorrência registrada
    const protocoloSalvo = localStorage.getItem("protocoloGerado");
    const dataSalva = localStorage.getItem("dataEnvio");
    const statusSalvo = localStorage.getItem("statusOcorrencia");

    // Exibe o protocolo
    const protocolo = document.getElementById("protocolo");

    if (protocolo && protocoloSalvo) {
        protocolo.textContent = protocoloSalvo;
    }

    // Exibe a data de envio
    const dataEnvio = document.getElementById("dataEnvio");

    if (dataEnvio && dataSalva) {
        dataEnvio.textContent = dataSalva;
    }

    // Exibe o status
    const status = document.getElementById("status");

    if (status && statusSalvo) {
        status.textContent = statusSalvo;
    }

});
