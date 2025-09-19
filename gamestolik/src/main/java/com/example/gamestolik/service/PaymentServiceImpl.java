package com.example.gamestolik.service;

import com.example.gamestolik.model.PaymentModel;
import com.example.gamestolik.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Autowired
    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public PaymentModel addPayment(PaymentModel payment) {
        return paymentRepository.save(payment);
    }

    @Override
    public PaymentModel updatePayment(PaymentModel payment) {
        PaymentModel existing = paymentRepository.findById(payment.getId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        existing.setAmount(payment.getAmount());
        existing.setMethod(payment.getMethod());
        existing.setStatus(payment.getStatus());
        existing.setOrder(payment.getOrder());
        return paymentRepository.save(existing);
    }

    @Override
    public List<PaymentModel> findAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public Optional<PaymentModel> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    @Override
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }
}
