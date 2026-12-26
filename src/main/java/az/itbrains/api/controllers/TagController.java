package az.itbrains.api.controllers;

import az.itbrains.api.dtos.tag.*;
import az.itbrains.api.payloads.ApiResponse;
import az.itbrains.api.services.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {
    private final TagService service;
    public TagController(TagService service) { this.service = service; }

    @GetMapping
    public ApiResponse<?> getAll() { return ApiResponse.of(service.getAll()); }

    @PostMapping
    public ResponseEntity<ApiResponse<TagResponse>> create(@Valid @RequestBody TagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(service.create(request)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable UUID id) {
        service.delete(id);
        return ApiResponse.of("Teq uğurla silindi.");
    }
}
