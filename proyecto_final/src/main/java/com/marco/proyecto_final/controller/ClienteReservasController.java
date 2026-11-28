package com.marco.proyecto_final.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.marco.proyecto_final.config.SesionUtil;
import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.Mesa;
import com.marco.proyecto_final.model.Reserva;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.MesaRepository;
import com.marco.proyecto_final.repository.ReservaRepository;
import com.marco.proyecto_final.service.ReservaServicio;

import jakarta.servlet.http.HttpSession;

// "Reservar mesa": el cliente reserva y ve SUS reservas (tabla reservas de MySQL)
@Controller
@RequestMapping("/cliente/reservas")
public class ClienteReservasController {

    public static final List<String> MOTIVOS = List.of("Cumpleaños", "Aniversario", "Reunión familiar", "Otro");

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final MesaRepository mesaRepository;
    private final ReservaServicio reservaServicio;

    public ClienteReservasController(ReservaRepository reservaRepository, ClienteRepository clienteRepository,
                                     MesaRepository mesaRepository, ReservaServicio reservaServicio) {
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.mesaRepository = mesaRepository;
        this.reservaServicio = reservaServicio;
    }

    @GetMapping
    public String pagina(HttpSession sesion, Model model) {
        Integer id = SesionUtil.idCliente(sesion);
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));

        // numero de mesa de cada reserva (para mostrarlo en "Mis reservas")
        Map<Integer, Integer> numeroMesa = new LinkedHashMap<>();
        for (Mesa m : mesaRepository.findAll()) {
            numeroMesa.put(m.getIdmesa(), m.getNumero());
        }
        LocalDate hoy = ReservaServicio.hoy();
        model.addAttribute("hoy", hoy.toString());
        model.addAttribute("motivos", MOTIVOS);
        model.addAttribute("disponibilidad", reservaServicio.disponibilidad(hoy, null, null));
        model.addAttribute("reservasL", reservaRepository.findByIdclienteOrderByFechaDescHoraDesc(id));
        model.addAttribute("numeroMesa", numeroMesa);
        model.addAttribute("capacidadMaxima", reservaServicio.capacidadMaxima());
        if (!model.asMap().containsKey("formFecha")) {
            model.addAttribute("formFecha", hoy.toString());
            model.addAttribute("formHora", "20:00");
            model.addAttribute("formComensales", 4);
            model.addAttribute("formMotivo", "Cumpleaños");
            model.addAttribute("formContacto", cliente.getNombres() + " " + cliente.getApellidos() + " · " + cliente.getTelefono());
        }
        return "cliente/reservas";
    }

    @PostMapping
    public String reservar(@RequestParam("fecha") String fecha, @RequestParam("hora") String hora,
                           @RequestParam(value = "comensales", required = false) Integer comensales, @RequestParam("motivo") String motivo,
                           @RequestParam("contacto") String contacto, HttpSession sesion, RedirectAttributes ra) {
        try {
            LocalDate f;
            LocalTime h;
            try {
                f = LocalDate.parse(fecha);
                h = LocalTime.parse(hora);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Elige la fecha y la hora de tu reserva.");
            }
            Reserva r = reservaServicio.reservar(SesionUtil.idCliente(sesion), f, h, comensales, motivo, contacto);
            Integer numero = mesaRepository.findById(r.getIdmesa()).map(Mesa::getNumero).orElse(null);
            ra.addFlashAttribute("mensaje", "¡Reserva registrada! Te asignamos la mesa " + numero
                    + " y queda pendiente de confirmación por el restaurante.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("formFecha", fecha);
            ra.addFlashAttribute("formHora", hora);
            ra.addFlashAttribute("formComensales", comensales);
            ra.addFlashAttribute("formMotivo", motivo);
            ra.addFlashAttribute("formContacto", contacto);
        }
        return "redirect:/cliente/reservas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable("id") Integer id, HttpSession sesion, RedirectAttributes ra) {
        try {
            reservaServicio.cancelar(id, SesionUtil.idCliente(sesion));
            ra.addFlashAttribute("mensaje", "Tu reserva fue cancelada.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cliente/reservas";
    }

    // la pagina lo llama (sin recargar) cuando el cliente cambia la fecha, la hora o los comensales
    @GetMapping("/disponibilidad")
    @ResponseBody
    public List<Map<String, Object>> disponibilidad(@RequestParam("fecha") String fecha,
                                                     @RequestParam(value = "hora", required = false) String hora,
                                                     @RequestParam(value = "comensales", required = false) Integer comensales) {
        List<Map<String, Object>> salida = new ArrayList<>();
        try {
            LocalDate f = LocalDate.parse(fecha);
            LocalTime h = (hora == null || hora.isBlank()) ? null : LocalTime.parse(hora);
            for (ReservaServicio.MesaDisponible d : reservaServicio.disponibilidad(f, h, comensales)) {
                Map<String, Object> fila = new LinkedHashMap<>();
                fila.put("numero", d.getNumero());
                fila.put("capacidad", d.getCapacidad());
                fila.put("libre", d.isLibre());
                fila.put("detalle", d.getDetalle());
                salida.add(fila);
            }
        } catch (DateTimeParseException ex) {
            // fecha u hora invalida: se devuelve la lista vacia
        }
        return salida;
    }
}
