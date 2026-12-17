document.addEventListener('DOMContentLoaded', function () {
    iniciarModalCrud({
        modal: 'servicioModal', form: 'servicioForm',
        campos: [
            {id: 'servicioId', attr: 'data-id'},
            {id: 'servicioNombre', attr: 'data-nombre'},
            {id: 'servicioDescripcion', attr: 'data-descripcion'},
            {id: 'servicioPrecio', attr: 'data-precio'},
            {id: 'servicioRutaImagen', attr: 'data-imagen'},
            {id: 'servicioActivo', attr: 'data-activo', tipo: 'checkbox', defecto: true}
        ]
    });
});
