package dev.angelaraoz.secureledger.transaction;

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
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/transactions")
public class TransactionController {
     private final TransactionService transactionService;   
     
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
     
     @GetMapping() 
     public ResponseEntity<Page<TransactionResponse>> getTransactions(
         @AuthenticationPrincipal Jwt jwt
     ){
         Long userId = Long.valueOf(jwt.getSubject());
         return ResponseEntity.ok(transactionService.getTransactions(userId, Pageable.unpaged()));
     }
}