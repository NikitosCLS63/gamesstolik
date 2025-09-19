package com.example.gamestolik.repository;
import com.example.gamestolik.model.PaymentModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface PaymentRepository extends JpaRepository<PaymentModel, Long> {
}
