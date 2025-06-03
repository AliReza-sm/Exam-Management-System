package Config;

import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import repository.*;
import service.*;
import service.byRole.*;

public class ApplicationContext {

    private static ApplicationContext applicationContext;

    private ApplicationContext() {
    }

    public static ApplicationContext getInstance() {
        if (applicationContext == null) {
            applicationContext = new ApplicationContext();
        }
        return applicationContext;
    }

    private EntityManagerFactory entityManagerFactory;

    public EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null) {
            try {
                entityManagerFactory = Persistence.createEntityManagerFactory("default");
            } catch (Exception e) {
                throw new ResourceNotFoundException(e.toString());
            }
        }
        return entityManagerFactory;
    }

    private EntityManager em;

    public EntityManager getEntityManager() {
        if (em == null) {
            em = getEntityManagerFactory().createEntityManager();
        }
        return em;
    }

    private AnswerRepository answerRepository;

    public AnswerRepository getAnswerRepository() {
        if (answerRepository == null) {
            answerRepository = new AnswerRepositoryImpl(getEntityManager());
        }
        return answerRepository;
    }


    private CourseRepository courseRepository;

    public CourseRepository getCourseRepository() {
        if (courseRepository == null) {
            courseRepository = new CourseRepositoryImpl(getEntityManager());
        }
        return courseRepository;
    }

    private ExamQuestionRepository examQuestionRepository;

    public ExamQuestionRepository getExamQuestionRepository() {
        if (examQuestionRepository == null) {
            examQuestionRepository = new ExamQuestionRepositoryImpl(getEntityManager());
        }
        return examQuestionRepository;
    }

    private  ExamRepository examRepository;

    public ExamRepository getExamRepository() {
        if (examRepository == null) {
            examRepository = new ExamRepositoryImpl(getEntityManager());
        }
        return examRepository;
    }

    private ExamSessionRepository examSessionRepository;

    public ExamSessionRepository getExamSessionRepository() {
        if (examSessionRepository == null) {
            examSessionRepository = new ExamSessionRepositoryImpl(getEntityManager());
        }
        return examSessionRepository;
    }

    private QuestionRepository questionRepository;

    public QuestionRepository getQuestionRepository() {
        if (questionRepository == null) {
            questionRepository = new QuestionRepositoryImpl(getEntityManager());
        }
        return questionRepository;
    }

    private StudentRepository studentRepository;

    public StudentRepository getStudentRepository() {
        if (studentRepository == null) {
            studentRepository = new StudentRepositoryImpl(getEntityManager());
        }
        return studentRepository;
    }

    private TeacherRepository teacherRepository;

    public TeacherRepository getTeacherRepository() {
        if (teacherRepository == null) {
            teacherRepository = new TeacherRepositoryImpl(getEntityManager());
        }
        return teacherRepository;
    }

    private TermRepository termRepository;

    public TermRepository getTermRepository() {
        if (termRepository == null) {
            termRepository = new TermRepositoryImpl(getEntityManager());
        }
        return termRepository;
    }

    private  UserRepository userRepository;

    public UserRepository getUserRepository() {
        if (userRepository == null) {
            userRepository = new UserRepositoryImpl(getEntityManager());
        }
        return userRepository;
    }

    private UserService userService;

    public UserService getUserService() {
        if (userService == null) {
            userService = new UserServiceImpl(getUserRepository(), getStudentRepository(), getTeacherRepository());
            userService.ensureDefaultAdminExist();
        }
        return userService;
    }

    private TermService termService;

    public  TermService getTermService() {
        if (termService == null) {
            termService = new TermServiceImpl(getTermRepository());
        }
        return termService;
    }

    private QuestionService questionService;

    public  QuestionService getQuestionService() {
        if (questionService == null) {
            questionService = new QuestionServiceImpl(getQuestionRepository(), getTeacherRepository(), getCourseRepository(), getExamQuestionRepository());
        }
        return questionService;
    }

    private GradingService gradingService;

    public  GradingService getGradingService() {
        if (gradingService == null) {
            gradingService = new GradingServiceImpl(getExamSessionRepository(), getAnswerRepository(),
                    getExamRepository(), getStudentRepository());
        }
        return gradingService;
    }

    private ExamTakingService examTakingService;

    public  ExamTakingService getExamTakingService() {
        if (examTakingService == null) {
            examTakingService = new ExamTakingServiceImpl(getStudentRepository(), getExamRepository(),
                    getExamSessionRepository(), getExamQuestionRepository(), getAnswerRepository(),
                    getGradingService());
        }
        return examTakingService;
    }

    private ExamService examService;

    public  ExamService getExamService() {
        if (examService == null) {
            examService = new ExamServiceImpl(getExamRepository(), getTeacherRepository(),
                    getCourseRepository(),getQuestionRepository(),getExamQuestionRepository(),
                    getQuestionService(),getStudentRepository());
        }
        return examService;
    }

    private CourseService courseService;

    public  CourseService getCourseService() {
        if (courseService == null) {
            courseService = new CourseServiceImpl(getCourseRepository(), getTeacherRepository(),
                    getStudentRepository(),getTermRepository());
        }
        return courseService;
    }

    private AdminService adminService;

    public AdminService getAdminService() {
        if (adminService == null) {
            adminService = new AdminServiceImpl(getUserService(), getCourseService(), getTermService());
        }
        return adminService;
    }

    private StudentService studentService;

    public StudentService getStudentService() {
        if (studentService == null) {
            studentService = new StudentServiceImpl(getUserService(), getCourseService(),
                    getExamService(), getExamTakingService(), getGradingService());
        }
        return studentService;
    }

    private TeacherService teacherService;

    public TeacherService getTeacherService() {
        if (teacherService == null){
            teacherService = new TeacherServiceImpl(getUserService(), getCourseService(),
                    getQuestionService(), getExamService(), getGradingService());
        }
        return teacherService;
    }

}


