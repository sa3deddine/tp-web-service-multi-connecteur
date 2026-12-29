package ma.formations.multiconnector.dao;

import ma.formations.multiconnector.entities.BankAccount;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface BankAccountRepository extends JpaRepository<BankAccount,Long> { Optional<BankAccount> findByRib(String rib);
 boolean existsByCustomer_Id(Long id);
 @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE) @Query("select a from BankAccount a where a.rib = :rib") Optional<BankAccount> lockByRib(@Param("rib") String rib); }
