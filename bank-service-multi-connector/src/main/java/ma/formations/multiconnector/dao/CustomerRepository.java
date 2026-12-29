package ma.formations.multiconnector.dao;

import ma.formations.multiconnector.entities.Customer;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface CustomerRepository extends JpaRepository<Customer,Long> { Optional<Customer> findByIdentityRef(String identityRef); }
