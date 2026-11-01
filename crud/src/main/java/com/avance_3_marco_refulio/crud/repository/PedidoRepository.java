package com.avance_3_marco_refulio.crud.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.avance_3_marco_refulio.crud.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido,Integer> {

    // para el ambiente del cliente: solo sus pedidos
    List<Pedido> findByIdclienteOrderByIdpedidoDesc(Integer idcliente);
}
