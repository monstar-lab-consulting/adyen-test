package com.example.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
class OnlinePaymentsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    public static void onceExecutedBeforeAll() {
        System.setProperty("ADYEN_API_KEY", "testKey");
        System.setProperty("ADYEN_MERCHANT_ACCOUNT", "testAccount");
        System.setProperty("ADYEN_CLIENT_KEY", "testKey");
        System.setProperty("ADYEN_HMAC_KEY", "testHmac");
    }

    @AfterAll
    public static void onceExecutedAfterAll() {
        System.clearProperty("ADYEN_API_KEY");
        System.clearProperty("ADYEN_MERCHANT_ACCOUNT");
        System.clearProperty("ADYEN_CLIENT_KEY");
        System.clearProperty("ADYEN_HMAC_KEY");
    }

    @Test
    void testPaymentMethodsEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/paymentMethods")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.paymentMethods").isArray());
    }

    @Test
    void testPaymentsEndpoint() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "paymentMethod", Map.of("type", "scheme"),
                "amount", Map.of("value", 1000, "currency", "EUR")
        ));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/payments")
                        .header("host", "localhost:8080")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.resultCode").exists());
    }

    @Test
    void testPaymentsDetailsEndpoint() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "details", Map.of("payload", "mockPayload")
        ));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/payments/details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.resultCode").exists());
    }

    @Test
    void testHandleShopperRedirectEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/handleShopperRedirect")
                        .param("redirectResult", "mockRedirectResult"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
    }

    @Test
    void testWebhooksEndpoint() throws Exception {
        String webhookBody = objectMapper.writeValueAsString(Map.of(
                "notificationItems", new Object[]{
                        Map.of(
                                "NotificationRequestItem", Map.of(
                                        "eventCode", "AUTHORISATION",
                                        "success", "true",
                                        "pspReference", "test_psp_reference",
                                        "merchantAccountCode", "testAccount"
                                )
                        )
                }
        ));

        mockMvc.perform(MockMvcRequestBuilders.post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookBody))
                .andExpect(MockMvcResultMatchers.status().isAccepted());
    }
}