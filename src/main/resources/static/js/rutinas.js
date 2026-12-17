// Rutinas generales de Evora (se cargan en todas las paginas desde el fragmento head)

// Cambia el idioma conservando la pagina actual (?lang=es / ?lang=en)
function cambiarIdioma(idioma) {
    const url = new URL(window.location.href);
    url.searchParams.set('lang', idioma);
    window.location.href = url.toString();
}

// Inserta la informacion del registro en el modal de confirmar eliminacion
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (!confirmModal) {
        return;
    }
    confirmModal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        document.getElementById('modalId').value = button.getAttribute('data-bs-id');
        document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
    });
});

// Quita los mensajes tipo toast despues de unos segundos
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(() => {
        document.querySelectorAll('.toast').forEach(toast => toast.classList.remove('show'));
    }, 5000);
});

/*
 * Configura un modal de "Agregar / Editar" (patron usado en clases con data-* en el boton).
 * cfg = { modal: 'idDelModal', form: 'idDelForm', campos: [ {id, attr, tipo, defecto} ] }
 *   tipo: 'checkbox' (data-... = "true"/"false"), 'multi' (ids separados por coma en un <select multiple>
 *         o grupo de checkboxes con name), o texto por defecto.
 */
function iniciarModalCrud(cfg) {
    const modal = document.getElementById(cfg.modal);
    if (!modal) {
        return;
    }
    const form = document.getElementById(cfg.form);
    const header = modal.querySelector('.modal-header');
    const titulo = modal.querySelector('.modal-title');
    modal.addEventListener('show.bs.modal', function (event) {
        const boton = event.relatedTarget;
        if (!boton) {
            return;
        }
        const editar = boton.getAttribute('data-modo') === 'editar';
        form.reset();
        titulo.textContent = boton.getAttribute('data-titulo') || '';
        header.classList.remove('bg-info', 'bg-warning', 'text-white');
        if (editar) {
            header.classList.add('bg-warning');
        } else {
            header.classList.add('bg-info', 'text-white');
        }
        cfg.campos.forEach(function (c) {
            const el = document.getElementById(c.id);
            if (!el) {
                return;
            }
            const valor = editar ? (boton.getAttribute(c.attr) || '') : (c.defecto !== undefined ? c.defecto : '');
            if (c.tipo === 'checkbox') {
                el.checked = editar ? valor === 'true' : c.defecto === true;
            } else if (c.tipo === 'multi') {
                const ids = String(valor).split(',').filter(x => x !== '');
                el.querySelectorAll('input[type=checkbox]').forEach(function (chk) {
                    chk.checked = ids.includes(chk.value);
                });
            } else {
                el.value = valor;
            }
        });
    });
}

// Formularios con data-confirm: piden confirmacion antes de enviarse (ej. cancelar una reservacion)
document.addEventListener('submit', function (event) {
    const mensaje = event.target.getAttribute && event.target.getAttribute('data-confirm');
    if (mensaje && !window.confirm(mensaje)) {
        event.preventDefault();
    }
});
