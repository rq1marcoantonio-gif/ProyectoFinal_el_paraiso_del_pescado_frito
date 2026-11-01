package com.avance_3_marco_refulio.crud.config;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

// Lleva la cuenta de quien esta conectado en este momento.
// Cada vez que un cliente con sesion abre una pantalla (o su pagina envia el "latido"),
// se anota la hora. Si pasan mas de 2 minutos sin senales, se considera fuera de linea.
// Vive en memoria: no necesita ninguna tabla nueva en MySQL.
@Component
public class SesionesActivas {

    private static final long SEGUNDOS_EN_LINEA = 120;

    private final Map<Integer, Long> ultimaSenal = new ConcurrentHashMap<>();

    public void marcar(Integer idcliente) {
        if (idcliente != null) {
            ultimaSenal.put(idcliente, System.currentTimeMillis());
        }
    }

    public void quitar(Integer idcliente) {
        if (idcliente != null) {
            ultimaSenal.remove(idcliente);
        }
    }

    public boolean estaEnLinea(Integer idcliente) {
        Long hora = ultimaSenal.get(idcliente);
        return hora != null && (System.currentTimeMillis() - hora) < SEGUNDOS_EN_LINEA * 1000;
    }

    public List<Integer> enLinea() {
        return ultimaSenal.keySet().stream().filter(this::estaEnLinea).collect(Collectors.toList());
    }
}
