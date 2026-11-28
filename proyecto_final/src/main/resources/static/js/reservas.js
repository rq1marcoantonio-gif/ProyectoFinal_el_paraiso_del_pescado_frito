// Reservas: al cambiar fecha, hora o comensales se consulta la disponibilidad de las mesas (sin recargar)
(function () {
    var fecha = document.getElementById('fecha');
    var hora = document.getElementById('hora');
    var comensales = document.getElementById('comensales');
    var lista = document.getElementById('listaMesas');
    var titulo = document.getElementById('tituloDisponibilidad');
    if (!fecha || !lista || !window.fetch) { return; }

    var espera = null;

    function pintar(mesas) {
        lista.innerHTML = '';
        mesas.forEach(function (m) {
            var li = document.createElement('li');
            var a = document.createElement('span');
            a.textContent = 'Mesa ' + m.numero;
            var b = document.createElement('em');
            b.textContent = m.capacidad + ' personas';
            var c = document.createElement('b');
            c.className = m.libre ? 'libre' : 'ocupada';
            c.textContent = m.libre ? 'Libre' : m.detalle;
            li.appendChild(a);
            li.appendChild(b);
            li.appendChild(c);
            lista.appendChild(li);
        });
    }

    function consultar() {
        if (!fecha.value) { return; }
        var url = new URL(fecha.getAttribute('data-url'), location.origin);
        url.searchParams.set('fecha', fecha.value);
        if (hora.value) { url.searchParams.set('hora', hora.value); }
        var n = parseInt(comensales.value, 10);
        if (n > 0) { url.searchParams.set('comensales', n); }
        fetch(url, { credentials: 'same-origin', headers: { 'Accept': 'application/json' } })
            .then(function (r) { return r.ok ? r.json() : []; })
            .then(function (mesas) {
                pintar(mesas);
                var p = fecha.value.split('-');
                titulo.textContent = 'Disponibilidad para el ' + p[2] + '/' + p[1] + '/' + p[0] + (hora.value ? ' a las ' + hora.value : '');
            })
            .catch(function () { /* si falla, se deja la lista que ya estaba */ });
    }

    function pronto() { clearTimeout(espera); espera = setTimeout(consultar, 250); }
    [fecha, hora, comensales].forEach(function (c) { c.addEventListener('change', pronto); c.addEventListener('input', pronto); });
})();
