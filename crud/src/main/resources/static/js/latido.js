// "Latido": avisa al sistema cada 40 segundos que el cliente sigue conectado.
// Si el cliente no ha iniciado sesion, la consulta simplemente no hace nada.
(function () {
    function latir() {
        fetch('/cliente/ping', { credentials: 'same-origin', redirect: 'manual' }).catch(function () {});
    }
    latir();
    setInterval(latir, 40000);
})();
