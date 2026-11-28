package com.marco.proyecto_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marco.proyecto_final.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido,Integer> {

    // para el ambiente del cliente: solo sus pedidos
    List<Pedido> findByIdclienteOrderByIdpedidoDesc(Integer idcliente);
}
