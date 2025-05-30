package Controller;

import dto.CourseDto.CourseCreationDto;
import dto.CourseDto.CourseResponseDto;
import dto.CourseDto.CourseUpdateDto;
import dto.TermDto.TermDto;
import dto.UserDto.UserResponseDto;
import dto.UserDto.UserSearchCriteria;
import dto.UserDto.UserUpdateDto;
import entity.Role;
import entity.UserStatus;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import service.CourseService;
import service.byRole.AdminService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class AdminController {

    private final AdminService adminService;
    private final CourseService courseService;
    private final Scanner scanner;
    private final UserResponseDto adminUser;


    public AdminController(AdminService adminService, CourseService courseService, Scanner scanner, UserResponseDto adminUser) {
        this.adminService = adminService;
        this.courseService = courseService;
        this.scanner = scanner;
        this.adminUser = adminUser;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nAdmin Menu");
            System.out.println("1. Manage Users");
            System.out.println("2. Manage Terms");
            System.out.println("3. Manage Courses");
            System.out.println("4. Update My Admin user and pass");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input it should be number");
            }

            switch (choice) {
                case 1:
                    manageUserMenu();
                    break;
                case 2:
                    manageTermMenu();
                    break;
                case 3:
                    manageCoursesMenu();
                    break;
                case 4:
                    updateAdminUserAndPass();
                    break;
                case 5:
                    running = false;
                    System.out.println("logging out");
                    break;
                default:
                    System.out.println("Invalid choice. try again");

            }
        }
    }

    private void updateAdminUserAndPass() {
        System.out.println("Enter admin username");
        String adminUsername = scanner.nextLine();
        System.out.println("Enter admin password");
        String adminPassword = scanner.nextLine();
        System.out.println("Enter new username");
        String newUsername = scanner.nextLine();
        System.out.println("Enter new password");
        String newPassword = scanner.nextLine();
        adminService.updateAdminOwnCredentials(adminUsername, adminPassword, newUsername, newPassword);
    }

    private void manageCoursesMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nManage Courses");
            System.out.println("1. Create New Course");
            System.out.println("2. List All Courses");
            System.out.println("3. View Course Details");
            System.out.println("4. Assign Teacher to Course");
            System.out.println("5. Enroll Student in Course");
            System.out.println("6. UnEnroll Student from Course");
            System.out.println("7. Update Course");
            System.out.println("8. Delete Course");
            System.out.println("9. View Enrolled Students in a Course");
            System.out.println("10. Back to Admin Menu");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input it should be number");
            }
            try {
                switch (choice) {
                    case 1:
                        createNewCourse();
                        break;
                    case 2:
                        listAllCourses();
                        break;
                    case 3:
                        viewCourseDetail();
                        break;
                    case 4:
                        assignTeacherToCourse();
                        break;
                    case 5:
                        enrollStudentInCourse();
                        break;
                    case 6:
                        unEnrollStudentInCourse();
                        break;
                    case 7:
                        updateExistingCourse();
                        break;
                    case 8:
                        deleteCourse();
                        break;
                    case 9:
                        viewEnrolledStudentsInCourse();
                        break;
                    case 10:
                        running = false;
                        break;
                }
            } catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }

    private void createNewCourse() {
        System.out.print("Enter course name: ");
        String courseName = scanner.nextLine();
        System.out.print("Enter exam date (YYYY-MM-DD): ");
        LocalDate examDate = LocalDate.parse(scanner.nextLine());
        System.out.print("Enter Teacher ID for this course: ");
        Long teacherId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter Term ID for this course: ");
        Long termId = Long.parseLong(scanner.nextLine());
        CourseCreationDto courseCreationDto = CourseCreationDto.builder()
                .courseName(courseName).teacherId(teacherId)
                .examDate(examDate).termId(termId).build();
        CourseResponseDto createdCourse = adminService.createNewCourse(courseCreationDto);
        System.out.println("course created successfully");
    }

    private void listAllCourses() {
        List<CourseResponseDto> allCourses = adminService.getAllCourses();
        if (!allCourses.isEmpty()){
            allCourses.forEach(course -> {
                System.out.println(course.toString());
            });
        }else {
            System.out.println("no courses exist");
        }
    }

    private void viewCourseDetail() {
        System.out.print("Enter Course ID to view: ");
        long courseId = Long.parseLong(scanner.nextLine());
        CourseResponseDto course = courseService.getCourseById(courseId);
        System.out.println(course.toString());
    }

    private void assignTeacherToCourse() {
        System.out.print("Enter Course ID: ");
        Long courseId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter Teacher ID to assign: ");
        Long teacherId = Long.parseLong(scanner.nextLine());
        CourseResponseDto course = adminService.assignNewTeacherToCourse(courseId, teacherId);
        System.out.println("teacher assigned successfully ro course");
    }

    private void enrollStudentInCourse() {
        System.out.print("Enter Course ID: ");
        Long courseId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter Student ID to enroll: ");
        Long studentId = Long.parseLong(scanner.nextLine());
        adminService.assignStudentToCourse(courseId, studentId);
        System.out.println("student enrolled successfully");
    }

    private void unEnrollStudentInCourse() {
        System.out.print("Enter Course ID: ");
        Long courseId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter Student ID to unEnroll: ");
        Long studentId = Long.parseLong(scanner.nextLine());
        adminService.removeStudentFromCourse(courseId, studentId);
        System.out.println("student unEnrolled successfully");
    }

    private void updateExistingCourse() {
        System.out.println("Enter Course ID to update: ");
        Long courseId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter course name: ");
        String courseName = scanner.nextLine();
        System.out.print("Enter exam date (YYYY-MM-DD): ");
        LocalDate examDate = LocalDate.parse(scanner.nextLine());
        System.out.print("Enter Teacher ID for this course: ");
        Long teacherId = Long.parseLong(scanner.nextLine());
        System.out.print("Enter Term ID for this course: ");
        Long termId = Long.parseLong(scanner.nextLine());
        CourseUpdateDto courseUpdateDto = CourseUpdateDto.builder()
                .courseName(courseName).teacherId(teacherId)
                .examDate(examDate).termId(termId).build();
        adminService.updateExistingCourse(courseId, courseUpdateDto);
        System.out.println("course updated successfully");
    }

    private void deleteCourse() {
        System.out.print("Enter Course ID to delete: ");
        Long courseId = Long.parseLong(scanner.nextLine());
        adminService.deleteExistingCourse(courseId);
        System.out.println("course deleted successfully");
    }

    private void viewEnrolledStudentsInCourse() {
        System.out.print("Enter Course ID to view enrolled students: ");
        long courseId = Long.parseLong(scanner.nextLine());
        List<UserResponseDto> enrolledStudents = courseService.getEnrolledStudents(courseId);
        if (!enrolledStudents.isEmpty()){
            enrolledStudents.forEach(student -> {
                System.out.println(student.toString());
            });
        }else {
            System.out.println("no enrolled students exist");
        }
    }

    private void manageTermMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nmanage Term");
            System.out.println("1. Create New Term");
            System.out.println("2. List All Terms");
            System.out.println("3. Delete Term");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
            try {
                switch (choice) {
                    case 1:
                        createNewTerm();
                        break;
                    case 2:
                        listAllTerms();
                        break;
                    case 3:
                        deleteTerm();
                        break;
                    case 4:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. try again");
                }
            } catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }

    private void deleteTerm() {
        System.out.print("Enter Term Id to delete: ");
        Long termId = Long.parseLong(scanner.nextLine());
        adminService.deleteExistingTerm(termId);
    }

    private void listAllTerms() {
        List<TermDto> terms = adminService.listAllTerms();
        if (terms.isEmpty()) {
            System.out.println("no terms found");
        } else {
            terms.forEach(term ->
                    System.out.println(term.toString()));
        }
    }

    private void createNewTerm() {
        System.out.print("Enter term name: ");
        String name = scanner.nextLine();
        System.out.print("Enter start date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine());
        System.out.print("Enter end date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine());
        TermDto termDto = TermDto.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate).build();
        TermDto createdTerm = adminService.createNewTerm(termDto);
        System.out.println("term created successfully");
    }

    private void manageUserMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nmanage users");
            System.out.println("1. List All Users (with search/filter)");
            System.out.println("2. View User Details");
            System.out.println("3. List Pending Approval Users");
            System.out.println("4. Confirm User Registration");
            System.out.println("5. Update User");
            System.out.println("6. Back to Admin Menu");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input it should be number");
            }

            try {
                switch (choice) {
                    case 1:
                        listAllUsers();
                        break;
                    case 2:
                        viewUserDetails();
                        break;
                    case 3:
                        listPendingApprovalUsers();
                        break;
                    case 4:
                        confirmUserRegistration();
                        break;
                    case 5:
                        updateUserByAdmin();
                        break;
                    case 6:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. try again");
                }
            } catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }

    private void updateUserByAdmin() {
        System.out.print("Enter User Id to update: ");
        Long userIdToUpdate = Long.parseLong(scanner.nextLine());
        UserResponseDto currentUser = adminService.getUserDetails(userIdToUpdate);
        System.out.print("New First Name or press enter to skip");
        String firstName = scanner.nextLine();
        System.out.print("New last Name or press enter to skip");
        String lastName = scanner.nextLine();
        System.out.print("New Email address or press enter to skip");
        String email = scanner.nextLine();

        Role newRole = null;
        System.out.print("New Role (STUDENT, TEACHER or press enter to skip): ");
        String newRoleName = scanner.nextLine().toUpperCase();
        if (!newRoleName.isEmpty()) {
            try {
                newRole = Role.valueOf(newRoleName);
            } catch (IllegalArgumentException e) {
                System.out.println("invalid role");
            }
        }

        UserStatus newStatus = null;
        System.out.print("New Status (PENDING_APPROVAL, CONFIRMED, REJECTED or press enter to skip");
        String newStatusName = scanner.nextLine().toUpperCase();
        if (!newStatusName.isEmpty()) {
            try {
                newStatus = UserStatus.valueOf(newRoleName);
            } catch (IllegalArgumentException e) {
                System.out.println("invalid user status");
            }
        }

        UserUpdateDto updateDto = UserUpdateDto.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .role(newRole)
                .status(newStatus)
                .build();

        UserResponseDto updatedUser = adminService.updateUserByAdmin(userIdToUpdate, updateDto);
        System.out.println("user updated successfully");
    }

    private void confirmUserRegistration() {
        System.out.print("Enter User ID to confirm registration: ");
        Long userId = Long.parseLong(scanner.nextLine());
        UserResponseDto confirmedUser = adminService.confirmUserRegistration(userId);
        System.out.println("user confirmed : " + confirmedUser);
    }

    private void listPendingApprovalUsers() {
        System.out.println("\nPendingApprovalUsers");
        List<UserResponseDto> pendingUsers = adminService.listPendingApprovalUsers();
        if (pendingUsers.isEmpty()) {
            System.out.println("No pending approval users");
        } else {
            pendingUsers.forEach(user ->
                    System.out.println(user.toString()));
        }
    }


    private void viewUserDetails() {
        System.out.print("Enter User ID to view details: ");
        Long userId = Long.parseLong(scanner.nextLine());
        UserResponseDto user = adminService.getUserDetails(userId);
        System.out.println(user.toString());
    }

    private void listAllUsers() {
        System.out.println("\nlist all users");
        System.out.print("Enter first name to search (or press Enter to skip): ");
        String firstName = scanner.nextLine();
        System.out.print("Enter last name to search (or press Enter to skip): ");
        String lastName = scanner.nextLine();
        System.out.println("Enter user status to search (PENDING_APPROVAL, CONFIRMED, REJECTED or press Enter to skip): ");
        String status = scanner.nextLine().toUpperCase();
        System.out.println("Enter email to search (or press Enter to skip): ");
        String email = scanner.nextLine();
        System.out.println("Enter username to search (or press Enter to skip): ");
        String username = scanner.nextLine();
        System.out.print("Enter role to search (STUDENT, TEACHER, ADMIN, or press Enter to skip): ");
        String roleStr = scanner.nextLine().toUpperCase();
        Role role = null;
        if (!roleStr.isEmpty()) {
            try {
                role = Role.valueOf(roleStr);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid role");
            }
        }
        UserStatus userStatus = null;
        if (!status.isEmpty()) {
            try {
                userStatus = UserStatus.valueOf(status);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status");
            }
        }
        UserSearchCriteria userSearchCriteria = new UserSearchCriteria();
        userSearchCriteria.setFirstName(firstName);
        userSearchCriteria.setLastName(lastName);
        userSearchCriteria.setUserStatus(userStatus);
        userSearchCriteria.setEmail(email);
        userSearchCriteria.setUsername(username);
        userSearchCriteria.setRole(role);
        List<UserResponseDto> users = adminService.listAllUsersWithFilter(userSearchCriteria);
        if (users.isEmpty()) {
            System.out.println("No users found");
        } else {
            users.forEach(user ->
                    System.out.println(user.toString()));
        }
    }

}