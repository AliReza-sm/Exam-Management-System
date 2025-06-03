import Config.ApplicationContext;
import Controller.AdminController;
import Controller.LoginAndRegistrationController;
import Controller.StudentController;
import Controller.TeacherController;
import dto.UserDto.UserResponseDto;
import service.CourseService;
import service.UserService;
import service.byRole.AdminService;
import service.byRole.StudentService;
import service.byRole.TeacherService;

import java.util.Scanner;

private static final AdminService adminService = ApplicationContext.getInstance().getAdminService();
private static final StudentService studentService = ApplicationContext.getInstance().getStudentService();
private static final TeacherService teacherService = ApplicationContext.getInstance().getTeacherService();
private static final CourseService courseService = ApplicationContext.getInstance().getCourseService();
private static final UserService userService = ApplicationContext.getInstance().getUserService();

public static void main(String[] args) {


    Scanner scanner = new Scanner(System.in);
    LoginAndRegistrationController loginAndRegistrationController = new LoginAndRegistrationController(userService, scanner);
    UserResponseDto user = null;

    boolean running = true;
    while (running) {
        if (user == null) {
            System.out.println("\nMain menu");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            String command = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(command);
            } catch (NumberFormatException e) {
                System.out.println("\nInvalid input");
                continue;
            }
            switch (choice) {
                case 1:
                    user = loginAndRegistrationController.login();
                    break;
                case 2:
                    loginAndRegistrationController.register();
                    break;
                case 3:
                    running = false;
                    break;
                default:
                    System.out.println("\nInvalid input");
            }
        } else {
            switch (user.role()) {
                case ADMIN:
                    AdminController adminController = new AdminController(adminService, courseService, scanner, user);
                    adminController.displayMenu();
                    break;
                case STUDENT:
                    StudentController studentController = new StudentController(studentService, scanner, user);
                    studentController.displayMenu();
                    break;
                case TEACHER:
                    TeacherController teacherController = new TeacherController(teacherService, scanner, user, courseService);
                    teacherController.displayMenu();
                    break;
                default:
                    System.out.println("\nInvalid Role");
            }
            user = null;
        }
    }
}