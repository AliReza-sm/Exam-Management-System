package dto.UserDto;

import entity.Role;
import entity.UserStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Setter
@Getter
public class UserSearchCriteria {

    private String firstName;
    private String lastName;
    private UserStatus userStatus;
    private String email;
    private Role role;
    private String username;

    public UserSearchCriteria(String firstName, String lastName, UserStatus userStatus, String email, Role role, String username) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.userStatus = userStatus;
        this.email = email;
        this.role = role;
        this.username = username;
    }

    public UserSearchCriteria() {
    }
}
