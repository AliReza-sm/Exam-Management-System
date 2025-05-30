package service;

import dto.CourseDto.CourseCreationDto;
import dto.CourseDto.CourseResponseDto;
import dto.CourseDto.CourseUpdateDto;
import dto.UserDto.UserResponseDto;
import entity.Course;
import entity.Student;
import entity.Teacher;
import entity.Term;
import exception.AlreadyExistException;
import exception.InvalidInputException;
import exception.ResourceNotFoundException;
import repository.CourseRepository;
import repository.StudentRepository;
import repository.TeacherRepository;
import repository.TermRepository;
import util.MyValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final TermRepository termRepository;

    public CourseServiceImpl(CourseRepository courseRepository,
                             TeacherRepository teacherRepository,
                             StudentRepository studentRepository,
                             TermRepository termRepository) {
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.termRepository = termRepository;
    }


    @Override
    public CourseResponseDto createCourse(CourseCreationDto courseCreationDto) {
        try {
            teacherRepository.startTransaction();
            MyValidator.validate(courseCreationDto);
            Teacher teacher = teacherRepository.findById(courseCreationDto.teacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            Term term = termRepository.findById(courseCreationDto.termId())
                    .orElseThrow(() -> new ResourceNotFoundException("Term not found"));

            Course course = new Course();
            course.setCourseName(courseCreationDto.courseName());
            course.setTeacher(teacher);
            course.setTerm(term);
            course.setExamDate(courseCreationDto.examDate());

            Course savedCourse = courseRepository.save(course);
            teacherRepository.commitTransaction();
            return mapToCourseResponseDto(savedCourse);
        }catch (Exception e) {
            teacherRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    private CourseResponseDto mapToCourseResponseDto(Course course) {
        List<Long> studentIds;
        if (course.getStudents() != null) {
            studentIds = course.getStudents().stream().map(Student::getId)
                    .toList();
        }else {
            studentIds = List.of();
        }
        return new CourseResponseDto(
                course.getId(),
                course.getCourseName(),
                course.getExamDate(),
                course.getTeacher().getId(),
                course.getTerm().getId(),
                studentIds
        );
    }

    @Override
    public CourseResponseDto getCourseById(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return mapToCourseResponseDto(course);
    }

    @Override
    public CourseResponseDto updateCourse(Long courseId, CourseUpdateDto courseUpdateDto) {
        try {
            courseRepository.startTransaction();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            Teacher teacher = teacherRepository.findById(courseUpdateDto.teacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            Term term = termRepository.findById(courseUpdateDto.termId())
                    .orElseThrow(() -> new ResourceNotFoundException("Term not found"));
            if (courseUpdateDto.courseName() != null && !course.getCourseName().equals(courseUpdateDto.courseName())) {
                course.setCourseName(courseUpdateDto.courseName());
            }
            if (courseUpdateDto.examDate() != null && !course.getExamDate().equals(courseUpdateDto.examDate())) {
                course.setExamDate(courseUpdateDto.examDate());
            }
            if (courseUpdateDto.teacherId() != null && !course.getTeacher().getId().equals(courseUpdateDto.teacherId())) {
                course.setTeacher(teacher);
            }
            if (courseUpdateDto.termId() != null && !course.getTerm().getId().equals(courseUpdateDto.termId())) {
                course.setTerm(term);
            }

            Course updatedCourse = courseRepository.update(course);
            courseRepository.commitTransaction();
            return mapToCourseResponseDto(updatedCourse);
        }catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public void deleteCourse(Long courseId) {
        try {
            courseRepository.startTransaction();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            courseRepository.delete(course);
            teacherRepository.commitTransaction();
        }catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public List<CourseResponseDto> getCoursesByTeacher(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        return teacher.getCoursesTaught()
                .stream().map(this::mapToCourseResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponseDto> getCoursesForStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return courseRepository.findByStudentEnrolled(student)
                .stream().map(this::mapToCourseResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public void enrollStudentInCourse(Long courseId, Long studentId) {
        try {
            courseRepository.startTransaction();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

            if (!course.getStudents().contains(student)) {
                course.addStudent(student);
                courseRepository.update(course);
            } else {
                throw new AlreadyExistException("Student already enrolled");
            }
            courseRepository.commitTransaction();
        }catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public void unEnrollStudentFromCourse(Long courseId, Long studentId) {
        try {
            courseRepository.startTransaction();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

            if (course.getStudents().contains(student)) {
                course.removeStudent(student);
                courseRepository.update(course);
            } else {
                throw new InvalidInputException("Student not enrolled in this course");
            }
            courseRepository.commitTransaction();
        }catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public CourseResponseDto assignTeacherToCourse(Long courseId, Long teacherId) {
        try {
            courseRepository.startTransaction();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            Teacher newTeacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

            course.setTeacher(newTeacher);
            Course updatedCourse = courseRepository.update(course);
            courseRepository.commitTransaction();
            return mapToCourseResponseDto(updatedCourse);
        }catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public List<CourseResponseDto> getAllCourses() {
        return courseRepository.findAll()
                .stream().map(this::mapToCourseResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDto> getEnrolledStudents(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        return course.getStudents()
                .stream().map(student -> new UserResponseDto(
                        student.getId(), student.getFirstName(),
                        student.getLastName(), student.getStatus(),
                        student.getEmail(), student.getRole(),
                        student.getUsername(), student.getPassword(),
                        student.getStudentCode()
                ))
                .collect(Collectors.toList());
    }
}
