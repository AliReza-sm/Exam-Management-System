package dto.UserDto;

import entity.Role;
import entity.UserStatus;
import lombok.Builder;

@Builder
public record UserResponseDto(
        Long id,
        String firstName,
        String lastName,
        UserStatus status,
        String email,
        Role role,
        String username,
        String password,
        String code
) {
    @Override
    public String toString() {
        return "UserResponseDto{" +
               "id=" + id +
               ", firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", status=" + status +
               ", email='" + email + '\'' +
               ", role=" + role +
               ", username='" + username + '\'' +
               ", password='" + password + '\'' +
               ", code='" + code + '\'' +
               '}';
    }
}
