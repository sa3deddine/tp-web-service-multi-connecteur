package ma.formations.multiconnector.dao;

import ma.formations.multiconnector.entities.BankAccountTransaction;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface TransactionRepository extends JpaRepository<BankAccountTransaction,Long> { List<BankAccountTransaction> findByBankAccount_RibOrderByCreatedAtAsc(String rib);
 boolean existsByUser_Id(Long id); }
