package com.dataflare.platform.error;

import com.dataflare.audit.application.AuditQueryValidationException;
import com.dataflare.catalog.application.CatalogItemAlreadyExistsException;
import com.dataflare.catalog.application.CatalogItemInactiveException;
import com.dataflare.catalog.application.CatalogItemNotFoundException;
import com.dataflare.event.application.AttachmentNotFoundException;
import com.dataflare.event.application.AttachmentStorageException;
import com.dataflare.event.application.AttachmentValidationException;
import com.dataflare.event.application.EventNotFoundException;
import com.dataflare.event.application.EventReferenceMismatchException;
import com.dataflare.event.application.EventStateConflictException;
import com.dataflare.identity.application.InvalidCredentialsException;
import com.dataflare.identity.application.InvalidRefreshTokenException;
import com.dataflare.identity.application.SelfAdministrationConflictException;
import com.dataflare.identity.application.UserAlreadyExistsException;
import com.dataflare.identity.application.UserInactiveException;
import com.dataflare.identity.application.UserNotFoundException;
import com.dataflare.reporting.application.ReportingQueryValidationException;
import com.dataflare.workflow.application.WorkflowAuthorizationException;
import com.dataflare.workflow.application.WorkflowNotFoundException;
import com.dataflare.workflow.application.WorkflowStateConflictException;
import com.dataflare.workflow.application.WorkflowValidationException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(this::formatFieldError)
            .toList();

        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed.", details);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiErrorResponse> handleMissingRequestParameter(MissingServletRequestParameterException exception) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "VALIDATION_ERROR",
            "Request validation failed.",
            List.of(exception.getParameterName() + ": parameter is required")
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiErrorResponse> handleArgumentTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "VALIDATION_ERROR",
            "Request validation failed.",
            List.of(exception.getName() + ": invalid value")
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiErrorResponse> handleMalformedRequest(HttpMessageNotReadableException exception) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "MALFORMED_REQUEST",
            "Request body could not be parsed.",
            List.of()
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        List<String> details = exception.getConstraintViolations()
            .stream()
            .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
            .collect(Collectors.toList());

        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed.", details);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", exception.getMessage(), List.of());
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    ResponseEntity<ApiErrorResponse> handleInvalidRefreshToken(InvalidRefreshTokenException exception) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", exception.getMessage(), List.of());
    }

    @ExceptionHandler(UserInactiveException.class)
    ResponseEntity<ApiErrorResponse> handleUserInactive(UserInactiveException exception) {
        return buildResponse(HttpStatus.FORBIDDEN, "USER_INACTIVE", exception.getMessage(), List.of());
    }

    @ExceptionHandler(CatalogItemAlreadyExistsException.class)
    ResponseEntity<ApiErrorResponse> handleCatalogItemAlreadyExists(CatalogItemAlreadyExistsException exception) {
        return buildResponse(HttpStatus.CONFLICT, "CATALOG_ITEM_ALREADY_EXISTS", exception.getMessage(), List.of());
    }

    @ExceptionHandler(CatalogItemNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleCatalogItemNotFound(CatalogItemNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "CATALOG_ITEM_NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(CatalogItemInactiveException.class)
    ResponseEntity<ApiErrorResponse> handleCatalogItemInactive(CatalogItemInactiveException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "CATALOG_ITEM_INACTIVE", exception.getMessage(), List.of());
    }

    @ExceptionHandler(EventNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleEventNotFound(EventNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "EVENT_NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(EventReferenceMismatchException.class)
    ResponseEntity<ApiErrorResponse> handleEventReferenceMismatch(EventReferenceMismatchException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "EVENT_REFERENCE_MISMATCH", exception.getMessage(), List.of());
    }

    @ExceptionHandler(EventStateConflictException.class)
    ResponseEntity<ApiErrorResponse> handleEventStateConflict(EventStateConflictException exception) {
        return buildResponse(HttpStatus.CONFLICT, "EVENT_STATE_CONFLICT", exception.getMessage(), List.of());
    }

    @ExceptionHandler(AttachmentNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleAttachmentNotFound(AttachmentNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "ATTACHMENT_NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(AttachmentValidationException.class)
    ResponseEntity<ApiErrorResponse> handleAttachmentValidation(AttachmentValidationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "ATTACHMENT_VALIDATION_ERROR", exception.getMessage(), List.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ApiErrorResponse> handleAttachmentTooLarge(MaxUploadSizeExceededException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "ATTACHMENT_VALIDATION_ERROR", "Attachment size exceeds the maximum allowed limit.", List.of());
    }

    @ExceptionHandler(AttachmentStorageException.class)
    ResponseEntity<ApiErrorResponse> handleAttachmentStorage(AttachmentStorageException exception) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "ATTACHMENT_STORAGE_ERROR", exception.getMessage(), List.of());
    }

    @ExceptionHandler(WorkflowNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleWorkflowNotFound(WorkflowNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "WORKFLOW_NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(WorkflowStateConflictException.class)
    ResponseEntity<ApiErrorResponse> handleWorkflowStateConflict(WorkflowStateConflictException exception) {
        return buildResponse(HttpStatus.CONFLICT, "WORKFLOW_STATE_CONFLICT", exception.getMessage(), List.of());
    }

    @ExceptionHandler(WorkflowAuthorizationException.class)
    ResponseEntity<ApiErrorResponse> handleWorkflowAuthorization(WorkflowAuthorizationException exception) {
        return buildResponse(HttpStatus.FORBIDDEN, "WORKFLOW_ACCESS_DENIED", exception.getMessage(), List.of());
    }

    @ExceptionHandler(WorkflowValidationException.class)
    ResponseEntity<ApiErrorResponse> handleWorkflowValidation(WorkflowValidationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "WORKFLOW_VALIDATION_ERROR", exception.getMessage(), List.of());
    }

    @ExceptionHandler(AuditQueryValidationException.class)
    ResponseEntity<ApiErrorResponse> handleAuditQueryValidation(AuditQueryValidationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "AUDIT_QUERY_VALIDATION_ERROR", exception.getMessage(), List.of());
    }

    @ExceptionHandler(ReportingQueryValidationException.class)
    ResponseEntity<ApiErrorResponse> handleReportingQueryValidation(ReportingQueryValidationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "REPORT_QUERY_VALIDATION_ERROR", exception.getMessage(), List.of());
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    ResponseEntity<ApiErrorResponse> handleAccessDenied(Exception exception) {
        return buildResponse(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "You do not have permission to access this resource.", List.of());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    ResponseEntity<ApiErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException exception) {
        return buildResponse(HttpStatus.CONFLICT, "USER_ALREADY_EXISTS", exception.getMessage(), List.of());
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleUserNotFound(UserNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(SelfAdministrationConflictException.class)
    ResponseEntity<ApiErrorResponse> handleSelfAdministrationConflict(SelfAdministrationConflictException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "SELF_ADMINISTRATION_CONFLICT", exception.getMessage(), List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleUnhandledException(Exception exception) {
		LOGGER.error("Unhandled exception reached global handler", exception);
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "INTERNAL_ERROR",
            "An unexpected error occurred.",
            List.of()
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String code, String message, List<String> details) {
        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            code,
            message,
            details
        );

        return ResponseEntity.status(status).body(body);
    }

    private String formatFieldError(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }
}