package com.avance_3_marco_refulio.crud.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// Deja disponible en todas las plantillas el nombre y el perfil de quien inicio sesion
@ControllerAdvice
public class DatosSesionAdvice {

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
}
