package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.OrderItemModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItemModel, Long> {

    // total vendido por produto, contando só pedidos pagos
    @Query("select i.product.id, sum(i.quantity) from OrderItemModel i " +
            "where i.order.status = com.ifrn.academia.entities.OrderStatus.PAID group by i.product.id")
    List<Object[]> soldByProduct();
}