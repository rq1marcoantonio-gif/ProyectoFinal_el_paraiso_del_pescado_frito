package com.avance_3_marco_refulio.crud.config;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.avance_3_marco_refulio.crud.model.Categoria;
import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.model.DetallePedido;
import com.avance_3_marco_refulio.crud.model.Mesa;
import com.avance_3_marco_refulio.crud.model.ModoPago;
import com.avance_3_marco_refulio.crud.model.Pedido;
import com.avance_3_marco_refulio.crud.model.Plato;
import com.avance_3_marco_refulio.crud.model.Reserva;
import com.avance_3_marco_refulio.crud.model.Usuario;
import com.avance_3_marco_refulio.crud.model.Zona;
import com.avance_3_marco_refulio.crud.repository.CategoriaRepository;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.DetallePedidoRepository;
import com.avance_3_marco_refulio.crud.repository.MesaRepository;
import com.avance_3_marco_refulio.crud.repository.ModoPagoRepository;
import com.avance_3_marco_refulio.crud.repository.PedidoRepository;
import com.avance_3_marco_refulio.crud.repository.PlatoRepository;
import com.avance_3_marco_refulio.crud.repository.ReservaRepository;
import com.avance_3_marco_refulio.crud.repository.UsuarioRepository;
import com.avance_3_marco_refulio.crud.repository.ZonaRepository;

// Se ejecuta SOLO al arrancar la aplicacion, cuando Hibernate ya creo las tablas:
//   1) agrega las relaciones (llaves foraneas), los datos unicos y las reglas de la base
//   2) carga los datos iniciales (zonas, modos de pago, carta, mesas y las cuentas de ejemplo)
// Cada paso revisa antes si ya existe, asi que se puede arrancar la aplicacion muchas veces.
@Component
public class InicializadorBD implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorBD.class);

    private final DataSource dataSource;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final PlatoRepository platoRepository;
    private final MesaRepository mesaRepository;
    private final ReservaRepository reservaRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public InicializadorBD(DataSource dataSource, ZonaRepository zonaRepository, ModoPagoRepository modoPagoRepository,
            ClienteRepository clienteRepository, UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository, PlatoRepository platoRepository,
            MesaRepository mesaRepository, ReservaRepository reservaRepository,
            PedidoRepository pedidoRepository, DetallePedidoRepository detallePedidoRepository) {
        this.dataSource = dataSource;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.platoRepository = platoRepository;
        this.mesaRepository = mesaRepository;
        this.reservaRepository = reservaRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    @Override
    public void run(String... args) {
        crearRelacionesYReglas();
        cargarDatosIniciales();
    }

    // ------------------------------------------------------------------
    // 1) Relaciones entre tablas, datos unicos y reglas
    // ------------------------------------------------------------------
    private void crearRelacionesYReglas() {
        String[][] pasos = {
                // datos que no se pueden repetir
                { "zonas", "uq_zonas_nombre", "UNIQUE (nombre)" },
                { "modos_pago", "uq_modos_pago_nombre", "UNIQUE (nombre)" },
                { "mesas", "uq_mesas_numero", "UNIQUE (numero)" },
                { "clientes", "uq_clientes_dni", "UNIQUE (dni)" },
                { "clientes", "uq_clientes_correo", "UNIQUE (correo)" },
                { "usuarios", "uq_usuarios_cliente", "UNIQUE (idcliente)" },
                { "usuarios", "uq_usuarios_dni", "UNIQUE (dni)" },
                // relaciones (llaves foraneas)
                { "clientes", "fk_clientes_zona",
                        "FOREIGN KEY (idzona) REFERENCES zonas (idzona) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "clientes", "fk_clientes_modo",
                        "FOREIGN KEY (idmodo) REFERENCES modos_pago (idmodo) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "usuarios", "fk_usuarios_cliente",
                        "FOREIGN KEY (idcliente) REFERENCES clientes (idcliente) ON DELETE CASCADE ON UPDATE CASCADE" },
                { "platos", "fk_platos_categoria",
                        "FOREIGN KEY (idcategoria) REFERENCES categorias (idcategoria) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "reservas", "fk_reservas_cliente",
                        "FOREIGN KEY (idcliente) REFERENCES clientes (idcliente) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "reservas", "fk_reservas_mesa",
                        "FOREIGN KEY (idmesa) REFERENCES mesas (idmesa) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "pedidos", "fk_pedidos_cliente",
                        "FOREIGN KEY (idcliente) REFERENCES clientes (idcliente) ON DELETE RESTRICT ON UPDATE CASCADE" },
                { "detalle_pedidos", "fk_detalle_pedido",
                        "FOREIGN KEY (idpedido) REFERENCES pedidos (idpedido) ON DELETE CASCADE ON UPDATE CASCADE" },
                { "detalle_pedidos", "fk_detalle_plato",
                        "FOREIGN KEY (idplato) REFERENCES platos (idplato) ON DELETE RESTRICT ON UPDATE CASCADE" },
                // reglas de la base
                { "clientes", "ck_clientes_dni", "CHECK (dni REGEXP '^[0-9]{8}$')" },
                { "clientes", "ck_clientes_edad", "CHECK (edad >= 18)" },
                { "clientes", "ck_clientes_estado", "CHECK (estado IN ('Activo','Baja'))" },
                { "usuarios", "ck_usuarios_edad", "CHECK (edad >= 18)" },
                { "usuarios", "ck_usuarios_estado", "CHECK (estado IN ('Cliente','Administrador'))" },
                { "platos", "ck_platos_precio", "CHECK (precio >= 0)" },
                { "mesas", "ck_mesas_capacidad", "CHECK (capacidad > 0)" },
                { "reservas", "ck_reservas_comensales", "CHECK (comensales > 0)" },
                { "pedidos", "ck_pedidos_total", "CHECK (total >= 0)" },
                { "detalle_pedidos", "ck_detalle_cantidad", "CHECK (cantidad > 0)" }
        };

        int nuevos = 0;
        try (Connection con = dataSource.getConnection()) {
            for (String[] p : pasos) {
                String tabla = p[0];
                String nombre = p[1];
                String definicion = p[2];
                try {
                    if (!existeRestriccion(con, tabla, nombre)) {
                        try (Statement st = con.createStatement()) {
                            st.execute("ALTER TABLE " + tabla + " ADD CONSTRAINT " + nombre + " " + definicion);
                        }
                        nuevos++;
                    }
                } catch (Exception ex) {
                    // si algo no se pudo (por ejemplo datos viejos que no cumplen la regla) se
                    // avisa y se sigue
                    log.warn("No se pudo agregar {} en {}: {}", nombre, tabla, ex.getMessage());
                }
            }
        } catch (Exception ex) {
            log.warn("No se pudieron crear las relaciones de la base: {}", ex.getMessage());
        }
        log.info("Relaciones y reglas de la base listas ({} nuevas).", nuevos);
    }

    private boolean existeRestriccion(Connection con, String tabla, String nombre) throws Exception {
        String sql = "SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS "
                + "WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = ? AND CONSTRAINT_NAME = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ------------------------------------------------------------------
    // 2) Datos iniciales (solo si la tabla esta vacia)
    // ------------------------------------------------------------------
    private void cargarDatosIniciales() {
        if (zonaRepository.count() == 0) {
            for (String nombre : new String[] { "Tahuantinsuyo - Zona 1", "Tahuantinsuyo - Zona 2",
                    "Tahuantinsuyo - Zona 3",
                    "Tahuantinsuyo - Zona 4", "Payet - Zona 1", "Payet - Zona 2", "Payet - Zona 3" }) {
                Zona z = new Zona();
                z.setNombre(nombre);
                zonaRepository.save(z);
            }
        }
        if (modoPagoRepository.count() == 0) {
            for (String nombre : new String[] { "Plin", "Yape", "Efectivo", "Pago con tarjeta" }) {
                ModoPago m = new ModoPago();
                m.setNombre(nombre);
                modoPagoRepository.save(m);
            }
        }

        // cuentas para poder entrar la primera vez
        // Administrador -> DNI 10203040 o admin@elparaiso.com | clave: Admin2026Paraiso
        // Cliente -> DNI 45872136 o maria.torres@ejemplo.com | clave: Maria2026Plato 
        Integer idMaria = null;
        if (clienteRepository.count() == 0) {
            Cliente maria = nuevoCliente("María", "Torres", "987654321", "maria.torres@ejemplo.com",
                    "Jr. Las Gaviotas 245", "45872136", 28, "Maria2026Plato", 1, 3);
            Cliente admin = nuevoCliente("Administrador", "El Paraíso", "997912254", "admin@elparaiso.com",
                    "Local principal del restaurante", "10203040", 30, "Admin2026Paraiso", 5, 3);
            idMaria = maria.getIdcliente();
            nuevoUsuario(maria, "Cliente");
            nuevoUsuario(admin, "Administrador");
        }

        if (categoriaRepository.count() == 0) {
            Categoria fritos = nuevaCategoria("Fritos de la casa", "c/arroz, yuca dorada y sarza criolla");
            Categoria otros = nuevaCategoria("Otros: ceviches y sopas", "preparados al momento");
            nuevoPlato(fritos, "Chita frita", "Filete entero, crocante por fuera y jugoso por dentro.", "28.00",
                    "img/chita_frita.webp");
            nuevoPlato(fritos, "Lenguado frito", "Nuestro clásico de siempre, dorado en su punto.", "30.00",
                    "img/lenguado_frito.jfif");
            nuevoPlato(fritos, "Cabrilla frita", "Carne firme, ideal para compartir en familia.", "27.00",
                    "img/cabrilla_frita.webp");
            nuevoPlato(fritos, "Trucha frita", "De crianza, con ese toque suave que le gusta a todos.", "26.00",
                    "img/trucha_Frita.jpg");
            nuevoPlato(otros, "Ceviche mixto", "Pescado y mariscos frescos, con su leche de tigre bien cargada.",
                    "32.00", "img/ceviche_mixto.jpg");
            nuevoPlato(otros, "Sopa de mariscos", "Calentito de mar, ideal para las noches más frescas.", "24.00",
                    "img/sopa_de_marisco.webp");
            nuevoPlato(otros, "Doncella frita", "Una de las favoritas de la casa, poco común de encontrar.", "29.00",
                    "img/doncella_frita.jfif");
            nuevoPlato(otros, "Hueveras doradas", "Preparadas con la receta de siempre de la casa.", "25.00",
                    "img/hueveras_doradas.jfif");
        }

        if (mesaRepository.count() == 0) {
            nuevaMesa(1, 4, "Libre");
            nuevaMesa(2, 6, "Libre");
            nuevaMesa(3, 2, "Ocupada");
            nuevaMesa(4, 8, "Libre");
        }

        // reservas y pedido de ejemplo, a nombre de María (solo si se acaba de crear a
        // María)
        if (idMaria != null) {
            nuevaReserva(idMaria, 1, LocalDate.of(2026, 9, 12), LocalTime.of(20, 0), 4, "Cumpleaños", "Confirmada");
            nuevaReserva(idMaria, 2, LocalDate.of(2026, 9, 28), LocalTime.of(19, 30), 6, "Reunión familiar",
                    "Pendiente");

            Pedido pedido = new Pedido();
            pedido.setIdcliente(idMaria);
            pedido.setFechaPedido(LocalDateTime.of(2026, 10, 4, 20, 15));
            pedido.setEstado("En camino");
            pedido.setDireccionEntrega("Jr. Las Gaviotas 245");
            pedido.setTelefono("987654321");
            pedido.setMetodoPago("Efectivo contra entrega");
            pedido.setTiempoEstimado("35-45 min");
            pedido.setTotal(new BigDecimal("116.00"));
            pedido = pedidoRepository.save(pedido);
            nuevoDetalle(pedido.getIdpedido(), 1, 1, "28.00");
            nuevoDetalle(pedido.getIdpedido(), 5, 2, "32.00");
            nuevoDetalle(pedido.getIdpedido(), 6, 1, "24.00");
        }
    }

    private Cliente nuevoCliente(String nombres, String apellidos, String telefono, String correo, String direccion,
            String dni, int edad, String clave, int idzona, int idmodo) {
        Cliente c = new Cliente();
        c.setNombres(nombres);
        c.setApellidos(apellidos);
        c.setTelefono(telefono);
        c.setCorreo(correo);
        c.setDireccion(direccion);
        c.setDni(dni);
        c.setEdad(edad);
        c.setContrasena(SeguridadClave.cifrar(clave));
        c.setIdzona(idzona);
        c.setIdmodo(idmodo);
        c.setAceptaTerminos(true);
        c.setEstado("Activo");
        return clienteRepository.save(c);
    }

    private void nuevoUsuario(Cliente c, String estado) {
        Usuario u = new Usuario();
        u.setIdcliente(c.getIdcliente());
        u.setDni(c.getDni());
        u.setNombreCompleto(c.getNombres() + " " + c.getApellidos());
        u.setDireccion(c.getDireccion());
        u.setTelefono(c.getTelefono());
        u.setEdad(c.getEdad());
        u.setEstado(estado);
        usuarioRepository.save(u);
    }

    private Categoria nuevaCategoria(String nombre, String descripcion) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        return categoriaRepository.save(c);
    }

    private void nuevoPlato(Categoria categoria, String nombre, String descripcion, String precio, String imagen) {
        Plato p = new Plato();
        p.setIdcategoria(categoria.getIdcategoria());
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(new BigDecimal(precio));
        p.setImagen(imagen);
        p.setDisponible(true);
        platoRepository.save(p);
    }

    private void nuevaMesa(int numero, int capacidad, String estado) {
        Mesa m = new Mesa();
        m.setNumero(numero);
        m.setCapacidad(capacidad);
        m.setEstado(estado);
        mesaRepository.save(m);
    }

    private void nuevaReserva(Integer idcliente, Integer idmesa, LocalDate fecha, LocalTime hora, int comensales,
            String motivo, String estado) {
        Reserva r = new Reserva();
        r.setIdcliente(idcliente);
        r.setIdmesa(idmesa);
        r.setFecha(fecha);
        r.setHora(hora);
        r.setComensales(comensales);
        r.setMotivo(motivo);
        r.setContacto("María Torres · 987 654 321");
        r.setEstado(estado);
        reservaRepository.save(r);
    }

    private void nuevoDetalle(Integer idpedido, Integer idplato, int cantidad, String precioUnitario) {
        BigDecimal precio = new BigDecimal(precioUnitario);
        DetallePedido d = new DetallePedido();
        d.setIdpedido(idpedido);
        d.setIdplato(idplato);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precio);
        d.setSubtotal(precio.multiply(BigDecimal.valueOf(cantidad)));
        detallePedidoRepository.save(d);
    }
}
