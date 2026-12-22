package ru.skypro.homework.model;
import lombok.Data;
import ru.skypro.homework.dto.Role;

import javax.persistence.*;

@Data
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Integer id;

    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;
    private String image;
}
