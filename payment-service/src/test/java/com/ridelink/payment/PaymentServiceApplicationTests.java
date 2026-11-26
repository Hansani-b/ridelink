package com.ridelink.payment;

import com.ridelink.payment.dto.PaymentRequest;
import com.ridelink.payment.model.Payment;
import com.ridelink.payment.repository.PaymentRepository;
import com.ridelink.payment.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class PaymentServiceTest {

    @Autowired PaymentService service;
    @MockBean PaymentRepository repo;

    @Test
    void success_whenAmountNormal() {
        PaymentRequest r = new PaymentRequest();
        r.setRideId("r1"); r.setPassengerId("p1"); r.setAmount(250);
        var res = service.process(r);
        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void failure_whenSimulateFlag() {
        PaymentRequest r = new PaymentRequest();
        r.setRideId("r1"); r.setPassengerId("p1"); r.setAmount(250);
        r.setSimulateFailure(true);
        var res = service.process(r);
        assertThat(res.isSuccess()).isFalse();
        assertThat(res.getStatus()).isEqualTo("FAILED");
    }

    @Test
    void invalidAmount_throws() {
        PaymentRequest r = new PaymentRequest();
        r.setAmount(0);
        assertThatThrownBy(() -> service.process(r))
            .isInstanceOf(IllegalArgumentException.class);
    }
}