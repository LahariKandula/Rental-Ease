package com.rentease.payment.service;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PaymentReminderSchedulerTest {

    @Test
    void shouldDelegateDuePaymentRemindersToPaymentService() {
        PaymentService paymentService = mock(PaymentService.class);
        PaymentReminderScheduler scheduler = new PaymentReminderScheduler(paymentService);

        scheduler.sendDuePaymentReminders();

        verify(paymentService).sendDuePaymentReminders();
    }
}
