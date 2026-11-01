package com.avance_3_marco_refulio.crud.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.avance_3_marco_refulio.crud.model.DetallePedido;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido,Integer> {

    // sirve para sumar los platos de un pedido y calcular su total
    List<DetallePedido> findByIdpedido(Integer idpedido);
}
