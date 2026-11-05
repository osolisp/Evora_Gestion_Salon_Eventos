document.addEventListener('DOMContentLoaded', function () {
    iniciarModalCrud({
        modal: 'paqueteModal', form: 'paqueteForm',
        campos: [
            {id: 'paqueteId', attr: 'data-id'},
            {id: 'paqueteNombre', attr: 'data-nombre'},
            {id: 'paqueteDescripcion', attr: 'data-descripcion'},
            {id: 'paquetePrecio', attr: 'data-precio'},
            {id: 'paqueteRutaImagen', attr: 'data-imagen'},
            {id: 'paqueteServicios', attr: 'data-servicios', tipo: 'multi'},
            {id: 'paqueteActivo', attr: 'data-activo', tipo: 'checkbox', defecto: true}
        ]
    });
});
