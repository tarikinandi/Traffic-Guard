package com.trafficguard.backend.service;

import com.trafficguard.backend.dto.OrderRequest;
import com.trafficguard.backend.dto.OrderResponse;
import com.trafficguard.backend.mapper.OrderMapper;
import com.trafficguard.backend.model.Order;
import com.trafficguard.backend.repository.OrderRepository;
import com.trafficguard.backend.service.payment.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final IPaymentService paymentService;

    @Override
    @Transactional(noRollbackFor = RuntimeException.class)
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Sipariş akışı başlatıldı: {}", request.customerName());

        Order order = orderMapper.toEntity(request);

        Order savedOrder = orderRepository.saveAndFlush(order);
        log.debug("Sipariş PENDING statüsünde kaydedildi. ID: {}", savedOrder.getId());

        try {
            paymentService.processPayment(
                    request.customerName(),
                    savedOrder.getTotalPrice().doubleValue()
            );

            updateOrderStatus(savedOrder, "COMPLETED");

            log.info("Sipariş başarıyla tamamlandı. ID: {}", savedOrder.getId());
            return orderMapper.toResponse(savedOrder);

        } catch (RuntimeException ex) {
            log.error("Sipariş sürecinde hata oluştu! Telafi mekanizması devreye giriyor. ID: {}", savedOrder.getId());

            updateOrderStatus(savedOrder, "FAILED");
            throw ex;
        }
    }

    private void updateOrderStatus(Order order, String newStatus) {
        order.setStatus(newStatus);
        orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }
}