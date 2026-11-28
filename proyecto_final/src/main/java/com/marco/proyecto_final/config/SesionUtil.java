package com.marco.proyecto_final.config;

import jakarta.servlet.http.HttpSession;

// Pequenas ayudas para leer quien inicio sesion (los datos los guarda LoginController al ingresar)
public final class SesionUtil {

    private SesionUtil() {
    }

    public static Integer idCliente(HttpSession sesion) {
        return (Integer) sesion.getAttribute("sesionId");
    }

    public static boolean esAdmin(HttpSession sesion) {
        return AccesoInterceptor.ADMIN.equals(sesion.getAttribute("sesionRol"));
    }
}
