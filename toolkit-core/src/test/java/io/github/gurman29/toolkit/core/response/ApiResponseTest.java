package io.github.gurman29.toolkit.core.response;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ApiResponseTest {
    @Test void successFactoryBuildsSuccessfulEnvelope() {
        var response = ApiResponse.success("ok", "value");
        assertTrue(response.success());
        assertEquals("ok", response.message());
        assertEquals("value", response.data());
        assertNotNull(response.timestamp());
    }
}