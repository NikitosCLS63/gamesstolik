package com.example.gamestolik.controller;

import com.example.gamestolik.model.PaymentModel;
import com.example.gamestolik.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public String getAllPayments(Model model) {
        List<PaymentModel> payments = paymentService.findAllPayments();
        model.addAttribute("payments", payments);
        return "payments";
    }

    @PostMapping("/add")
    public String addPayment(@ModelAttribute PaymentModel payment) {
        paymentService.addPayment(payment);
        return "redirect:/payments";
    }

    @PostMapping("/update/{id}")
    public String updatePayment(@PathVariable Long id, @ModelAttribute PaymentModel payment) {
        payment.setId(id);
        paymentService.updatePayment(payment);
        return "redirect:/payments";
    }

    @GetMapping("/delete/{id}")
    public String deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return "redirect:/payments";
    }
}