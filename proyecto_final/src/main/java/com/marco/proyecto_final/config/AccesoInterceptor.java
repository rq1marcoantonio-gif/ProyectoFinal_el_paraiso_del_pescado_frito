package com.marco.proyecto_final.config;

import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.Usuario;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// "Portero" de la aplicacion: antes de entrar a cualquier pantalla revisa
// 1) que haya iniciado sesion, 2) que su cuenta siga Activa en MySQL y
// 3) que su perfil (Cliente / Administrador) tenga permiso para esa ruta.
@Component
public class AccesoInterceptor implements HandlerInterceptor {

    public static final String ADMIN = "Administrador";
    public static final String CLIENTE = "Cliente";

    // rutas que solo puede usar el administrador
    private static final Set<String> RUTAS_ADMIN = Set.of(
            "clientes", "usuarios", "categorias", "platos", "mesas", "reservas", "pedidos", "detalles");

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SesionesActivas sesionesActivas;

    public AccesoInterceptor(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository,
            SesionesActivas sesionesActivas) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.sesionesActivas = sesionesActivas;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String contexto = request.getContextPath();
        // paginas privadas: el navegador no las guarda, asi con el boton "atras"
        // despues de cerrar sesion
        // NO se ve informacion de la cuenta (vuelve a pedirla al servidor y el portero
        // la rechaza)
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        HttpSession sesion = request.getSession(false);
        Integer id = (sesion == null) ? null : (Integer) sesion.getAttribute("sesionId");

        if (id == null) {
            response.sendRedirect(contexto + "/login");
            return false;
        }

        // se vuelve a consultar MySQL: si dieron de baja al cliente, su sesion deja de
        // servir
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente == null || !"Activo".equals(cliente.getEstado())) {
            sesionesActivas.quitar(id);
            sesion.invalidate();
            response.sendRedirect(contexto + "/login?baja");
            return false;
        }

        // el perfil tambien se relee de la base, asi un cambio en "Usuarios" se aplica
        // al instante
        String rol = usuarioRepository.findByIdcliente(id).map(Usuario::getEstado).orElse(CLIENTE);
        sesionesActivas.marcar(id);
        sesion.setAttribute("sesionRol", rol);
        sesion.setAttribute("sesionNombre", cliente.getNombres() + " " + cliente.getApellidos());

        String ruta = request.getRequestURI().substring(contexto.length());
        String primerTramo = ruta.startsWith("/") ? ruta.substring(1) : ruta;
        int corte = primerTramo.indexOf('/');
        if (corte >= 0) {
            primerTramo = primerTramo.substring(0, corte);
        }

        if (RUTAS_ADMIN.contains(primerTramo) && !ADMIN.equals(rol)) {
            response.sendRedirect(contexto + "/cliente");
            return false;
        }
        return true;
    }
}
