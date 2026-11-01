package com.avance_3_marco_refulio.crud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="clientes")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idcliente;

    @Column(name="nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name="apellidos", nullable = false, length = 120)
    private String apellidos;

    @Column(name="telefono", nullable = false, length = 20)
    private String telefono;

    @Column(name="correo", nullable = false, length = 120)
    private String correo;

    @Column(name="direccion", nullable = false, length = 200)
    private String direccion;

    @Column(name="dni", nullable = false, length = 8)
    private String dni;

    // aqui se guarda la clave YA CIFRADA (nunca la clave escrita por el cliente)
    @Column(name="edad", nullable = false)
    private Integer edad;

    @Column(name="contrasena", nullable = false, length = 200)
    private String contrasena;

    @Column(name="idzona", nullable = false)
    private Integer idzona;

    @Column(name="idmodo", nullable = false)
    private Integer idmodo;

    @Column(name="acepta_terminos", nullable = false)
    private Boolean aceptaTerminos = false;

    // Activo / Baja  (dar de baja no borra al cliente, solo le quita el acceso)
    @Column(name="estado", nullable = false, length = 10)
    private String estado = "Activo";

    //metodos de lectura y escritura
    public Integer getIdcliente() {
        return idcliente;
    }
    public void setIdcliente(Integer idcliente) {
        this.idcliente = idcliente;
    }
    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }
    public String getApellidos() {
        return apellidos;
    }
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public Boolean getAceptaTerminos() {
        return aceptaTerminos;
    }
    public void setAceptaTerminos(Boolean aceptaTerminos) {
        this.aceptaTerminos = aceptaTerminos;
    }
    public String getDni() {
        return dni;
    }
    public void setDni(String dni) {
        this.dni = dni;
    }
    public Integer getEdad() {
        return edad;
    }
    public void setEdad(Integer edad) {
        this.edad = edad;
    }
    public String getContrasena() {
        return contrasena;
    }
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    public Integer getIdzona() {
        return idzona;
    }
    public void setIdzona(Integer idzona) {
        this.idzona = idzona;
    }
    public Integer getIdmodo() {
        return idmodo;
    }
    public void setIdmodo(Integer idmodo) {
        this.idmodo = idmodo;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
