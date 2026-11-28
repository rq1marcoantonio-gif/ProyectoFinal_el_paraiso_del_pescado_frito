// Formulario "Registrar nuevo detalle": permite elegir VARIOS platos (cada uno con su cantidad)
// y muestra el subtotal de cada fila y el total del pedido antes de guardar.
(function () {
    var contenedor = document.getElementById('filas');
    if (!contenedor) { return; }
    var form = document.getElementById('formDetalle');
    var aviso = document.getElementById('avisoFormulario');

    function dinero(n) { return Number(n).toFixed(2); }

    function precioDe(fila) {
        var sel = fila.querySelector('select[name=idplato]');
        var op = sel.options[sel.selectedIndex];
        return op && op.getAttribute('data-precio') ? parseFloat(op.getAttribute('data-precio')) : 0;
    }

    function recalcular() {
        var total = 0;
        contenedor.querySelectorAll('.fila-plato').forEach(function (fila) {
            var cant = parseInt(fila.querySelector('input[name=cantidad]').value, 10);
            var precio = precioDe(fila);
            var sub = (cant > 0 ? cant : 0) * precio;
            fila.querySelector('[data-precio-txt]').textContent = 'S/ ' + dinero(precio);
            fila.querySelector('[data-subtotal-txt]').textContent = 'S/ ' + dinero(sub);
            total += sub;
        });
        document.getElementById('totalGeneral').textContent = 'S/ ' + dinero(total);
        var quitar = contenedor.querySelectorAll('.fila-plato');
        quitar.forEach(function (f) { f.querySelector('.fila-plato__quitar').disabled = quitar.length === 1; });
    }

    document.getElementById('agregarFila').addEventListener('click', function () {
        var primera = contenedor.querySelector('.fila-plato');
        var nueva = primera.cloneNode(true);
        nueva.querySelector('select[name=idplato]').selectedIndex = 0;
        nueva.querySelector('input[name=cantidad]').value = 1;
        contenedor.appendChild(nueva);
        recalcular();
        nueva.querySelector('select').focus();
    });

    contenedor.addEventListener('click', function (e) {
        var q = e.target.closest('.fila-plato__quitar');
        if (!q) { return; }
        var filas = contenedor.querySelectorAll('.fila-plato');
        if (filas.length > 1) { q.closest('.fila-plato').remove(); recalcular(); }
    });
    contenedor.addEventListener('input', recalcular);
    contenedor.addEventListener('change', recalcular);

    form.addEventListener('submit', function (e) {
        // se descartan las filas sin plato (si quedo alguna de mas) y se exige al menos un plato
        var llenas = 0;
        contenedor.querySelectorAll('.fila-plato').forEach(function (fila) {
            if (fila.querySelector('select[name=idplato]').value) { llenas++; }
        });
        if (llenas === 0) {
            e.preventDefault();
            aviso.textContent = 'Agrega al menos un plato al pedido.';
            aviso.hidden = false;
            return;
        }
        var filas = contenedor.querySelectorAll('.fila-plato');
        filas.forEach(function (fila) {
            if (!fila.querySelector('select[name=idplato]').value && contenedor.querySelectorAll('.fila-plato').length > 1) { fila.remove(); }
        });
    });
    recalcular();
})();
