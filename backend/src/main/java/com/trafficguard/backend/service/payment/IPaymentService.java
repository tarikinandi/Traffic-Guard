package com.trafficguard.backend.service.payment;


public interface IPaymentService {

    void processPayment(String customerName, double amount);
}
