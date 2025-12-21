package com.trafficguard.backend.service;

import com.trafficguard.backend.dto.OrderRequest;
import com.trafficguard.backend.dto.OrderResponse;

import java.util.List;

public interface IOrderService {
    OrderResponse createOrder(OrderRequest request);
    List<OrderResponse> getAllOrders();
}
