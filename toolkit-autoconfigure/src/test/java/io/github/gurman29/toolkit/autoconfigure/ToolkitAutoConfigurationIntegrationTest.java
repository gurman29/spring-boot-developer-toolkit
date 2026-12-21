package io.github.gurman29.toolkit.autoconfigure;

import io.github.gurman29.toolkit.core.exception.BadRequestException;
import io.github.gurman29.toolkit.core.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ToolkitAutoConfigurationIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
class ToolkitAutoConfigurationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void autoConfiguresNotFoundHandlerAndReturnsCorrelationId() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Widget was not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY), "MDC must be cleared after the request");
    }

    @Test
    void handlesBadRequestException() throws Exception {
        mockMvc.perform(get("/test/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid widget request"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returnsFieldErrorsForInvalidRequestBody() throws Exception {
        mockMvc.perform(post("/test/widgets")
                        .contentType("application/json")
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").value("Name must not be blank"));
    }

    @Test
    void echoesAValidIncomingCorrelationId() throws Exception {
        mockMvc.perform(get("/test/context")
                        .header(CorrelationIdFilter.HEADER_NAME, "client-request_123.abc"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "client-request_123.abc"))
                .andExpect(content().string("client-request_123.abc"));
    }

    @Test
    void restoresAnExistingMdcValueAfterTheRequest() throws Exception {
        MDC.put(CorrelationIdFilter.MDC_KEY, "outer-request");
        try {
            mockMvc.perform(get("/test/context")
                            .header(CorrelationIdFilter.HEADER_NAME, "inner-request"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("inner-request"));
            org.junit.jupiter.api.Assertions.assertEquals("outer-request", MDC.get(CorrelationIdFilter.MDC_KEY));
        } finally {
            MDC.remove(CorrelationIdFilter.MDC_KEY);
        }
    }

    @Test
    void generatesAnIdWhenIncomingHeaderIsInvalid() throws Exception {
        mockMvc.perform(get("/test/context")
                        .header(CorrelationIdFilter.HEADER_NAME, "not a safe id"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(content().string(org.hamcrest.Matchers.matchesPattern("[0-9a-fA-F-]{36}")));
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(TestController.class)
    static class TestApplication { }

    @RestController
    static class TestController {
        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Widget was not found");
        }

        @GetMapping("/test/bad-request")
        void badRequest() {
            throw new BadRequestException("Invalid widget request");
        }

        @PostMapping("/test/widgets")
        ResponseEntity<Void> create(@Valid @RequestBody CreateWidgetRequest request) {
            return ResponseEntity.noContent().build();
        }

        @GetMapping("/test/context")
        String context() {
            return MDC.get(CorrelationIdFilter.MDC_KEY);
        }

        record CreateWidgetRequest(@NotBlank(message = "Name must not be blank") String name) { }
    }
}
