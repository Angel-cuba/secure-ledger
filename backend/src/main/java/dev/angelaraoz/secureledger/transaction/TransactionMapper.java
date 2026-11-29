package dev.angelaraoz.secureledger.transaction;

import java.time.Instant;

import org.springframework.stereotype.Component;

import dev.angelaraoz.secureledger.transaction.dto.TransactionRequest;
import dev.angelaraoz.secureledger.transaction.dto.TransactionResponse;
import dev.angelaraoz.secureledger.user.User;



@Component 
public class TransactionMapper {
    
    public Transaction toEntity(
        TransactionRequest request,
            User user,
                Instant createdAt
    ){
        return new Transaction(
            user,
            request.amount(),
            request.currency(),
            request.description(),
            request.counterpartyIban(),
            createdAt
        );
    }
    
    public TransactionResponse toResponse(Transaction transaction){
        return new TransactionResponse(
            transaction.getId(),
            transaction.getAmount(),
            transaction.getCurrency(),
            transaction.getDescription(),
            transaction.getCounterpartyIban(),
            transaction.getCreatedAt()
        );
    }
    
}
