package com.marco.proyecto_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marco.proyecto_final.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva,Integer> {

    // para el ambiente del cliente: solo sus reservas
    List<Reserva> findByIdclienteOrderByFechaDescHoraDesc(Integer idcliente);
    // para saber que mesas ya estan tomadas en un dia (las canceladas no cuentan)
    List<Reserva> findByFechaAndEstadoNot(java.time.LocalDate fecha, String estado);
}
