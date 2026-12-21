package io.github.gurman29.toolkit.sample;
import io.github.gurman29.toolkit.core.exception.ResourceNotFoundException;
import io.github.gurman29.toolkit.core.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/demo")
public class DemoController {
    @GetMapping
    public ApiResponse<Map<String, String>> getDemo() {
        return ApiResponse.success("Toolkit is running", Map.of("name", "Spring Boot Developer Toolkit"));
    }
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getById(@PathVariable long id) {
        if (id != 101) throw new ResourceNotFoundException("Demo resource " + id + " was not found");
        return ApiResponse.success("Resource fetched successfully", Map.of("id", id, "name", "Sample resource"));
    }
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> create(@Valid @RequestBody CreateDemoRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Resource accepted", Map.of("name", request.name())));
    }
    public record CreateDemoRequest(@NotBlank(message = "Name must not be blank") String name) { }
}