package com.avance_3_marco_refulio.crud.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.avance_3_marco_refulio.crud.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario,Integer> {

    Optional<Usuario> findByIdcliente(Integer idcliente);
}
