// Modal para que el personal responda una cotizacion
document.addEventListener('DOMContentLoaded', function () {
    iniciarModalCrud({
        modal: 'responderModal', form: 'responderForm',
        campos: [
            {id: 'responderId', attr: 'data-id'},
            {id: 'responderPrecio', attr: 'data-precio'},
            {id: 'responderTexto', attr: 'data-respuesta'}
        ]
    });
});
