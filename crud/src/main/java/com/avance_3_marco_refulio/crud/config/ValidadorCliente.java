package com.avance_3_marco_refulio.crud.config;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.ModoPagoRepository;
import com.avance_3_marco_refulio.crud.repository.ZonaRepository;

// Validaciones de un cliente, compartidas por el CRUD del administrador
// y por el registro que hace el propio cliente en la web.
@Component
public class ValidadorCliente {

    public static final String MENSAJE_EDAD = "Lo siento, la edad mínima permitida es 18 años";

    private static final Pattern DNI = Pattern.compile("^[0-9]{8}$");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;

    public ValidadorCliente(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
                            ModoPagoRepository modoPagoRepository) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
    }

    private boolean vacio(String s) {
        return s == null || s.isEmpty();
    }

    // Devuelve el mensaje del problema, o null si todo esta bien.
    // idActual = null cuando es un cliente nuevo; con valor cuando se esta editando.
    public String validar(Cliente c, Integer idActual, boolean exigeClave) {
        if (vacio(c.getNombres()) || vacio(c.getApellidos()) || vacio(c.getTelefono())
                || vacio(c.getCorreo()) || vacio(c.getDireccion()) || vacio(c.getDni())) {
            return "Completa todos los campos obligatorios.";
        }
        if (c.getEdad() == null) {
            return "Escribe tu edad.";
        }
        if (c.getEdad() < 18) {
            return MENSAJE_EDAD;
        }
        if (c.getEdad() > 120) {
            return "Revisa la edad ingresada.";
        }
        if (!DNI.matcher(c.getDni()).matches()) {
            return "El DNI debe tener exactamente 8 números.";
        }
        if (!CORREO.matcher(c.getCorreo()).matches()) {
            return "El correo electrónico no tiene un formato válido.";
        }
        String clave = c.getContrasena();
        if (exigeClave || !vacio(clave)) {
            if (vacio(clave) || clave.length() < 10) {
                return "La contraseña debe tener mínimo 10 caracteres.";
            }
        }
        if (c.getIdzona() == null || !zonaRepository.existsById(c.getIdzona())) {
            return "Elige una zona del cliente de la lista.";
        }
        if (c.getIdmodo() == null || !modoPagoRepository.existsById(c.getIdmodo())) {
            return "Elige un modo de pago de la lista.";
        }
        if (!Boolean.TRUE.equals(c.getAceptaTerminos())) {
            return "El cliente debe aceptar los términos y condiciones.";
        }

        // ---- validacion por DNI: ¿ya existe este cliente?
        Optional<Cliente> porDni = clienteRepository.findByDni(c.getDni());
        if (porDni.isPresent() && !porDni.get().getIdcliente().equals(idActual)) {
            Cliente otro = porDni.get();
            return "Este cliente ya existe: el DNI " + c.getDni() + " pertenece a " + otro.getNombres() + " " + otro.getApellidos() + ".";
        }
        // ---- validacion de los datos del cliente: correo y telefono no pueden repetirse
        Optional<Cliente> porCorreo = clienteRepository.findByCorreo(c.getCorreo());
        if (porCorreo.isPresent() && !porCorreo.get().getIdcliente().equals(idActual)) {
            return "Ya hay un cliente registrado con el correo " + c.getCorreo() + ".";
        }
        List<Cliente> porTelefono = clienteRepository.findByTelefono(c.getTelefono());
        for (Cliente otro : porTelefono) {
            if (!otro.getIdcliente().equals(idActual)) {
                return "Ya hay un cliente registrado con el teléfono " + c.getTelefono() + ".";
            }
        }
        return null;
    }
}
