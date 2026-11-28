package com.marco.proyecto_final.service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Genera la boleta en PDF usando solo Java (sin librerias externas).
// Un PDF es un archivo de texto/bytes con una estructura fija: un catalogo, una lista de paginas, las
// fuentes y, por cada pagina, un "flujo" de instrucciones de dibujo (rectangulos, lineas y texto).
// Aqui se escriben esas instrucciones a mano y al final se arma la tabla de referencias (xref) del PDF.
// Se usan las fuentes estandar Helvetica y Helvetica-Bold, que todo lector de PDF ya trae.
public class BoletaPdf {

    private static final Charset WIN_1252 = Charset.forName("windows-1252");

    // medidas de la hoja A4 (en puntos: 1 punto = 1/72 de pulgada)
    private static final double ANCHO = 595;
    private static final double ALTO = 842;
    private static final double MARGEN = 40;

    // colores de la marca (azul marino, dorado, coral, arena)
    private static final double[] NAVY = {0.055, 0.227, 0.325};
    private static final double[] DORADO = {0.910, 0.639, 0.239};
    private static final double[] CORAL = {0.776, 0.239, 0.184};
    private static final double[] ARENA = {0.984, 0.965, 0.925};
    private static final double[] LINEA = {0.914, 0.875, 0.788};
    private static final double[] TEXTO = {0.122, 0.165, 0.141};
    private static final double[] GRIS = {0.478, 0.439, 0.373};
    private static final double[] VERDE = {0.173, 0.478, 0.239};
    private static final double[] BLANCO = {1, 1, 1};

    private static final int[] ANCHO_NORMAL = {
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
        1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
        333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
        556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584, 761,
        556, 761, 222, 556, 333, 1000, 556, 556, 333, 1000, 667, 333, 1000, 761, 611, 761,
        761, 222, 222, 333, 333, 350, 556, 1000, 333, 1000, 500, 333, 944, 761, 500, 667,
        278, 333, 556, 556, 556, 556, 260, 556, 333, 737, 370, 556, 584, 333, 737, 333,
        400, 584, 333, 333, 333, 556, 537, 278, 333, 333, 365, 556, 834, 834, 834, 611,
        667, 667, 667, 667, 667, 667, 1000, 722, 667, 667, 667, 667, 278, 278, 278, 278,
        722, 722, 778, 778, 778, 778, 778, 584, 778, 722, 722, 722, 722, 667, 667, 611,
        556, 556, 556, 556, 556, 556, 889, 500, 556, 556, 556, 556, 278, 278, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 584, 611, 556, 556, 556, 556, 500, 556, 500
    };

    private static final int[] ANCHO_NEGRITA = {
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        278, 333, 474, 556, 556, 889, 722, 238, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 333, 333, 584, 584, 584, 611,
        975, 722, 722, 722, 722, 667, 611, 778, 722, 278, 556, 722, 611, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 333, 278, 333, 584, 556,
        333, 556, 611, 556, 611, 556, 333, 611, 611, 278, 278, 556, 278, 889, 611, 611,
        611, 611, 389, 556, 333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584, 761,
        556, 761, 278, 556, 500, 1000, 556, 556, 333, 1000, 667, 333, 1000, 761, 611, 761,
        761, 278, 278, 500, 500, 350, 556, 1000, 333, 1000, 556, 333, 944, 761, 500, 667,
        278, 333, 556, 556, 556, 556, 280, 556, 333, 737, 370, 556, 584, 333, 737, 333,
        400, 584, 333, 333, 333, 611, 556, 278, 333, 333, 365, 556, 834, 834, 834, 611,
        722, 722, 722, 722, 722, 722, 1000, 722, 667, 667, 667, 667, 278, 278, 278, 278,
        722, 722, 778, 778, 778, 778, 778, 584, 778, 722, 722, 722, 722, 667, 667, 611,
        556, 556, 556, 556, 556, 556, 889, 556, 556, 556, 556, 556, 278, 278, 278, 278,
        611, 611, 611, 611, 611, 611, 611, 584, 611, 611, 611, 611, 611, 556, 611, 556
    };

    // ------------------------------------------------------------------
    //  Una pagina = una lista de instrucciones de dibujo
    // ------------------------------------------------------------------
    private static class Pagina {
        final StringBuilder sb = new StringBuilder();

        void rectangulo(double x, double yArriba, double ancho, double alto, double[] relleno, double[] borde) {
            double y = ALTO - yArriba - alto;
            if (relleno != null) {
                sb.append(num(relleno[0])).append(' ').append(num(relleno[1])).append(' ').append(num(relleno[2])).append(" rg\n");
            }
            if (borde != null) {
                sb.append(num(borde[0])).append(' ').append(num(borde[1])).append(' ').append(num(borde[2])).append(" RG\n0.8 w\n");
            }
            sb.append(num(x)).append(' ').append(num(y)).append(' ').append(num(ancho)).append(' ').append(num(alto)).append(" re ");
            sb.append(relleno != null && borde != null ? "B" : (relleno != null ? "f" : "S")).append('\n');
        }

        void linea(double x1, double yArriba1, double x2, double yArriba2, double grosor, double[] color) {
            sb.append(num(color[0])).append(' ').append(num(color[1])).append(' ').append(num(color[2])).append(" RG\n");
            sb.append(num(grosor)).append(" w\n");
            sb.append(num(x1)).append(' ').append(num(ALTO - yArriba1)).append(" m ");
            sb.append(num(x2)).append(' ').append(num(ALTO - yArriba2)).append(" l S\n");
        }

        // yArriba es la linea base del texto medida desde el borde superior de la hoja
        void texto(double x, double yArriba, double tamano, boolean negrita, double[] color, String t) {
            sb.append(num(color[0])).append(' ').append(num(color[1])).append(' ').append(num(color[2])).append(" rg\n");
            sb.append("BT /").append(negrita ? "F2" : "F1").append(' ').append(num(tamano)).append(" Tf 1 0 0 1 ");
            sb.append(num(x)).append(' ').append(num(ALTO - yArriba)).append(" Tm <").append(hex(t)).append("> Tj ET\n");
        }

        void textoDerecha(double xDerecha, double yArriba, double tamano, boolean negrita, double[] color, String t) {
            texto(xDerecha - ancho(t, tamano, negrita), yArriba, tamano, negrita, color, t);
        }

        void textoCentro(double xCentro, double yArriba, double tamano, boolean negrita, double[] color, String t) {
            texto(xCentro - ancho(t, tamano, negrita) / 2, yArriba, tamano, negrita, color, t);
        }
    }

    // ------------------------------------------------------------------
    //  Utilidades de texto
    // ------------------------------------------------------------------
    private static String num(double d) {
        String s = String.format(java.util.Locale.US, "%.2f", d);
        return s;
    }

    private static String hex(String t) {
        byte[] bytes = t.getBytes(WIN_1252);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }

    private static double ancho(String t, double tamano, boolean negrita) {
        int[] tabla = negrita ? ANCHO_NEGRITA : ANCHO_NORMAL;
        double suma = 0;
        for (byte b : t.getBytes(WIN_1252)) {
            suma += tabla[b & 0xFF];
        }
        return suma * tamano / 1000.0;
    }

    // corta un texto en varias lineas para que quepa en "maximo" puntos de ancho
    private static List<String> partir(String t, double maximo, double tamano, boolean negrita, int maxLineas) {
        List<String> lineas = new ArrayList<>();
        String restante = (t == null) ? "" : t.trim();
        while (!restante.isEmpty() && lineas.size() < maxLineas) {
            if (ancho(restante, tamano, negrita) <= maximo) {
                lineas.add(restante);
                restante = "";
                break;
            }
            int corte = restante.length();
            while (corte > 1 && ancho(restante.substring(0, corte), tamano, negrita) > maximo) {
                corte--;
            }
            int espacio = restante.lastIndexOf(' ', corte);
            if (espacio > 0 && espacio < corte && corte < restante.length()) {
                corte = espacio;
            }
            lineas.add(restante.substring(0, corte).trim());
            restante = restante.substring(corte).trim();
        }
        if (!restante.isEmpty()) {
            // no cupo todo: se termina con puntos suspensivos
            String ultima = lineas.remove(lineas.size() - 1);
            while (ultima.length() > 1 && ancho(ultima + "...", tamano, negrita) > maximo) {
                ultima = ultima.substring(0, ultima.length() - 1);
            }
            lineas.add(ultima.trim() + "...");
        }
        if (lineas.isEmpty()) {
            lineas.add("");
        }
        return lineas;
    }

    // ------------------------------------------------------------------
    //  Armado de la boleta
    // ------------------------------------------------------------------
    private static final double COL_NUM = MARGEN + 8;
    private static final double COL_PLATO = MARGEN + 40;
    private static final double COL_CANT = 375;
    private static final double COL_PRECIO = 462;
    private static final double COL_IMPORTE = ANCHO - MARGEN - 8;
    private static final double ALTO_TOTALES = 125;
    private static final double LIMITE_INFERIOR = ALTO - 70;

    public static byte[] generar(BoletaDatos b) {
        List<Pagina> paginas = new ArrayList<>();
        Pagina p = new Pagina();
        paginas.add(p);

        // ---- franja superior con el nombre del restaurante
        p.rectangulo(0, 0, ANCHO, 96, NAVY, null);
        p.rectangulo(0, 96, ANCHO, 4, DORADO, null);
        p.texto(MARGEN, 44, 21, true, BLANCO, BoletaDatos.NEGOCIO);
        p.texto(MARGEN, 62, 10.5, false, DORADO, BoletaDatos.LEMA);
        p.texto(MARGEN, 80, 8.5, false, new double[]{0.86, 0.91, 0.94}, BoletaDatos.CONTACTO);

        // ---- cuadro con el numero de boleta
        double cx = ANCHO - MARGEN - 160;
        p.rectangulo(cx, 22, 160, 56, BLANCO, null);
        p.textoCentro(cx + 80, 42, 11, true, NAVY, "BOLETA DE VENTA");
        p.textoCentro(cx + 80, 64, 15, true, CORAL, "N.º " + b.getNumeroBoleta());

        // ---- estado y fechas
        double y = 124;
        p.texto(MARGEN, y, 9, true, VERDE, "ESTADO DEL PEDIDO: " + b.getEstado());
        p.textoDerecha(ANCHO - MARGEN, y, 9, false, GRIS, "Emitida el " + b.getEmitida());
        p.texto(MARGEN, y + 15, 9, false, GRIS, "Pedido realizado: " + b.getFechaPedido() + "   ·   Entregado: " + b.getFechaEntrega());

        // ---- datos del cliente (dos columnas)
        y = 152;
        double anchoCol = (ANCHO - 2 * MARGEN - 36) / 2;
        double xIzq = MARGEN + 14;
        double xDer = MARGEN + 14 + anchoCol + 8;
        double anchoValor = anchoCol - 4;

        String[][] izq = {
            {"Cliente", b.getClienteNombre()},
            {"DNI", b.getDni()},
            {"Teléfono", b.getTelefono()},
            {"Correo electrónico", b.getCorreo()},
        };
        String[][] der = {
            {"Dirección de entrega", b.getDireccionEntrega()},
            {"Zona", b.getZona()},
            {"Pedido N.º", b.getNumeroPedido()},
            {"Forma de pago", b.getMetodoPago()},
        };
        double altoIzq = alturaBloque(izq, anchoValor);
        double altoDer = alturaBloque(der, anchoValor);
        double altoCaja = Math.max(altoIzq, altoDer) + 30;

        p.rectangulo(MARGEN, y, ANCHO - 2 * MARGEN, altoCaja, ARENA, LINEA);
        p.texto(MARGEN + 14, y + 17, 9.5, true, CORAL, "DATOS DEL CLIENTE");
        dibujarBloque(p, izq, xIzq, y + 34, anchoValor);
        dibujarBloque(p, der, xDer, y + 34, anchoValor);
        y = y + altoCaja + 22;

        // ---- tabla de platos
        y = cabeceraTabla(p, y);
        double altoFila;
        boolean zebra = false;
        for (BoletaDatos.Linea l : b.getLineas()) {
            List<String> nombre = partir(l.getPlato(), COL_CANT - COL_PLATO - 38, 10, false, 2);
            altoFila = 8 + 12.5 * nombre.size();
            if (y + altoFila > LIMITE_INFERIOR) {
                p = nuevaPagina(paginas);
                y = cabeceraTabla(p, 50);
                zebra = false;
            }
            if (zebra) {
                p.rectangulo(MARGEN, y, ANCHO - 2 * MARGEN, altoFila, ARENA, null);
            }
            zebra = !zebra;
            double base = y + 5 + 9.5;
            p.texto(COL_NUM, base, 10, false, TEXTO, String.valueOf(l.getNumero()));
            double yy = base;
            for (String parte : nombre) {
                p.texto(COL_PLATO, yy, 10, false, TEXTO, parte);
                yy += 12.5;
            }
            p.textoDerecha(COL_CANT, base, 10, false, TEXTO, String.valueOf(l.getCantidad()));
            p.textoDerecha(COL_PRECIO, base, 10, false, TEXTO, l.getPrecio());
            p.textoDerecha(COL_IMPORTE, base, 10, true, TEXTO, l.getImporte());
            y += altoFila;
        }
        p.linea(MARGEN, y, ANCHO - MARGEN, y, 1, LINEA);

        // ---- totales (si no caben, pasan a otra pagina)
        if (y + ALTO_TOTALES > LIMITE_INFERIOR + 20) {
            p = nuevaPagina(paginas);
            y = 50;
        }
        y += 22;
        p.texto(MARGEN + 8, y + 4, 9.5, false, GRIS, "Cantidad de platos: " + b.getCantidadPlatos());
        double xEtiqueta = 345;
        p.texto(xEtiqueta, y + 4, 10.5, false, TEXTO, "Subtotal");
        p.textoDerecha(COL_IMPORTE, y + 4, 10.5, false, TEXTO, "S/ " + b.getSubtotal());
        y += 20;
        p.texto(xEtiqueta, y + 4, 9, false, GRIS, "IGV (18%) incluido en el precio");
        p.textoDerecha(COL_IMPORTE, y + 4, 9, false, GRIS, "S/ " + b.getIgv());
        y += 14;
        p.rectangulo(xEtiqueta - 10, y + 2, ANCHO - MARGEN - (xEtiqueta - 10), 30, CORAL, null);
        p.texto(xEtiqueta, y + 22, 11.5, true, BLANCO, "TOTAL A PAGAR");
        p.textoDerecha(COL_IMPORTE, y + 22, 13.5, true, BLANCO, "S/ " + b.getTotal());
        y += 52;
        p.textoCentro(ANCHO / 2, y + 6, 11, true, NAVY, "¡Gracias por tu compra!");
        p.textoCentro(ANCHO / 2, y + 21, 9, false, GRIS, "Esperamos verte pronto en " + BoletaDatos.NEGOCIO + ".");

        return armarPdf(paginas, b);
    }

    private static Pagina nuevaPagina(List<Pagina> paginas) {
        Pagina p = new Pagina();
        paginas.add(p);
        return p;
    }

    private static double alturaBloque(String[][] filas, double anchoValor) {
        double alto = 0;
        for (String[] f : filas) {
            alto += 12 + 13 * partir(f[1], anchoValor, 10, true, 2).size() + 6;
        }
        return alto;
    }

    private static void dibujarBloque(Pagina p, String[][] filas, double x, double y, double anchoValor) {
        for (String[] f : filas) {
            p.texto(x, y, 8, false, GRIS, f[0]);
            y += 12.5;
            for (String linea : partir(f[1], anchoValor, 10, true, 2)) {
                p.texto(x, y, 10, true, TEXTO, linea);
                y += 13;
            }
            y += 6.5;
        }
    }

    private static double cabeceraTabla(Pagina p, double y) {
        p.rectangulo(MARGEN, y, ANCHO - 2 * MARGEN, 24, NAVY, null);
        double base = y + 16;
        p.texto(COL_NUM, base, 9.5, true, BLANCO, "N.º");
        p.texto(COL_PLATO, base, 9.5, true, BLANCO, "Plato");
        p.textoDerecha(COL_CANT, base, 9.5, true, BLANCO, "Cant.");
        p.textoDerecha(COL_PRECIO, base, 9.5, true, BLANCO, "P. unit. (S/)");
        p.textoDerecha(COL_IMPORTE, base, 9.5, true, BLANCO, "Importe (S/)");
        return y + 24;
    }

    // ------------------------------------------------------------------
    //  Estructura del archivo PDF
    // ------------------------------------------------------------------
    private static byte[] armarPdf(List<Pagina> paginas, BoletaDatos b) {
        int n = paginas.size();
        // numeracion de objetos: 1 catalogo, 2 paginas, 3 fuente normal, 4 fuente negrita, 5 info,
        // luego por cada pagina: un objeto "pagina" y un objeto "contenido"
        List<byte[]> objetos = new ArrayList<>();
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(6 + 2 * i).append(" 0 R ");
        }
        objetos.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        objetos.add(ascii("<< /Type /Pages /Kids [ " + kids + "] /Count " + n + " >>"));
        objetos.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objetos.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        String fecha = LocalDateTime.now(PedidoServicio.LIMA).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        objetos.add(ascii("<< /Title <" + utf16Hex("Boleta " + b.getNumeroBoleta() + " - " + BoletaDatos.NEGOCIO) + "> "
                + "/Author <" + utf16Hex(BoletaDatos.NEGOCIO) + "> "
                + "/Creator <" + utf16Hex("Sistema El Paraíso del Pescado Frito") + "> "
                + "/Producer <" + utf16Hex("BoletaPdf (Java)") + "> "
                + "/CreationDate (D:" + fecha + "-05'00') >>"));

        for (int i = 0; i < n; i++) {
            Pagina pg = paginas.get(i);
            // pie de pagina con el numero de pagina
            pg.linea(MARGEN, ALTO - 44, ANCHO - MARGEN, ALTO - 44, 0.6, LINEA);
            pg.texto(MARGEN, ALTO - 28, 8, false, GRIS, "Boleta " + b.getNumeroBoleta() + " · " + BoletaDatos.NEGOCIO);
            pg.textoDerecha(ANCHO - MARGEN, ALTO - 28, 8, false, GRIS, "Página " + (i + 1) + " de " + n);
            byte[] flujo = pg.sb.toString().getBytes(StandardCharsets.ISO_8859_1);
            objetos.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + (int) ANCHO + " " + (int) ALTO + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (7 + 2 * i) + " 0 R >>"));
            ByteArrayOutputStream c = new ByteArrayOutputStream();
            escribir(c, "<< /Length " + flujo.length + " >>\nstream\n");
            c.writeBytes(flujo);
            escribir(c, "\nendstream");
            objetos.add(c.toByteArray());
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        escribir(out, "%PDF-1.4\n");
        out.writeBytes(new byte[]{'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'});
        int[] posiciones = new int[objetos.size()];
        for (int i = 0; i < objetos.size(); i++) {
            posiciones[i] = out.size();
            escribir(out, (i + 1) + " 0 obj\n");
            out.writeBytes(objetos.get(i));
            escribir(out, "\nendobj\n");
        }
        int inicioXref = out.size();
        escribir(out, "xref\n0 " + (objetos.size() + 1) + "\n0000000000 65535 f \n");
        for (int pos : posiciones) {
            escribir(out, String.format("%010d 00000 n \n", pos));
        }
        escribir(out, "trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R /Info 5 0 R >>\nstartxref\n" + inicioXref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static void escribir(ByteArrayOutputStream out, String s) {
        out.writeBytes(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String utf16Hex(String t) {
        StringBuilder sb = new StringBuilder("FEFF");
        for (byte x : t.getBytes(StandardCharsets.UTF_16BE)) {
            sb.append(String.format("%02X", x & 0xFF));
        }
        return sb.toString();
    }
}
