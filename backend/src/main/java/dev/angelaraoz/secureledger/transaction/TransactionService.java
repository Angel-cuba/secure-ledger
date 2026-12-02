package dev.angelaraoz.secureledger.transaction;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.angelaraoz.secureledger.exception.BadRequestException;
import dev.angelaraoz.secureledger.transaction.dto.TransactionRequest;
import dev.angelaraoz.secureledger.transaction.dto.TransactionResponse;
import dev.angelaraoz.secureledger.user.User;
import dev.angelaraoz.secureledger.user.UserRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    public TransactionService(
        TransactionRepository transactionRepository,
        UserRepository userRepository,
        TransactionMapper transactionMapper
    ) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional
    public TransactionResponse createTransaction(
        Long userId,
        TransactionRequest request
    ) {
        User user = findUser(userId);

        Transaction transaction = transactionMapper.toEntity(
            request,
            user,
            Instant.now().truncatedTo(ChronoUnit.MICROS)
        );

        Transaction savedTransaction =
            transactionRepository.save(transaction);

        return transactionMapper.toResponse(savedTransaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(
        Long userId,
        Pageable pageable
    ) {
        User user = findUser(userId);

        return transactionRepository
            .findByUserId(user.getId(), pageable)
            .map(transactionMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionsByDateRange(
        Long userId,
        Instant startDate,
        Instant endDate,
        Pageable pageable
    ) {
        if (!startDate.isBefore(endDate)) {
            throw new BadRequestException(
                "Start date must be before end date"
            );
        }

        User user = findUser(userId);

        return transactionRepository
            .findByUserIdAndDateRange(
                user.getId(),
                startDate,
                endDate,
                pageable
            )
            .map(transactionMapper::toResponse);
    }

    private User findUser(Long userId) {
        return userRepository.findUserById(userId)
            .orElseThrow(() ->
                new IllegalStateException("Authenticated user not found")
            );
    }
}