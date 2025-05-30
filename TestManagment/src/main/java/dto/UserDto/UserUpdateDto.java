package dto.UserDto;

import entity.Role;
import entity.UserStatus;
import lombok.Builder;

@Builder
public record UserUpdateDto(
        String firstName,
        String lastName,
        String email,
        Role role,
        UserStatus status
) {
}
