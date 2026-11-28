package com.marco.proyecto_final.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marco.proyecto_final.model.Mesa;
import com.marco.proyecto_final.model.Reserva;
import com.marco.proyecto_final.repository.MesaRepository;
import com.marco.proyecto_final.repository.ReservaRepository;

// Reglas de las reservas del cliente: horario de atencion, mesa libre y mesa con capacidad suficiente.
// El cliente NO escoge la mesa: el sistema le asigna la mas pequena que le alcance y este libre.
@Service
public class ReservaServicio {

    public static final String PENDIENTE = "Pendiente";
    public static final String CONFIRMADA = "Confirmada";
    public static final String CANCELADA = "Cancelada";

    public static final LocalTime APERTURA = LocalTime.of(18, 0);
    public static final LocalTime ULTIMA_RESERVA = LocalTime.of(22, 30);
    // una mesa reservada queda tomada 2 horas
    public static final long DURACION_MINUTOS = 120;

    private final ReservaRepository reservaRepository;
    private final MesaRepository mesaRepository;

    public ReservaServicio(ReservaRepository reservaRepository, MesaRepository mesaRepository) {
        this.reservaRepository = reservaRepository;
        this.mesaRepository = mesaRepository;
    }

    // ---- una fila de la lista "Disponibilidad": cada mesa, si esta libre y por
    // que no
    public static class MesaDisponible {
        private final Integer idmesa;
        private final Integer numero;
        private final Integer capacidad;
        private final boolean libre;
        private final String detalle;

        public MesaDisponible(Integer idmesa, Integer numero, Integer capacidad, boolean libre, String detalle) {
            this.idmesa = idmesa;
            this.numero = numero;
            this.capacidad = capacidad;
            this.libre = libre;
            this.detalle = detalle;
        }

        public Integer getIdmesa() {
            return idmesa;
        }

        public Integer getNumero() {
            return numero;
        }

        public Integer getCapacidad() {
            return capacidad;
        }

        public boolean isLibre() {
            return libre;
        }

        public String getDetalle() {
            return detalle;
        }
    }

    public static LocalDate hoy() {
        return LocalDate.now(PedidoServicio.LIMA);
    }

    private static boolean seCruzan(LocalTime a, LocalTime b) {
        return Math.abs(Duration.between(a, b).toMinutes()) < DURACION_MINUTOS;
    }

    // estado de cada mesa para una fecha/hora (y, si se indica, para esa cantidad
    // de comensales)
    public List<MesaDisponible> disponibilidad(LocalDate fecha, LocalTime hora, Integer comensales) {
        List<Reserva> delDia = reservaRepository.findByFechaAndEstadoNot(fecha, CANCELADA);
        List<Mesa> mesas = new ArrayList<>(mesaRepository.findAll());
        mesas.sort(Comparator.comparing(Mesa::getNumero));

        List<MesaDisponible> salida = new ArrayList<>();
        for (Mesa m : mesas) {
            boolean ocupada = false;
            for (Reserva r : delDia) {
                if (r.getIdmesa().equals(m.getIdmesa()) && (hora == null || seCruzan(r.getHora(), hora))) {
                    ocupada = true;
                }
            }
            if (ocupada) {
                salida.add(new MesaDisponible(m.getIdmesa(), m.getNumero(), m.getCapacidad(), false,
                        "Reservada a esa hora"));
            } else if (comensales != null && m.getCapacidad() < comensales) {
                salida.add(new MesaDisponible(m.getIdmesa(), m.getNumero(), m.getCapacidad(), false,
                        "Muy pequeña para el grupo"));
            } else {
                salida.add(new MesaDisponible(m.getIdmesa(), m.getNumero(), m.getCapacidad(), true, "Libre"));
            }
        }
        return salida;
    }

    public int capacidadMaxima() {
        int max = 0;
        for (Mesa m : mesaRepository.findAll()) {
            max = Math.max(max, m.getCapacidad());
        }
        return max;
    }

    // crea la reserva (estado Pendiente) y le asigna la mesa libre mas pequena que
    // alcance
    @Transactional
    public synchronized Reserva reservar(Integer idcliente, LocalDate fecha, LocalTime hora, Integer comensales,
            String motivo, String contacto) {
        if (fecha == null || hora == null) {
            throw new IllegalArgumentException("Elige la fecha y la hora de tu reserva.");
        }
        LocalDateTime ahora = LocalDateTime.now(PedidoServicio.LIMA);
        if (fecha.isBefore(ahora.toLocalDate()) || LocalDateTime.of(fecha, hora).isBefore(ahora)) {
            throw new IllegalArgumentException("Esa fecha y hora ya pasaron. Elige una fecha futura.");
        }
        if (hora.isBefore(APERTURA) || hora.isAfter(ULTIMA_RESERVA)) {
            throw new IllegalArgumentException(
                    "Atendemos desde las 6:00 pm. Puedes reservar entre las 6:00 pm y las 10:30 pm.");
        }
        if (comensales == null || comensales < 1) {
            throw new IllegalArgumentException("Indica cuántos comensales serán.");
        }
        int maxima = capacidadMaxima();
        if (comensales > maxima) {
            throw new IllegalArgumentException("Nuestra mesa más grande es de " + maxima
                    + " personas. Para grupos mayores llámanos al 997 912 254.");
        }
        String mot = motivo == null ? "" : motivo.trim();
        if (!List.of("Cumpleaños", "Aniversario", "Reunión familiar", "Otro").contains(mot)) {
            throw new IllegalArgumentException("Elige el motivo de la lista.");
        }
        String con = contacto == null ? "" : contacto.trim();
        if (con.length() < 5 || con.length() > 150) {
            throw new IllegalArgumentException("Escribe tu nombre y teléfono de contacto.");
        }

        MesaDisponible elegida = null;
        for (MesaDisponible d : disponibilidad(fecha, hora, comensales)) {
            if (d.isLibre() && (elegida == null || d.getCapacidad() < elegida.getCapacidad())) {
                elegida = d;
            }
        }
        if (elegida == null) {
            throw new IllegalArgumentException(
                    "No hay mesa libre para esa fecha, hora y cantidad de personas. Prueba con otra hora.");
        }

        Reserva r = new Reserva();
        r.setIdcliente(idcliente);
        r.setIdmesa(elegida.getIdmesa());
        r.setFecha(fecha);
        r.setHora(hora);
        r.setComensales(comensales);
        r.setMotivo(mot);
        r.setContacto(con);
        r.setEstado(PENDIENTE);
        return reservaRepository.save(r);
    }

    @Transactional
    public Reserva cancelar(Integer idreserva, Integer idcliente) {
        Reserva r = (idreserva == null) ? null : reservaRepository.findById(idreserva).orElse(null);
        if (r == null || !r.getIdcliente().equals(idcliente)) {
            throw new IllegalArgumentException("No encontramos esa reserva en tu cuenta.");
        }
        if (CANCELADA.equals(r.getEstado())) {
            return r;
        }
        if (LocalDateTime.of(r.getFecha(), r.getHora()).isBefore(LocalDateTime.now(PedidoServicio.LIMA))) {
            throw new IllegalArgumentException("Esa reserva ya pasó, no se puede cancelar.");
        }
        r.setEstado(CANCELADA);
        return reservaRepository.save(r);
    }
}
