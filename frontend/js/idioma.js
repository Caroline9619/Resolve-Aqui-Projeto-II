document.addEventListener("DOMContentLoaded", function () {

    const opcoesIdioma = document.querySelectorAll(
        'input[name="idioma"]'
    );

    const botaoSalvar = document.getElementById("btnSalvarIdioma");

    // CARREGAR IDIOMA SALVO
    const idiomaSalvo = localStorage.getItem("idiomaPreferido") || "pt-BR";

    opcoesIdioma.forEach(function (opcao) {

        opcao.checked = opcao.value === idiomaSalvo;

        atualizarSelecao(opcao);

        opcao.addEventListener("change", function () {
            atualizarTodasSelecoes();
        });

    });

    // ATUALIZAR DESTAQUE VISUAL
    function atualizarSelecao(opcao) {

        const item = opcao.closest(".idioma-item");

        if (item) {
            item.classList.toggle("selecionado", opcao.checked);
        }
    }

    function atualizarTodasSelecoes() {

        opcoesIdioma.forEach(function (opcao) {
            atualizarSelecao(opcao);
        });

    }

    // SALVAR PREFERÊNCIA
    botaoSalvar.addEventListener("click", function () {

        const selecionado = document.querySelector(
            'input[name="idioma"]:checked'
        );

        if (!selecionado) {
            alert("Selecione um idioma.");
            return;
        }

        localStorage.setItem(
            "idiomaPreferido",
            selecionado.value
        );

        alert(
            "Preferência de idioma salva com sucesso!\n" +
            "A tradução completa será disponibilizada posteriormente."
        );

    });

});