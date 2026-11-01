package com.avance_3_marco_refulio.crud.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.avance_3_marco_refulio.crud.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente,Integer> {

    // validaciones: buscar si el cliente ya existe
    Optional<Cliente> findByDni(String dni);

    Optional<Cliente> findByCorreo(String correo);

    List<Cliente> findByTelefono(String telefono);

    // login: el usuario puede escribir su DNI o su correo
    Optional<Cliente> findByDniOrCorreo(String dni, String correo);

    List<Cliente> findAllByOrderByDniAsc();
}
