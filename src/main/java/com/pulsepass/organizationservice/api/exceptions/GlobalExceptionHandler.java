package com.pulsepass.organizationservice.api.exceptions;

import com.pulsepass.organizationservice.domain.exceptions.AccessRevocationException;
import com.pulsepass.organizationservice.domain.exceptions.DomainException;
import com.pulsepass.organizationservice.domain.exceptions.InvalidOrganizationRejectionReasonException;
import com.pulsepass.organizationservice.domain.exceptions.MissingSelectedAgentKeyException;
import com.pulsepass.organizationservice.domain.exceptions.NotificationEventPublicationException;
import com.pulsepass.organizationservice.domain.exceptions.OrganizationAlreadyExistsException;
import com.pulsepass.organizationservice.domain.exceptions.OrganizationNotFoundException;
import com.pulsepass.organizationservice.domain.exceptions.OrganizationStatusNotAllowedException;
import com.pulsepass.organizationservice.domain.exceptions.OwnerRetrievalException;
import com.pulsepass.organizationservice.domain.exceptions.PaymentAccountCreationException;
import com.pulsepass.organizationservice.domain.exceptions.PersonRetrievalException;
import com.pulsepass.organizationservice.domain.exceptions.UnauthorizedInternalRequestException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final Map<Class<? extends DomainException>, HttpStatus> STATUS_MAP = Map.ofEntries(
            Map.entry(OrganizationAlreadyExistsException.class, HttpStatus.CONFLICT),
            Map.entry(OrganizationNotFoundException.class, HttpStatus.NOT_FOUND),
            Map.entry(OrganizationStatusNotAllowedException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(InvalidOrganizationRejectionReasonException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(PaymentAccountCreationException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(PersonRetrievalException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(AccessRevocationException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(OwnerRetrievalException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(NotificationEventPublicationException.class, HttpStatus.UNPROCESSABLE_CONTENT),
            Map.entry(UnauthorizedInternalRequestException.class, HttpStatus.UNAUTHORIZED),
            Map.entry(MissingSelectedAgentKeyException.class, HttpStatus.UNAUTHORIZED)
    );

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status,
            String messageKey,
            String code,
            List<ExtraFieldErrorResponse> extraFields
    ) {
        String message = messageSource.getMessage(messageKey, null, LocaleContextHolder.getLocale());
        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(status.getReasonPhrase(), message, code, extraFields));
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomain(DomainException ex) {
        logger.warn(
                "GlobalExceptionHandler.handleDomain - Domain exception {}",
                Map.of("code", ex.getCode(), "message", ex.getMessage())
        );
        HttpStatus status = STATUS_MAP.getOrDefault(ex.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
        return build(status, ex.getMessageKey(), ex.getCode(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(MethodArgumentNotValidException ex) {
        List<ExtraFieldErrorResponse> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(ExtraFieldErrorResponse::fromFieldError)
                .toList();
        List<ExtraFieldErrorResponse> extraFields = fieldErrors.isEmpty()
                ? List.of(new ExtraFieldErrorResponse("body", "INVALID_FORMAT"))
                : fieldErrors;
        logger.warn(
                "GlobalExceptionHandler.handleInvalidRequest - Invalid request fields {}",
                Map.of("extra_fields", extraFields)
        );
        return build(HttpStatus.BAD_REQUEST, "error.bad_request", "GEN00400", extraFields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableRequest(HttpMessageNotReadableException ex) {
        List<ExtraFieldErrorResponse> extraFields = List.of(new ExtraFieldErrorResponse("body", "INVALID_FORMAT"));
        logger.warn(
                "GlobalExceptionHandler.handleUnreadableRequest - Request body could not be read {}",
                Map.of("extra_fields", extraFields)
        );
        return build(HttpStatus.BAD_REQUEST, "error.bad_request", "GEN00400", extraFields);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameter(MethodArgumentTypeMismatchException ex) {
        List<ExtraFieldErrorResponse> extraFields = List.of(
                new ExtraFieldErrorResponse(ex.getName(), "INVALID_FORMAT")
        );
        logger.warn(
                "GlobalExceptionHandler.handleInvalidParameter - Request parameter has an invalid format {}",
                Map.of("extra_fields", extraFields)
        );
        return build(HttpStatus.BAD_REQUEST, "error.bad_request", "GEN00400", extraFields);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameterValue(HandlerMethodValidationException ex) {
        List<ExtraFieldErrorResponse> extraFields = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> ExtraFieldErrorResponse.fromParameterError(
                                result.getMethodParameter().getParameterAnnotation(RequestParam.class).name(),
                                error)))
                .toList();
        logger.warn(
                "GlobalExceptionHandler.handleInvalidParameterValue - Request parameter has an invalid value {}",
                Map.of("extra_fields", extraFields)
        );
        return build(HttpStatus.BAD_REQUEST, "error.bad_request", "GEN00400", extraFields);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException ex) {
        List<ExtraFieldErrorResponse> extraFields = List.of(
                new ExtraFieldErrorResponse(ex.getHeaderName(), "REQUIRED")
        );
        logger.warn(
                "GlobalExceptionHandler.handleMissingHeader - Required header is missing {}",
                Map.of("extra_fields", extraFields)
        );
        return build(HttpStatus.BAD_REQUEST, "error.bad_request", "GEN00400", extraFields);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoResourceFoundException ex) {
        logger.warn(
                "GlobalExceptionHandler.handleNotFound - Resource not found {}",
                Map.of("path", ex.getResourcePath())
        );
        return build(HttpStatus.NOT_FOUND, "error.not_found", "GEN00404", List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex
    ) {
        logger.warn(
                "GlobalExceptionHandler.handleMethodNotAllowed - Method not allowed {}",
                Map.of("method", ex.getMethod())
        );
        return build(HttpStatus.METHOD_NOT_ALLOWED, "error.method_not_allowed", "GEN00405", List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex
    ) {
        logger.warn(
                "GlobalExceptionHandler.handleUnsupportedMediaType - Unsupported media type {}",
                Map.of("content_type", String.valueOf(ex.getContentType()))
        );
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "error.unsupported_media_type", "GEN00415", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        logger.error("GlobalExceptionHandler.handleGeneric - Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "error.internal", "GEN00500", List.of());
    }
}
