package com.marco.proyecto_final.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marco.proyecto_final.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario,Integer> {

    Optional<Usuario> findByIdcliente(Integer idcliente);
}
