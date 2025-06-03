package Controller;

import dto.CourseDto.CourseResponseDto;
import dto.DtoForTakingAndGradingExam.*;
import dto.ExamDto.ExamShortResponseDto;
import dto.UserDto.UserResponseDto;
import entity.QuestionType;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import service.byRole.StudentService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class StudentController {

    private final StudentService studentService;
    private final Scanner scanner;
    private final UserResponseDto studentUser;


    public StudentController(StudentService studentService, Scanner scanner, UserResponseDto studentUser) {
        this.studentService = studentService;
        this.scanner = scanner;
        this.studentUser = studentUser;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\nstudent menu");
            System.out.println("1. View My Details");
            System.out.println("2. View My Enrolled Courses & Exams");
            System.out.println("3. Logout");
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
                        manageCoursesAndExam();
                        break;
                    case 3:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice try again");
                }
            } catch (ResourceNotFoundException | InvalidInputException | NotAllowedException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }

    private void viewDetail() {
        UserResponseDto details = studentService.getMyDetails(studentUser.id());
        System.out.println(details.toString());
    }

    private void manageCoursesAndExam() {
        List<CourseResponseDto> myCourses = studentService.getMyEnrolledCourses(studentUser.id());
        if (myCourses.isEmpty()) {
            System.out.println("No enrolled courses");
            return;
        }

        System.out.println("Enrolled courses: ");
        for (int i = 0; i < myCourses.size(); i++) {
            System.out.println((i + 1) + ". "
                               + "course name: "
                               + myCourses.get(i).courseName()
                               + "exam date: " + myCourses.get(i).examDate());
        }

        System.out.print("Select a course number to view exams or 0 to go back: ");
        int courseChoice = Integer.parseInt(scanner.next());
        if (courseChoice == 0) {
            return;
        }
        if (courseChoice < 1 || courseChoice > myCourses.size()) {
            System.out.println("Invalid choice");
            return;
        }
        CourseResponseDto selectedCourse = myCourses.get(courseChoice - 1);
        viewExamsForCourse(selectedCourse);
    }

    private void viewExamsForCourse(CourseResponseDto course) {
        System.out.println("Exams for courses: ");
        List<ExamShortResponseDto> eligibleExams = studentService
                .getMyEligibleExamsForCourse(studentUser.id(), course.id());
        if (eligibleExams.isEmpty()) {
            System.out.println("No eligible exams for course");
            return;
        }
        System.out.println("Eligible exams: ");
        for (int i = 0; i < eligibleExams.size(); i++) {
            ExamShortResponseDto exam = eligibleExams.get(i);
            System.out.println((i + 1)
                               + ". exam title: " + exam.title()
                               + " start time: " + exam.startTime()
                               + " end time: " + exam.endTime());
        }
        System.out.println("\nactions");
        System.out.print("Select an exam number to start/resume exam "
                         + ", or 100 to view result for past exam in this course "
                         + ", or 0 to go back to courses: ");
        int examChoice = Integer.parseInt(scanner.next());

        if (examChoice == 0) {
            return;
        }
        if (examChoice == 100) {
            viewMyExamResultForCourse(course.id());
        }
        if (examChoice > 0 && examChoice <= eligibleExams.size()) {
            ExamShortResponseDto selectedExam = eligibleExams.get(examChoice - 1);
            if (LocalDateTime.now().isBefore(selectedExam.startTime())) {
                System.out.println("this exam not start");
                return;
            }
            if (LocalDateTime.now().isAfter(selectedExam.endTime())) {
                System.out.println("exam has already been ended");
                return;
            }
            takeExam(selectedExam.id());
        } else {
            System.out.println("Invalid choice");
        }
    }

    private void takeExam(Long examId) {
        try {
            ExamStartingInfoForStudentDto examStartingInfoForStudentDto = studentService.startOrResumeExam(studentUser.id(), examId);
            System.out.println("exam started: " + examStartingInfoForStudentDto.examTitle());
            System.out.println("time ends: " + examStartingInfoForStudentDto.examEndTime());

            List<StudentAnswerDto> answers = new ArrayList<>();

            Thread timerThread = getTimerThread(examStartingInfoForStudentDto);
            timerThread.start();

            AtomicBoolean timedOut = new AtomicBoolean(false);
            for (int i = 0; i < examStartingInfoForStudentDto.examQuestions().size(); i++) {
                if (timedOut.get()) {break;}
                ExamQuestionForStudentDto examQuestionForStudentDto = examStartingInfoForStudentDto.examQuestions().get(i);
                System.out.println("\nquestion " + (i + 1)
                                   + "points: " + examQuestionForStudentDto.points());
                System.out.println("Title: " + examQuestionForStudentDto.title());
                System.out.println("Text: " + examQuestionForStudentDto.text());
                String answerText = "";

                if (examQuestionForStudentDto.questionType() == QuestionType.MULTIPLE_CHOICE) {
                    System.out.println("options: ");
                    for (int j = 0; j < examQuestionForStudentDto.options().size(); j++) {
                        System.out.println(examQuestionForStudentDto.options().get(j).text());
                    }
                }
                System.out.println("your answer: ");
                answerText = scanner.next();

                StudentAnswerDto studentAnswer = new StudentAnswerDto(examQuestionForStudentDto.examQuestionId(), answerText);
                studentService.submitAnswerDuringExam(studentUser.id(),
                        examStartingInfoForStudentDto.examSessionId(),
                        studentAnswer);
                answers.add(studentAnswer);
                if (LocalDateTime.now().isAfter(examStartingInfoForStudentDto.examEndTime())) {
                    System.out.println("time ran out");
                    timedOut.set(true);
                    break;
                }
            }
            timerThread.interrupt();
            System.out.println("\nExam question ended");

            ExamAnswersDto examAnswersToSubmit = new ExamAnswersDto(
                    examStartingInfoForStudentDto.examSessionId(),
                    answers
            );
            ExamSessionResultDto examSessionResult = studentService.submitMyExam(studentUser.id(), examAnswersToSubmit);
            System.out.println("Exam ended and submitted successfully");
            if (examSessionResult.studentPoint() != null){
                System.out.println("points: " + examSessionResult.studentPoint());
            }else {
                System.out.println("will be graded later");
            }
        }catch (NotAllowedException e) {
            System.out.println("cant start or resume exam: " + e.getMessage());
        }catch (Exception e){
            System.out.println("error: " + e.getMessage());
        }
    }

    private static Thread getTimerThread(ExamStartingInfoForStudentDto examStartingInfoForStudentDto) {
        Thread timerThread = new Thread(() -> {
            while (LocalDateTime.now().isBefore(examStartingInfoForStudentDto.examEndTime())
                   && !Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(1000);
                    long remainingSeconds = Duration.between(LocalDateTime.now()
                            , examStartingInfoForStudentDto.examEndTime()).getSeconds();
                    if (remainingSeconds %60 == 0){
                        System.out.println("time remaining: " + Duration.ofSeconds(remainingSeconds).toString());
                    }
                }catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            if (!Thread.currentThread().isInterrupted()) {
                System.out.println("timed out. exam time has been ended");
            }
        });
        return timerThread;
    }

    private void viewMyExamResultForCourse(Long courseId) {
        System.out.println("\nView Exam Result for this course");
        List<ExamShortResponseDto> exams = studentService.getMyEligibleExamsForCourse(studentUser.id(), courseId);
        if (exams.isEmpty()) {
            System.out.println("No eligible exams for course");
            return;
        }
        exams.forEach(exam -> System.out.println(exam.toString()));
        System.out.println("enter exam id to view result");
        Long examIdToViewResult = Long.parseLong(scanner.next());

        try {
            ExamSessionResultDto resultDto = studentService.viewMyExamResult(studentUser.id(), examIdToViewResult);
            System.out.println("result for selected exam");
            System.out.println("total points of exam: "
                               + resultDto.totalPoint());
            System.out.println("student point of exam: "
                               + resultDto.studentPoint());
        } catch (ResourceNotFoundException e) {
            System.out.println("error: " + e.getMessage());
        }
    }
}
