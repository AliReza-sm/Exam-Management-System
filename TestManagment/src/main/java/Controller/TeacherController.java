package Controller;

import dto.CourseDto.CourseResponseDto;
import dto.ExamDto.*;
import dto.QuestionDto.OptionCreationDto;
import dto.QuestionDto.QuestionCreationDto;
import dto.QuestionDto.QuestionResponseDto;
import dto.UserDto.UserResponseDto;
import entity.QuestionType;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import service.CourseService;
import service.byRole.TeacherService;

import java.time.LocalDateTime;
import java.util.*;

public class TeacherController {

    private final TeacherService teacherService;
    private final Scanner scanner;
    private final UserResponseDto teacherUser;
    private final CourseService courseService;


    public TeacherController(TeacherService teacherService, Scanner scanner, UserResponseDto teacherUser, CourseService courseService) {
        this.teacherService = teacherService;
        this.scanner = scanner;
        this.teacherUser = teacherUser;
        this.courseService = courseService;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nteacher menu");
            System.out.println("1. View Details");
            System.out.println("2. Manage Courses & Exams");
            System.out.println("3. Manage Questions (Authored Questions)");
            System.out.println("4. Grade Exams");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.next());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        viewDetail();
                        break;
                    case 2:
                        manageCourseAndExam();
                        break;
                    case 3:
                        manageQuestions();
                    case 4:
                        gradingExamMenu();
                        break;
                    case 5:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice");
                }
            } catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }

    private void viewDetail() {
        UserResponseDto details = teacherService.getDetails(teacherUser.id());
        System.out.println(details.toString());
    }

    private void manageCourseAndExam() {
        List<CourseResponseDto> courses = teacherService.getCourses(teacherUser.id());
        if (courses.isEmpty()) {
            System.out.println("no courses assigned");
            return;
        }
        System.out.println("\ncourses");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println((i + 1) + ". " + courses.get(i).courseName());
        }
        System.out.println("Select a course number to manage or 0 to go back: ");
        int courseChoice = Integer.parseInt(scanner.next());

        if (courseChoice == 0) {
            return;
        }
        if (courseChoice < 1 || courseChoice > courses.size()) {
            System.out.println("Invalid choice");
            return;
        }
        CourseResponseDto selectedCourse = courses.get(courseChoice - 1);
        manageSingleCourseMenu(selectedCourse);
    }

    private void manageSingleCourseMenu(CourseResponseDto course) {
        boolean running = true;
        while (running) {
            System.out.println("\ncourse management menu");
            System.out.println("1. View Course Question Bank");
            System.out.println("2. Add My Question to This Course Bank");
            System.out.println("3. Manage Exams for this Course");
            System.out.println("4. View Enrolled Students");
            System.out.println("5. Back to Courses");
            System.out.print("Enter choice: ");
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    viewCourseQuestionBank(course.id());
                    break;
                case 2:
                    addMyQuestionToCourseBank(course.id());
                    break;
                case 3:
                    manageExamsForCourse(course);
                    break;
                case 4:
                    viewEnrolledStudents(course.id());
                    break;
                case 5:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private void viewCourseQuestionBank(Long courseId) {
        System.out.println("question bank");
        List<QuestionResponseDto> questionBank = teacherService.viewCourseQuestionBank(teacherUser.id(), courseId);
        if (questionBank.isEmpty()) {
            System.out.println("no questions in question bank");
        } else {
            for (QuestionResponseDto question : questionBank) {
                System.out.println(question.toString());
            }
        }
    }

    private void addMyQuestionToCourseBank(Long courseId) {
        System.out.println("enter question id to add: ");
        Long questionId = Long.parseLong(scanner.nextLine());
        teacherService.addQuestionToCourseBank(teacherUser.id(), questionId, courseId);
        System.out.println("question added");
    }

    private void manageExamsForCourse(CourseResponseDto course) {
        boolean running = true;
        while (running) {
            System.out.println("\nexams management menu");
            System.out.println("1. List Exams for this Course");
            System.out.println("2. Create New Exam");
            System.out.println("3. View/Update/Delete Exam Details & Questions");
            System.out.println("4. Back to Course Menu");
            System.out.print("Enter choice: ");
            int choice = Integer.parseInt(scanner.next());
            switch (choice) {
                case 1:
                    listExamsForCourse(course.id());
                    break;
                case 2:
                    createNewExamForCourse(course.id());
                    break;
                case 3:
                    selectExamToManage(course.id());
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private void listExamsForCourse(Long courseId) {
        List<ExamShortResponseDto> exams = teacherService.listExamsForCourse(teacherUser.id(), courseId);
        if (exams.isEmpty()) {
            System.out.println("no exams in course");
        } else {
            for (ExamShortResponseDto exam : exams) {
                System.out.println(exam.toString());
            }
        }
    }

    private void createNewExamForCourse(Long courseId) {
        System.out.println("\ncreate new exam");
        System.out.print("Enter exam title: ");
        String title = scanner.nextLine();
        System.out.print("Enter exam description (optional): ");
        String description = scanner.nextLine();
        System.out.print("Enter start time: ");
        LocalDateTime startTime = LocalDateTime.parse(scanner.nextLine());
        System.out.print("Enter end time: ");
        LocalDateTime endTime = LocalDateTime.parse(scanner.nextLine());
        Set<ExamQuestionDefineOrUpdateDto> questions = new HashSet<>();
        while (true) {
            System.out.print("Enter question id to add (-1 to exit): ");
            String questionIdString = scanner.nextLine();
            if (questionIdString.equals("-1")) {
                break;
            }
            Long questionId = Long.parseLong(questionIdString);
            System.out.print("Enter score: ");
            double score = Double.parseDouble(scanner.nextLine());
            questions.add(new ExamQuestionDefineOrUpdateDto(questionId, score));
        }

        ExamCreationDto examCreation = new ExamCreationDto(
                title, description, startTime,
                endTime, courseId, questions
        );
        ExamResponseDto createdExam = teacherService.createNewExam(teacherUser.id(), examCreation);
        System.out.println("exam created");
    }

    private void selectExamToManage(Long courseId) {
        listExamsForCourse(courseId);
        System.out.println("enter exam id (-1 to exit):");
        long examId = Long.parseLong(scanner.nextLine());
        if (examId == -1) {
            return;
        }
        ExamResponseDto examDetail = teacherService.viewExamDetails(teacherUser.id(), examId);
        manageSingleExamMenu(examDetail);
    }

    private void manageSingleExamMenu(ExamResponseDto exam) {
        boolean running = true;
        while (running) {
            System.out.println("\nmanaging exam");
            System.out.println("total score: " + exam.totalScore());
            System.out.println("questions in exam: ");
            if (exam.questions().isEmpty()) {
                System.out.println("no questions in exam");
            } else {
                exam.questions().forEach(question -> {
                    System.out.println(question.toString());
                });
            }
            System.out.println("\nActions:");
            System.out.println("1. Update Exam Details (Title, Description, Times)");
            System.out.println("2. Add Question to Exam");
            System.out.println("3. Update Question Score in Exam");
            System.out.println("4. Remove Question from Exam");
            System.out.println("5. Delete This Exam");
            System.out.println("6. Back to Exams List");
            System.out.print("Enter choice: ");
            int choice = Integer.parseInt(scanner.nextLine());
            ExamResponseDto updatedExam = exam;

            try {
                switch (choice) {
                    case 1:
                        updateExamDetails(exam, updatedExam);
                        break;
                    case 2:
                        addQuestionToExam(exam, updatedExam);
                        break;
                    case 3:
                        updateQuestionScoreInExam(exam, updatedExam);
                        break;
                    case 4:
                        removeQuestionFromExam(exam, updatedExam);
                        break;
                    case 5:
                        deleteThisExam(exam, updatedExam);
                        running = false;
                        break;
                    case 6:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice");

                }
                if (running){
                    exam = teacherService.viewExamDetails(teacherUser.id(), updatedExam.id());
                }
            }catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
                running = false;
            }
        }
    }

    private void updateExamDetails(ExamResponseDto exam, ExamResponseDto updatedExam) {
        System.out.println("Enter new title or press enter to skip: ");
        String title = scanner.nextLine();
        System.out.println("Enter new description or press enter to skip: ");
        String description = scanner.nextLine();
        System.out.println("Enter new start time or press enter to skip: ");
        LocalDateTime startTime = LocalDateTime.parse(scanner.nextLine());
        System.out.println("Enter new end time or press enter to skip: ");
        LocalDateTime endTime = LocalDateTime.parse(scanner.nextLine());
        ExamUpdateDto examUpdate = new ExamUpdateDto(
                title, description,
                startTime, endTime
        );
        updatedExam = teacherService.updateExamDetails(teacherUser.id(), exam.id(), examUpdate);
        System.out.println("exam updated");
    }

    private void addQuestionToExam(ExamResponseDto exam, ExamResponseDto updatedExam) {
        System.out.println("enter question id to add: ");
        Long questionId = Long.parseLong(scanner.nextLine());
        System.out.println("Enter score for question: ");
        double score = Double.parseDouble(scanner.nextLine());
        updatedExam = teacherService.addQuestionToExam(teacherUser.id(),exam.id(), questionId, score);
        System.out.println("question added");
    }

    private void updateQuestionScoreInExam(ExamResponseDto exam, ExamResponseDto updatedExam) {
        System.out.println("enter exam question id to update score: ");
        Long questionId = Long.parseLong(scanner.nextLine());
        System.out.println("Enter score for question: ");
        double score = Double.parseDouble(scanner.nextLine());
        updatedExam = teacherService.updateQuestionScoreInExam(teacherUser.id(), exam.id(), questionId, score);
        System.out.println("score updated");
    }

    private void removeQuestionFromExam(ExamResponseDto exam, ExamResponseDto updatedExam) {
        System.out.println("Enter exam question id to remove: ");
        Long questionId = Long.parseLong(scanner.nextLine());
        teacherService.removeQuestionFromExam(teacherUser.id(), exam.id(), questionId);
        System.out.println("question removed");
        updatedExam = teacherService.viewExamDetails(teacherUser.id(), exam.id());
    }

    private void deleteThisExam(ExamResponseDto exam, ExamResponseDto updatedExam) {
        teacherService.deleteExam(teacherUser.id(), exam.id());
    }

    private void viewEnrolledStudents(Long courseId) {
        List<UserResponseDto> enrolledStudents = courseService.getEnrolledStudents(courseId);
        enrolledStudents.forEach(student -> {
            System.out.println(student.toString());
        });
    }

    private void manageQuestions() {
        boolean running = true;
        while (running) {
            System.out.println("\nmanaging questions");
            System.out.println("1. List My Questions");
            System.out.println("2. Create New Question");
            System.out.println("3. Delete My Question");
            System.out.println("4. Back to Teacher Menu");
            System.out.print("Enter choice: ");
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    listMyQuestions();
                    break;
                case 2:
                    createNewQuestion();
                    break;
                case 3:
                    deleteMyAuthoredQuestion();
                    break;
                case 4:
                    running = false;
                    break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void listMyQuestions() {
        List<QuestionResponseDto> questions = teacherService.listAuthoredQuestions(teacherUser.id());
        if (questions.isEmpty()) {
            System.out.println("No questions found");
        }else {
            questions.forEach(question -> {
                System.out.println(question.toString());
            });
        }
    }

    private void createNewQuestion() {
        System.out.println("Enter question title: ");
        String title = scanner.nextLine();
        System.out.println("Enter question text:");
        String text = scanner.nextLine();
        System.out.println("Enter question type (DESCRIPTIVE or MULTIPLE_CHOICE): ");
        QuestionType questionType = QuestionType.valueOf(scanner.nextLine().toUpperCase());
        System.out.println("Enter question bank id: ");
        Long questionBankId = Long.parseLong(scanner.nextLine());

        List<OptionCreationDto> options = new ArrayList<>();
        if (questionType == QuestionType.MULTIPLE_CHOICE) {
            System.out.println("Enter options for multiple choice question: ");
            int OptionCount = 0;
            String optionText;
            boolean isCorrectSet = false;
            do {
                System.out.println("Enter option text or 'N' to end adding option: ");
                optionText = scanner.nextLine();
                if (optionText.equals("N")) {break;}
                System.out.println("is this option correct?(Y/N) ");
                boolean isCorrect = scanner.nextLine().equalsIgnoreCase("Y");
                if (isCorrect && isCorrectSet) {
                    System.out.println("only one option can be correct");
                    isCorrectSet = false;
                }
                if (isCorrect) {isCorrectSet = true;}
                options.add(new OptionCreationDto(optionText, isCorrect));
                OptionCount++;
            }while (true);
        }
        QuestionCreationDto questionCreationDto = new QuestionCreationDto(title, text, questionType, questionBankId, options);
        QuestionResponseDto questionResponseDto = teacherService.createNewQuestion(teacherUser.id(), questionCreationDto);
        System.out.println("question created");
    }

    private void deleteMyAuthoredQuestion() {
        System.out.println("enter question id to delete: ");
        Long questionId = Long.parseLong(scanner.nextLine());
        teacherService.deleteQuestion(teacherUser.id(), questionId);
        System.out.println("question deleted");
    }

    private void gradingExamMenu() {
        System.out.println("\ngrading exams");
        List<CourseResponseDto> courses = teacherService.getCourses(teacherUser.id());
        if (courses.isEmpty()){
            System.out.println("No courses found");
            return;
        }
        System.out.println("select a course to grade: ");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println((i + 1) + ". " + courses.get(i).courseName());
        }

        System.out.println("chose course or 0 to return:");
        int choice = Integer.parseInt(scanner.nextLine());
        if (choice == 0){return;}

    }
}
