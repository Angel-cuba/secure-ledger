package dev.angelaraoz.secureledger.transaction;

import java.time.Instant;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.angelaraoz.secureledger.transaction.dto.TransactionRequest;
import dev.angelaraoz.secureledger.transaction.dto.TransactionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;

import dev.angelaraoz.secureledger.exception.BadRequestException;
import dev.angelaraoz.secureledger.transaction.dto.PageResponse;

@RestController 
@RequestMapping ("/api/v1/transactions")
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
     ){
         this.transactionService = transactionService;
     }
     
     @PostMapping 
     public ResponseEntity<TransactionResponse> createTransaction(
         @Valid @RequestBody TransactionRequest request,
         @AuthenticationPrincipal Jwt jwt
     ){
         Long userId = Long.valueOf(jwt.getSubject());
         TransactionResponse response = transactionService.createTransaction(
             userId,
             request
         );
         
         return ResponseEntity.status(HttpStatus.CREATED).body(response);
     }
    
    @GetMapping
    public ResponseEntity<PageResponse<TransactionResponse>> getTransactions(
        @AuthenticationPrincipal Jwt jwt,
        HttpServletRequest request,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt,desc") String sort,
        @RequestParam(required = false) Instant startDate,
        @RequestParam(required = false) Instant endDate
    ) {
        
        validateQueryParameters(request);

        if (page < 0 || size < 1 || size > 50
            || (long) page * size > Integer.MAX_VALUE) {

            throw new BadRequestException(
                "Invalid pagination parameters"
            );
        }

        boolean hasDateFilter = startDate != null || endDate != null;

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