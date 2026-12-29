package ma.formations.multiconnector.dao;

import ma.formations.multiconnector.entities.User;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface UserRepository extends JpaRepository<User,Long> { Optional<User> findByUsername(String username); }
