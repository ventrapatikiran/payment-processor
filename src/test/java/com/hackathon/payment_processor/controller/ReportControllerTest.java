package com.hackathon.payment_processor.controller;

import com.hackathon.payment_processor.responseDTO.PaymentSummaryResponse;
import com.hackathon.payment_processor.service.PaymentReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentReportService paymentReportService;

    @Test
    void getSummary_shouldReturnSummaryPayload() throws Exception {
        when(paymentReportService.getSummary()).thenReturn(new PaymentSummaryResponse(
                Map.of("PROCESSED", 2L, "HELD", 1L),
                new BigDecimal("123.45"),
                Instant.parse("2026-05-01T00:00:00Z"),
                Instant.parse("2026-05-09T23:59:59Z")
        ));

        mockMvc.perform(get("/report/summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statusCounts.PROCESSED").value(2))
                .andExpect(jsonPath("$.statusCounts.HELD").value(1))
                .andExpect(jsonPath("$.totalAmountProcessed").value(123.45))
                .andExpect(jsonPath("$.startDate").value("2026-05-01T00:00:00Z"))
                .andExpect(jsonPath("$.endDate").value("2026-05-09T23:59:59Z"));
    }
}

