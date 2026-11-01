package com.avance_3_marco_refulio.crud.config;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Cifrado de contraseñas con PBKDF2 (viene incluido en Java, no necesita librerias extra).
// En la base de datos NUNCA se guarda la clave real, solo su "huella" con este formato:
// pbkdf2$vueltas$sal$huella
public final class SeguridadClave {

    private static final int VUELTAS = 120000;
    private static final int LARGO_BITS = 256;

    private SeguridadClave() {
    }

    public static String cifrar(String clave) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        byte[] huella = calcular(clave, sal, VUELTAS);
        return "pbkdf2$" + VUELTAS + "$" + Base64.getEncoder().encodeToString(sal) + "$" + Base64.getEncoder().encodeToString(huella);
    }

    public static boolean coincide(String clave, String guardada) {
        if (clave == null || guardada == null) {
            return false;
        }
        String[] partes = guardada.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        try {
            int vueltas = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperada = Base64.getDecoder().decode(partes[3]);
            byte[] calculada = calcular(clave, sal, vueltas);
            return MessageDigest.isEqual(esperada, calculada);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] calcular(String clave, byte[] sal, int vueltas) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, vueltas, LARGO_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", ex);
        }
    }

}
