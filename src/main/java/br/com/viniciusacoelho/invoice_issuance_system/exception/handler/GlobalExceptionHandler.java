package br.com.viniciusacoelho.invoice_issuance_system.exception.handler;

import br.com.viniciusacoelho.invoice_issuance_system.dto.response.ErrorResponseDTO;
import br.com.viniciusacoelho.invoice_issuance_system.exception.AlreadyExistsException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.BadRequestException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.InvalidCredentialsException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.InvoiceCannotBeIssuedException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.OperationAlreadyInProgressException;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneral(Exception e, WebRequest request) {
        return handle(e, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Object> handleNotFoundException(NotFoundException e, WebRequest request) {
        return handle(e, HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequestException(BadRequestException e, WebRequest request) {
        return handle(e, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<Object> handleAlreadyExistsException(AlreadyExistsException e, WebRequest request) {
        return handle(e, HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Object> handleInvalidCredentialsException(InvalidCredentialsException e, WebRequest request) {
        return handle(e, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(InvoiceCannotBeIssuedException.class)
    public ResponseEntity<Object> handleInvoiceCannotBeIssuedException(InvoiceCannotBeIssuedException e, WebRequest request) {
        return handle(e, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(OperationAlreadyInProgressException.class)
    public ResponseEntity<Object> handleOperationAlreadyInProgressException(OperationAlreadyInProgressException e, WebRequest request) {
        return handle(e, HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Object> handleFeignException(FeignException e, WebRequest request) {
        ErrorResponseDTO errors = errorResponseDTO("CEP inválido!", HttpStatus.BAD_REQUEST, request.getDescription(false).replace("uri=", ""));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    private ResponseEntity<Object> handle(Exception e, HttpStatus status, WebRequest request) {
        ErrorResponseDTO errors = errorResponseDTO(e.getMessage(), status, request.getDescription(false).replace("uri=", ""));
        return ResponseEntity.status(status).body(errors);
    }

    private ErrorResponseDTO errorResponseDTO(String message, HttpStatus status, String path) {
        return ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .statusCode(status.value())
                .httpStatus(status.name())
                .error(message)
                .path(path)
                .build();
    }

}
