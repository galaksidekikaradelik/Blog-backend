package az.itbrains.api.payloads;

public record ApiResponse<T>(boolean success, T data, Object meta) {
    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(true, data, null);
    }
    public static <T> ApiResponse<T> page(T data, Object meta) {
        return new ApiResponse<>(true, data, meta);
    }
}
