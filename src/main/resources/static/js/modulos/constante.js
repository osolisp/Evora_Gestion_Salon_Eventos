document.addEventListener('DOMContentLoaded', function () {
    iniciarModalCrud({
        modal: 'constanteModal', form: 'constanteForm',
        campos: [
            {id: 'constanteId', attr: 'data-id'},
            {id: 'constanteAtributo', attr: 'data-atributo'},
            {id: 'constanteValor', attr: 'data-valor'}
        ]
    });
});
