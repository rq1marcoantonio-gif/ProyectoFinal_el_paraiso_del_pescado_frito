package com.avance_3_marco_refulio.crud.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.avance_3_marco_refulio.crud.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva,Integer> {

    // para el ambiente del cliente: solo sus reservas
    List<Reserva> findByIdclienteOrderByFechaDesc(Integer idcliente);
}
