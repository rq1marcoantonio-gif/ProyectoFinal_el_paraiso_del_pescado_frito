// Selector de ubicacion: mapa (Leaflet + OpenStreetMap) donde el cliente toca o arrastra el pin,
// o usa su ubicacion actual. El punto queda como "latitud,longitud" en un campo oculto y se guarda en MySQL.
(function () {
  'use strict';
  var CENTRO = [-11.9915, -77.0540]; // Independencia, Lima

  function iniciar(caja) {
    var campo = document.getElementById(caja.getAttribute('data-campo'));
    var estado = caja.querySelector('[data-estado]');
    var boton = caja.querySelector('[data-gps]');
    var quitar = caja.querySelector('[data-quitar]');
    var lienzo = caja.querySelector('[data-mapa]');
    if (!campo) { return; }
    var mapa = null, pin = null;

    function mensaje(t) { if (estado) { estado.textContent = t; } }

    function poner(lat, lng, mover) {
      campo.value = lat.toFixed(6) + ',' + lng.toFixed(6);
      mensaje('Punto marcado en el mapa. Se guardará con tu pedido.');
      if (quitar) { quitar.hidden = false; }
      if (mapa && window.L) {
        if (!pin) {
          pin = L.marker([lat, lng], { draggable: true }).addTo(mapa);
          pin.on('dragend', function () { var p = pin.getLatLng(); poner(p.lat, p.lng, false); });
        } else { pin.setLatLng([lat, lng]); }
        if (mover) { mapa.setView([lat, lng], 17); }
      }
    }

    if (lienzo && window.L) {
      var previo = (campo.value || '').split(',');
      var tiene = previo.length === 2 && !isNaN(parseFloat(previo[0])) && !isNaN(parseFloat(previo[1]));
      mapa = L.map(lienzo).setView(tiene ? [parseFloat(previo[0]), parseFloat(previo[1])] : CENTRO, tiene ? 17 : 14);
      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19, attribution: '&copy; OpenStreetMap'
      }).addTo(mapa);
      mapa.on('click', function (e) { poner(e.latlng.lat, e.latlng.lng, false); });
      if (tiene) { poner(parseFloat(previo[0]), parseFloat(previo[1]), false); }
      setTimeout(function () { mapa.invalidateSize(); }, 200);
    } else if (lienzo) {
      lienzo.innerHTML = '<p class="ayuda" style="padding:1rem">No se pudo cargar el mapa (revisa tu conexión). Igual puedes escribir tu dirección o usar "Usar mi ubicación actual".</p>';
    }

    if (boton) {
      boton.addEventListener('click', function () {
        if (!navigator.geolocation) { mensaje('Tu navegador no permite obtener la ubicación. Márcala en el mapa o escribe la dirección.'); return; }
        mensaje('Buscando tu ubicación…');
        navigator.geolocation.getCurrentPosition(function (pos) {
          poner(pos.coords.latitude, pos.coords.longitude, true);
        }, function () {
          mensaje('No pudimos obtener tu ubicación (¿diste el permiso?). Márcala en el mapa o escribe la dirección.');
        }, { enableHighAccuracy: true, timeout: 10000 });
      });
    }
    if (quitar) {
      quitar.addEventListener('click', function () {
        campo.value = '';
        if (pin && mapa) { mapa.removeLayer(pin); pin = null; }
        quitar.hidden = true;
        mensaje('Quitaste el punto. Se usará solo la dirección escrita.');
      });
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    var cajas = document.querySelectorAll('[data-selector-ubicacion]');
    for (var i = 0; i < cajas.length; i++) { iniciar(cajas[i]); }
  });
})();
