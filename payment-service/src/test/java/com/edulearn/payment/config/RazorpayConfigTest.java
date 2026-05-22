package com.edulearn.payment.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class RazorpayConfigTest {

    @Test
    void razorpayClientBeanIsCreatedFromConfiguredKeys() throws Exception {
        RazorpayConfig config = new RazorpayConfig();
        ReflectionTestUtils.setField(config, "keyId", "rzp_test_key");
        ReflectionTestUtils.setField(config, "keySecret", "rzp_test_secret");

        var client = config.razorpayClient();

        assertThat(client).isNotNull();
        assertThat(client.orders).isNotNull();
    }
}
