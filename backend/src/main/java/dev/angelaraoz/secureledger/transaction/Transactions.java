package dev.angelaraoz.secureledger.transaction;

import java.math.BigDecimal;
import java.time.Instant;

import dev.angelaraoz.secureledger.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions")
public class Transactions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "user_id",
        nullable = false
    )
    private User user;

    @Column(
        name = "amount",
        nullable = false,
        precision = 19,
        scale = 4
    )
    private BigDecimal amount;

    @Column(
        name = "currency",
        nullable = false,
        length = 3
    )
    private String currency;

    @Column(
        name = "description",
        nullable = false,
        length = 500
    )
    private String description;

    @Column(
        name = "counterparty_iban",
        nullable = false,
        length = 34
    )
    private String counterpartyIban;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;

    protected Transactions() {
    }

    public Transactions(
        User user,
        BigDecimal amount,
        String currency,
        String description,
        String counterpartyIban,
        Instant createdAt
    ) {
        this.user = user;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.counterpartyIban = counterpartyIban;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getDescription() {
        return description;
    }

    public String getCounterpartyIban() {
        return counterpartyIban;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}