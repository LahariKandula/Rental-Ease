package com.rentease.payment.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentReminderScheduler {

    private final PaymentService paymentService;

    public PaymentReminderScheduler(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Scheduled(cron = "0 0 9 * * *")
    public void sendDuePaymentReminders() {
        paymentService.sendDuePaymentReminders();
    }
}
