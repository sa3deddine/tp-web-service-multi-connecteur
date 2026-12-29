package ma.formations.multiconnector.entities;

import jakarta.persistence.*;
@Entity
@Table(name="CUSTOMER")
public class Customer extends User {
    @Column(nullable=false, unique=true) public String identityRef;
}
