package service;

import dto.UserDto.UserRegistrationDto;
import dto.UserDto.UserResponseDto;
import dto.UserDto.UserSearchCriteria;
import dto.UserDto.UserUpdateDto;
import entity.Role;

import java.util.List;

public interface UserService {
    void ensureDefaultAdminExist();
    UserResponseDto updateAdminUserAndPass(String username, String password, String newUsername, String newPassword);
    UserResponseDto registerUser(UserRegistrationDto registrationDto);
    UserResponseDto login(String username, String password);
    UserResponseDto confirmRegistration(Long userId);
    UserResponseDto updateUser(Long userId, UserUpdateDto updateDto);
    List<UserResponseDto> searchUsers(UserSearchCriteria userSearchCriteria);
    UserResponseDto getUserById(Long userId);
    UserResponseDto getUserByCode(String code);
}
