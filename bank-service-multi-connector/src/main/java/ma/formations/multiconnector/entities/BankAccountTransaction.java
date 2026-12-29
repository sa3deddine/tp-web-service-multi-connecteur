package ma.formations.multiconnector.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="BANK_ACCOUNT_TRANSACTION")
public class BankAccountTransaction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false, precision=19, scale=2) public BigDecimal amount;
    public LocalDateTime createdAt;
    @Enumerated(EnumType.STRING) public TransactionType transactionType;
    @ManyToOne(optional=false) public BankAccount bankAccount;
    @ManyToOne(optional=false) public User user;
}
