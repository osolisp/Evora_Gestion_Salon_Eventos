/*
 * Formularios de cotizacion y reservacion: calcula el total estimado en pantalla.
 * total = alquiler base + paquete + servicios adicionales (los que ya incluye el paquete no se cobran dos veces).
 * El servidor vuelve a calcular el total al guardar; esto es solo una ayuda visual.
 */
document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('solicitudForm');
    if (!form) {
        return;
    }
    const base = parseFloat(form.getAttribute('data-base')) || 0;
    const simbolo = form.getAttribute('data-simbolo') || '';
    const paquete = document.getElementById('idPaquete');
    const servicios = Array.from(document.querySelectorAll('input.chk-servicio'));
    const salida = document.getElementById('totalEstimado');

    function formatear(n) {
        return simbolo + n.toLocaleString('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
    }

    function recalcular() {
        let total = base;
        let incluidos = [];
        const opcion = paquete.options[paquete.selectedIndex];
        if (opcion && opcion.value !== '') {
            total += parseFloat(opcion.getAttribute('data-precio')) || 0;
            incluidos = (opcion.getAttribute('data-servicios') || '').split(',').filter(x => x !== '');
        }
        servicios.forEach(function (chk) {
            const incluido = incluidos.includes(chk.value);
            if (incluido) {
                chk.checked = true;
            }
            chk.disabled = incluido;           // lo incluye el paquete: no se envia ni se cobra aparte
            if (chk.checked && !incluido) {
                total += parseFloat(chk.getAttribute('data-precio')) || 0;
            }
        });
        salida.textContent = formatear(total);
    }

    paquete.addEventListener('change', function () {
        // al cambiar de paquete se liberan los servicios que ya no estan incluidos
        servicios.forEach(function (chk) {
            if (chk.disabled) {
                chk.checked = false;
            }
        });
        recalcular();
    });
    servicios.forEach(chk => chk.addEventListener('change', recalcular));
    recalcular();
});
