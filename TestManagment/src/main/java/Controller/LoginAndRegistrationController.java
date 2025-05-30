package Controller;

import dto.UserDto.UserRegistrationDto;
import dto.UserDto.UserResponseDto;
import entity.Role;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import service.UserService;

import java.util.Scanner;

public class LoginAndRegistrationController {

    private final UserService userService;
    private final Scanner scanner;

    public LoginAndRegistrationController(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public UserResponseDto login() {
        System.out.println("enter username");
        String username = scanner.nextLine();
        System.out.println("enter password");
        String password = scanner.nextLine();
        try {
            return userService.login(username, password);
        }catch (ResourceNotFoundException | NotAllowedException | InvalidInputException e){
            System.out.println("login failed: " + e.getMessage());
            return null;
        }
    }

    public void register() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password (6 chars): ");
            String password = scanner.nextLine();
            System.out.print("Enter first name: ");
            String firstName = scanner.nextLine();
            System.out.print("Enter last name: ");
            String lastName = scanner.nextLine();
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            Role role = null;
            while (role == null){
                System.out.print("Enter role (Student/Teacher): ");
                String roleName = scanner.nextLine().toUpperCase();
                try {
                    role = Role.valueOf(roleName);
                    if (role == Role.ADMIN){
                        System.out.print("admin registration is not allowed");
                        role = null;
                    }
                }catch (RuntimeException e){
                    System.out.println("Invalid role");
                }
            }
            UserRegistrationDto userRegistrationDto = UserRegistrationDto.builder()
                    .firstName(firstName)
                    .email(email)
                    .lastName(lastName)
                    .username(username)
                    .password(password)
                    .role(role).build();
            UserResponseDto registerUser = userService.registerUser(userRegistrationDto);
            System.out.println("registration is successful");
        }catch (ResourceNotFoundException | NotAllowedException | InvalidInputException e){
            System.out.println("registration failed: " + e.getMessage());
        }
    }

}
