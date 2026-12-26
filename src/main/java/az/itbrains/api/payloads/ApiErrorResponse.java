package az.itbrains.api.payloads;

import java.util.List;

public record ApiErrorResponse(boolean success, ErrorBody error) {
    public record ErrorBody(String code, String message, List<ErrorDetail> details) {}
    public record ErrorDetail(String field, String issue) {}
}
