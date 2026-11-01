package com.avance_3_marco_refulio.crud.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.avance_3_marco_refulio.crud.config.AccesoInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class InicioController {

    // pagina de inicio: el administrador ve el panel con todos los CRUD;
    // el cliente es enviado a su propio ambiente
    @GetMapping("/")
    public String inicio(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        String rol = (sesion == null) ? null : (String) sesion.getAttribute("sesionRol");
        if (!AccesoInterceptor.ADMIN.equals(rol)) {
            return "redirect:/cliente";
        }
        return "inicio";
    }
}
