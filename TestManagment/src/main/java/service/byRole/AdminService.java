package service.byRole;

import dto.CourseDto.CourseCreationDto;
import dto.CourseDto.CourseResponseDto;
import dto.CourseDto.CourseUpdateDto;
import dto.TermDto.TermDto;
import dto.TermDto.TermUpdateDto;
import dto.UserDto.UserResponseDto;
import dto.UserDto.UserSearchCriteria;
import dto.UserDto.UserUpdateDto;

import java.util.List;

public interface AdminService {
    UserResponseDto confirmUserRegistration(Long userId);
    UserResponseDto updateUserByAdmin(Long userId, UserUpdateDto userUpdateDto);
    List<UserResponseDto> listAllUsersWithFilter(UserSearchCriteria userSearchCriteria);
    List<UserResponseDto> listPendingApprovalUsers();
    UserResponseDto getUserDetails(Long userId);
    UserResponseDto updateAdminOwnCredentials(String username, String password, String newUsername, String newPassword);
    CourseResponseDto createNewCourse(CourseCreationDto courseCreationDto);
    List<CourseResponseDto> getAllCourses();
    CourseResponseDto updateExistingCourse(Long courseId, CourseUpdateDto courseUpdateDto);
    void deleteExistingCourse(Long courseId);
    void assignStudentToCourse(Long courseId, Long studentId);
    void removeStudentFromCourse(Long courseId, Long studentId);
    CourseResponseDto assignNewTeacherToCourse(Long courseId, Long teacherId);
    TermDto createNewTerm(TermDto termDto);
    List<TermDto> listAllTerms();
    void deleteExistingTerm(Long termId);
}
