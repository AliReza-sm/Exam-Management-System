package service;

import dto.CourseDto.CourseCreationDto;
import dto.CourseDto.CourseResponseDto;
import dto.CourseDto.CourseUpdateDto;
import dto.UserDto.UserResponseDto;

import java.util.List;

public interface CourseService {
    CourseResponseDto createCourse(CourseCreationDto courseCreationDto);
    CourseResponseDto getCourseById(Long courseId);
    CourseResponseDto updateCourse(Long courseId, CourseUpdateDto courseUpdateDto);
    void deleteCourse(Long courseId);
    List<CourseResponseDto> getCoursesByTeacher(Long teacherId);
    List<CourseResponseDto> getCoursesForStudent(Long studentId);
    void enrollStudentInCourse(Long courseId, Long studentId);
    void unEnrollStudentFromCourse(Long courseId, Long studentId);
    CourseResponseDto assignTeacherToCourse(Long courseId, Long teacherId);
    List<CourseResponseDto> getAllCourses();
    List<UserResponseDto> getEnrolledStudents(Long courseId);
}
