package com.marco.proyecto_final.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.marco.proyecto_final.service.CarritoServicio;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// Deja disponible en todas las plantillas el nombre y el perfil de quien inicio sesion,
// y cuantos platos lleva en su carrito (para la barra "Ver mi pedido" de la carta)
@ControllerAdvice
public class DatosSesionAdvice {

    private final CarritoServicio carritoServicio;

    public DatosSesionAdvice(CarritoServicio carritoServicio) {
        this.carritoServicio = carritoServicio;
    }

    @ModelAttribute("usuarioNombre")
    public String usuarioNombre(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return (sesion == null) ? null : (String) sesion.getAttribute("sesionNombre");
    }

    @ModelAttribute("usuarioRol")
    public String usuarioRol(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return (sesion == null) ? null : (String) sesion.getAttribute("sesionRol");
    }

    @ModelAttribute("carrito")
    public CarritoServicio.Resumen carrito(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("sesionId") == null) {
            return null;
        }
        return carritoServicio.resumen(sesion);
    }
}
