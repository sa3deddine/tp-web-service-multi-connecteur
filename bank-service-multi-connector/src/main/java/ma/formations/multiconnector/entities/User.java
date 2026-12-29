package ma.formations.multiconnector.entities;

import jakarta.persistence.*;
@Entity
@Table(name = "\"USER\"")
@Inheritance(strategy = InheritanceType.JOINED)
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable=false, unique=true) public String username;
    public String firstname;
    public String lastname;
}
