document.addEventListener('DOMContentLoaded', function () {
    iniciarModalCrud({
        modal: 'usuarioModal', form: 'usuarioForm',
        campos: [
            {id: 'usuarioId', attr: 'data-id'},
            {id: 'usuarioNombre', attr: 'data-nombre'},
            {id: 'usuarioApellidos', attr: 'data-apellidos'},
            {id: 'usuarioCorreo', attr: 'data-correo'},
            {id: 'usuarioTelefono', attr: 'data-telefono'},
            {id: 'usuarioRol', attr: 'data-rol', defecto: 'CLIENTE'},
            {id: 'usuarioActivo', attr: 'data-activo', tipo: 'checkbox', defecto: true}
        ]
    });
});
