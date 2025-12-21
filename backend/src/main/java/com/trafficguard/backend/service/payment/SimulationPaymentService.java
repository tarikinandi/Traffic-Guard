package com.trafficguard.backend.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@Slf4j
public class SimulationPaymentService implements IPaymentService{

    private Random random = new Random();


    @Override
    public void processPayment(String customerName, double amount) {
        log.info("Ödeme işlemi başlatılıyor. Müşteri: {} , Tutar: {} TL" , customerName , amount);

        if (random.nextInt(100) < 30) {
            log.error("Ödeme ağ geçidi zaman aşımına uğradı. Müşteri: {}" , customerName);
            throw new RuntimeException("Payment Gateway Timeout (Simulation Error)");
        }

        log.info("Ödeme başarıyla alındı.");
    }
}
