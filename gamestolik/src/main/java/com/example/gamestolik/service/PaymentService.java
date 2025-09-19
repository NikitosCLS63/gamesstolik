package com.example.gamestolik.service;

import com.example.gamestolik.model.PaymentModel;

import java.util.List;
import java.util.Optional;

public interface PaymentService {
    PaymentModel addPayment(PaymentModel payment);
    PaymentModel updatePayment(PaymentModel payment);
    List<PaymentModel> findAllPayments();
    Optional<PaymentModel> getPaymentById(Long id);
    void deletePayment(Long id);
}
