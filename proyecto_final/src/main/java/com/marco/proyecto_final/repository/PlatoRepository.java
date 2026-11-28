package com.marco.proyecto_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marco.proyecto_final.model.Plato;

public interface PlatoRepository extends JpaRepository<Plato,Integer> {
    // la carta del cliente: solo los platos disponibles
    java.util.List<Plato> findByDisponibleTrueOrderByIdcategoriaAscIdplatoAsc();

}
