package com.trafficguard.backend.mapper;

import com.trafficguard.backend.dto.OrderRequest;
import com.trafficguard.backend.dto.OrderResponse;
import com.trafficguard.backend.model.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class OrderMapper {

    public Order toEntity(OrderRequest request){
        return Order.builder()
                .customerName(request.customerName())
                .product(request.product())
                .quantity(request.quantity())
                .price(request.price()) // Birim fiyat
                .totalPrice(request.price().multiply(BigDecimal.valueOf(request.quantity()))) // Toplam fiyat hesaplama
                .status("PENDING") // İlk statü her zaman bekliyor olur
                .createdAt(LocalDateTime.now())
                .build();
    }

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getProduct(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getCreatedAt()
        );
    }
}
