package dev.angelaraoz.secureledger.transaction;

import java.time.Instant;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.angelaraoz.secureledger.exception.BadRequestException;
import dev.angelaraoz.secureledger.transaction.dto.PageResponse;
import dev.angelaraoz.secureledger.transaction.dto.TransactionRequest;
import dev.angelaraoz.secureledger.transaction.dto.TransactionResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(
    name = "Transactions",
    description = "Authenticated financial transaction management"
)
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    private static final Set<String> ALLOWED_QUERY_PARAMETERS = Set.of(
        "page",
        "size",
        "sort",
        "startDate",
        "endDate"
    );

    public TransactionController(
        TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @Operation(
        summary = "Create a transaction",
        description = """
            Records a financial transaction for the authenticated user.
            Transaction ownership is determined from the JWT.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Transaction successfully created",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    implementation = TransactionResponse.class
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Malformed or invalid request",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid authentication token",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "422",
            description = "Transaction validation failed",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Unexpected server error",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        )
    })
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
        @Valid @RequestBody TransactionRequest request,
        @Parameter(hidden = true)
        @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.valueOf(jwt.getSubject());

        TransactionResponse response =
            transactionService.createTransaction(
                userId,
                request
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @Operation(
        summary = "Retrieve transactions",
        description = """
            Returns a paginated list of transactions belonging to
            the authenticated user.

            Supports sorting by creation date or amount and optional
            date range filtering.

            Unsupported and duplicate query parameters are rejected.
            Both dates must be provided when filtering by date range.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Transactions successfully retrieved",
            useReturnTypeSchema = true
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid query parameters",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid authentication token",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Unexpected server error",
            content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )
        )
    })
    @GetMapping(produces = "application/json")
    public ResponseEntity<PageResponse<TransactionResponse>> getTransactions(

        @Parameter(hidden = true)
        @AuthenticationPrincipal Jwt jwt,

        @Parameter(hidden = true)
        HttpServletRequest request,

        @Parameter(
            description = "Zero-based page index",
            example = "0",
            schema = @Schema(
                type = "integer",
                format = "int32",
                minimum = "0",
                defaultValue = "0")
        )
        @RequestParam(defaultValue = "0") int page,

        @Parameter(
            description = "Number of transactions per page",
            example = "10",
            schema = @Schema(
                type = "integer",
                format = "int32",
                minimum = "1",
                maximum = "50",
                defaultValue = "10"
            )
        )
        @RequestParam(defaultValue = "10") int size,

        @Parameter(
            description = """
                Sorting format: field,direction.
                Supported fields: createdAt, amount.
                Supported directions: asc, desc.
                """,
            example = "createdAt,desc"
        )
        @RequestParam(defaultValue = "createdAt,desc") String sort,

        @Parameter(
            description = "Inclusive start date in UTC. Requires endDate.",
            example = "2026-11-01T00:00:00Z"
        )
        @RequestParam(required = false) Instant startDate,

        @Parameter(
            description = "Exclusive end date in UTC. Requires startDate.",
            example = "2026-12-01T00:00:00Z"
        )
        @RequestParam(required = false) Instant endDate

    ) {

        validateQueryParameters(request);

        if (page < 0 || size < 1 || size > 50
            || (long) page * size > Integer.MAX_VALUE) {

            throw new BadRequestException(
                "Invalid pagination parameters"
            );
        }

        boolean hasDateFilter =
            startDate != null || endDate != null;

        if (hasDateFilter && (
            startDate == null
            || endDate == null
            || !startDate.isBefore(endDate)
        )) {

            throw new BadRequestException(
                "Provide a valid startDate and endDate"
            );
        }

        Long userId = Long.valueOf(jwt.getSubject());

        Pageable pageable = PageRequest.of(
            page,
            size,
            buildSort(sort)
        );

        Page<TransactionResponse> transactions = hasDateFilter
            ? transactionService.getTransactionsByDateRange(
                userId,
                startDate,
                endDate,
                pageable
            )
            : transactionService.getTransactions(
                userId,
                pageable
            );

        return ResponseEntity.ok(
            PageResponse.from(transactions)
        );
    }

    private Sort buildSort(String sort) {

        String[] parts = sort.split(",", -1);

        if (parts.length != 2) {
            throw new BadRequestException(
                "Sort must follow the format field,direction"
            );
        }

        String field = parts[0];
        String direction = parts[1];

        if (!field.equals("createdAt") && !field.equals("amount")) {
            throw new BadRequestException(
                "Unsupported sorting field"
            );
        }

        if (!direction.equalsIgnoreCase("asc")
            && !direction.equalsIgnoreCase("desc")) {

            throw new BadRequestException(
                "Unsupported sorting direction"
            );
        }

        Sort.Direction sortDirection =
            Sort.Direction.fromString(direction);

        return Sort.by(sortDirection, field)
            .and(Sort.by(sortDirection, "id"));
    }

    private void validateQueryParameters(HttpServletRequest request) {

        request.getParameterMap().forEach((name, values) -> {

            if (!ALLOWED_QUERY_PARAMETERS.contains(name)) {
                throw new BadRequestException(
                    "Unsupported query parameter"
                );
            }

            if (values.length != 1) {
                throw new BadRequestException(
                    "Duplicate query parameters are not allowed"
                );
            }
        });
    }
}