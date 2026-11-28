package com.marco.proyecto_final.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.marco.proyecto_final.config.SesionUtil;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.service.BoletaDatos;
import com.marco.proyecto_final.service.BoletaPdf;
import com.marco.proyecto_final.service.BoletaServicio;
import com.marco.proyecto_final.service.PedidoServicio;

import jakarta.servlet.http.HttpSession;

// La boleta del pedido: se ve en pantalla (/boleta/{id}) y se descarga en PDF (/boleta/{id}/pdf).
// La puede abrir el administrador o el cliente DUENO del pedido, y solo cuando el pedido ya esta Entregado.
@Controller
@RequestMapping("/boleta")
public class BoletaController {

    private final PedidoRepository pedidoRepository;
    private final BoletaServicio boletaServicio;

    public BoletaController(PedidoRepository pedidoRepository, BoletaServicio boletaServicio) {
        this.pedidoRepository = pedidoRepository;
        this.boletaServicio = boletaServicio;
    }

    // devuelve el motivo por el que NO se puede ver la boleta, o null si todo esta bien
    private String motivoDeRechazo(Pedido pedido, HttpSession sesion) {
        if (pedido == null) {
            return "El pedido no existe.";
        }
        if (!SesionUtil.esAdmin(sesion) && !pedido.getIdcliente().equals(SesionUtil.idCliente(sesion))) {
            return "Ese pedido no es tuyo.";
        }
        if (!PedidoServicio.ENTREGADO.equals(pedido.getEstado())) {
            return "La boleta se emite cuando el pedido está ENTREGADO.";
        }
        return null;
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable("id") Integer id, HttpSession sesion, Model model, RedirectAttributes ra) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        String rechazo = motivoDeRechazo(pedido, sesion);
        if (rechazo != null) {
            ra.addFlashAttribute("error", rechazo);
            return SesionUtil.esAdmin(sesion) ? "redirect:/pedidos" : "redirect:/cliente/pedidos";
        }
        boolean admin = SesionUtil.esAdmin(sesion);
        BoletaDatos boleta = boletaServicio.armar(pedido);
        model.addAttribute("b", boleta);
        model.addAttribute("volverA", admin ? "/pedidos/ver/" + id : "/cliente/pedidos/" + id);
        model.addAttribute("volverTexto", admin ? "Volver al pedido" : "Volver a mi pedido");
        return "boleta";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable("id") Integer id, HttpSession sesion) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        String rechazo = motivoDeRechazo(pedido, sesion);
        if (rechazo != null) {
            return ResponseEntity.status(404).body(rechazo.getBytes(StandardCharsets.UTF_8));
        }
        byte[] contenido = BoletaPdf.generar(boletaServicio.armar(pedido));
        String nombreArchivo = "Boleta-" + BoletaServicio.numeroBoleta(id) + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreArchivo + "\"")
                .body(contenido);
    }
}
