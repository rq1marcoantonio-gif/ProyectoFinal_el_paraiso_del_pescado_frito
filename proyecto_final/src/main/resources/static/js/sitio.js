// Comportamiento comun de todas las paginas: menu del celular, boton "Volver", avisos y
// "Agregar al pedido" sin recargar la carta.
(function () {
    function ready(fn) {
        if (document.readyState !== 'loading') { fn(); } else { document.addEventListener('DOMContentLoaded', fn); }
    }

    function dinero(n) { return Number(n).toFixed(2); }

    function mostrarAviso(texto, tipo) {
        var t = document.createElement('div');
        t.className = 'toast toast--' + (tipo === 'error' ? 'error' : 'ok');
        t.setAttribute('role', 'status');
        var p = document.createElement('span');
        p.textContent = texto;
        var x = document.createElement('button');
        x.type = 'button';
        x.setAttribute('aria-label', 'Cerrar aviso');
        x.innerHTML = '&times;';
        x.addEventListener('click', function () { t.remove(); });
        t.appendChild(p);
        t.appendChild(x);
        document.body.appendChild(t);
        setTimeout(function () { if (t.parentNode) { t.remove(); } }, tipo === 'error' ? 9000 : 4500);
    }
    window.mostrarAviso = mostrarAviso;

    ready(function () {
        // ---- menu hamburguesa (celular)
        var boton = document.querySelector('[data-menu]');
        var menu = document.getElementById('menuPrincipal');
        if (boton && menu) {
            boton.addEventListener('click', function () {
                var abierto = menu.classList.toggle('abierto');
                boton.setAttribute('aria-expanded', abierto ? 'true' : 'false');
            });
        }

        // ---- navegacion con retorno: "Volver" regresa a la pagina anterior del mismo sitio;
        //      si se entro directo (sin pagina anterior) lleva a la pagina de respaldo
        var raices = ['/', '/cliente', '/cliente/'];
        document.querySelectorAll('.volverbar').forEach(function (barra) {
            if (raices.indexOf(location.pathname) >= 0) { barra.hidden = true; }
        });
        document.addEventListener('click', function (e) {
            var b = e.target.closest ? e.target.closest('[data-volver]') : null;
            if (!b) { return; }
            e.preventDefault();
            var respaldo = b.getAttribute('data-fallback') || '/';
            var mismoSitio = false;
            try { mismoSitio = !!document.referrer && new URL(document.referrer).origin === location.origin; } catch (err) { mismoSitio = false; }
            if (mismoSitio && history.length > 1) { history.back(); } else { location.href = respaldo; }
        });

        // ---- avisos que vienen del servidor: se cierran solos
        document.querySelectorAll('.toast').forEach(function (t) {
            var x = t.querySelector('button');
            if (x) { x.addEventListener('click', function () { t.remove(); }); }
            setTimeout(function () { if (t.parentNode) { t.remove(); } }, t.classList.contains('toast--error') ? 9000 : 4500);
        });

        // ---- carta: agregar un plato sin recargar la pagina (si algo falla, se envia el formulario normal)
        document.addEventListener('submit', function (e) {
            var f = e.target;
            if (!f.matches || !f.matches('form[data-ajax]') || !window.fetch) { return; }
            e.preventDefault();
            fetch(f.getAttribute('data-ajax'), {
                method: 'POST',
                body: new URLSearchParams(new FormData(f)),
                credentials: 'same-origin',
                headers: { 'X-Requested-With': 'fetch', 'Accept': 'application/json' }
            }).then(function (r) {
                if (!r.ok) { throw new Error('http'); }
                return r.json();
            }).then(function (d) {
                mostrarAviso(d.mensaje, d.ok ? 'ok' : 'error');
                if (!d.ok) { return; }
                var barra = document.getElementById('barraPedido');
                if (barra) {
                    barra.hidden = false;
                    barra.querySelector('[data-barra-cant]').textContent = d.platos + (d.platos === 1 ? ' plato' : ' platos');
                    barra.querySelector('[data-barra-total]').textContent = 'S/ ' + dinero(d.total);
                }
                var top = document.getElementById('topCarrito');
                if (top) {
                    top.hidden = false;
                    var c = top.querySelector('[data-cart-cant]');
                    if (c) { c.textContent = d.platos; }
                }
                var marca = f.closest('.plato') ? f.closest('.plato').querySelector('[data-en-carrito]') : null;
                if (marca) { marca.hidden = false; marca.textContent = d.enPlato + ' en tu pedido'; }
            }).catch(function () {
                f.submit();
            });
        });
    });
})();
