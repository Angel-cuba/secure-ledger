package dev.angelaraoz.secureledger.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 422 - Request body validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
        MethodArgumentNotValidException exception
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
            .getFieldErrors()
            .forEach(error -> {

                String field = switch (error.getField()) {
                    case "currencyValid" -> "currency";
                    case "counterpartyIbanValid" -> "counterpartyIban";
                    default -> error.getField();
                };

                errors.putIfAbsent(
                    field,
                    error.getDefaultMessage()
                );
            });

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNPROCESSABLE_CONTENT,
            "One or more fields are invalid"
        );

        problem.setTitle("Validation failed");
        problem.setProperty("errors", errors);

        return problem;
    }

    // 400 - Invalid arguments
    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(
        BadRequestException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            exception.getMessage()
        );
    }

    // 400 - Invalid query parameter type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(
        MethodArgumentTypeMismatchException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Invalid value for parameter: " + exception.getName()
        );
    }

    // 400 - Malformed JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(
        HttpMessageNotReadableException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Malformed or invalid request body"
        );
    }

    // 401 - Invalid credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(
        BadCredentialsException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            "Invalid username or password"
        );
    }

    // 403 - Access denied within MVC
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(
        AccessDeniedException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            "Access denied"
        );
    }

    // 409 - Duplicate username
    @ExceptionHandler(DuplicateUsernameException.class)
    public ProblemDetail handleDuplicateUsername(
        DuplicateUsernameException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            exception.getMessage()
        );
    }

    // 500 - Unexpected errors
// Preserve framework errors and handle unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
        Exception exception
    ) {

        if (exception instanceof ErrorResponse errorResponse) {

            return ResponseEntity
                .status(errorResponse.getStatusCode())
                .headers(errorResponse.getHeaders())
                .body(errorResponse.getBody());
        }

        log.error("Unexpected server error", exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected server error occurred"
        );

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(problem);
    }
}