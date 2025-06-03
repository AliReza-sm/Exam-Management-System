package dto.UserDto;

import entity.Role;
import entity.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record UserRegistrationDto(
        @NotBlank(message = "first name can not be blank")
        @Pattern(regexp = "^[A-Za-z]+$", message = "first name must contain only alphabetic characters")
        String firstName,
        @NotBlank(message = "last name can not be blank")
        @Pattern(regexp = "^[A-Za-z]+$", message = "last name must contain only alphabetic characters")
        String lastName,
        @NotBlank(message = "email can not be blank")
        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$",
                message = "Invalid email format")
        String email,
        @NotNull(message = "role can not be null")
        Role role,
        @NotBlank(message = "username can not be blank")
        @Pattern(regexp = "^[A-Za-z0-9]{5,10}$", message = "password must be 5 to 10 character or number")
        String username,
        @NotBlank(message = "password can not be blank")
        @Pattern(regexp = "^[A-Za-z0-9]{5,10}$", message = "password must be 5 to 10 character or number")
        String password
) {
}
