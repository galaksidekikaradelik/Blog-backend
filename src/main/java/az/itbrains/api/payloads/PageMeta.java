package az.itbrains.api.payloads;

public record PageMeta(int page, int limit, long totalItems, int totalPages) {}
