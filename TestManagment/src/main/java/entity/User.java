package entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "users")

public class User extends BaseEntity<Long> {

    @Column(name = "first_name", nullable = false)
    @NotBlank(message = "first name can not be blank")
    @Pattern(regexp = "^[A-Za-z]+$", message = "first name must contain only alphabetic characters")
    private String firstName;

    @Column(name = "last_name", nullable = false)
    @NotBlank(message = "last name can not be blank")
    @Pattern(regexp = "^[A-Za-z]+$", message = "last name must contain only alphabetic characters")
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "email can not be blank")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$",
            message = "Invalid email format")
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "username can not be blank")
    @Pattern(regexp = "^[A-Za-z0-9]{5,10}$", message = "username must be 5 to 10 character or number")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "password can not be blank")
    @Pattern(regexp = "^[A-Za-z0-9]{5,10}$", message = "password must be 5 to 10 character or number")
    private String password;

}
