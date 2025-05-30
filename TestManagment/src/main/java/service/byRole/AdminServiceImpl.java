package service.byRole;

import dto.CourseDto.CourseCreationDto;
import dto.CourseDto.CourseResponseDto;
import dto.CourseDto.CourseUpdateDto;
import dto.TermDto.TermDto;
import dto.TermDto.TermUpdateDto;
import dto.UserDto.UserResponseDto;
import dto.UserDto.UserSearchCriteria;
import dto.UserDto.UserUpdateDto;
import entity.UserStatus;
import service.CourseService;
import service.TermService;
import service.UserService;

import java.util.List;

public class AdminServiceImpl implements AdminService{

    private final UserService userService;
    private final CourseService courseService;
    private final TermService termService;

    public AdminServiceImpl(UserService userService, CourseService courseService, TermService termService) {
        this.userService = userService;
        this.courseService = courseService;
        this.termService = termService;
    }


    @Override
    public UserResponseDto confirmUserRegistration(Long userId) {
        return userService.confirmRegistration(userId);
    }

    @Override
    public UserResponseDto updateUserByAdmin(Long userId, UserUpdateDto userUpdateDto) {
        return userService.updateUser(userId, userUpdateDto);
    }

    @Override
    public List<UserResponseDto> listAllUsersWithFilter(UserSearchCriteria userSearchCriteria) {
        return userService.searchUsers(userSearchCriteria);
    }

    @Override
    public List<UserResponseDto> listPendingApprovalUsers() {
        UserSearchCriteria userSearchCriteria = UserSearchCriteria.builder().userStatus(UserStatus.PENDING_APPROVAL).build();
        return userService.searchUsers(userSearchCriteria);
    }

    @Override
    public UserResponseDto getUserDetails(Long userId) {
        return userService.getUserById(userId);
    }

    @Override
    public UserResponseDto updateAdminOwnCredentials(String username, String password, String newUsername, String newPassword) {
        return userService.updateAdminUserAndPass(username, password, newUsername, newPassword);
    }

    @Override
    public CourseResponseDto createNewCourse(CourseCreationDto courseCreationDto) {
       return courseService.createCourse(courseCreationDto);
    }

    @Override
    public List<CourseResponseDto> getAllCourses() {
        return courseService.getAllCourses();
    }

    @Override
    public CourseResponseDto updateExistingCourse(Long courseId, CourseUpdateDto courseUpdateDto) {
        return courseService.updateCourse(courseId, courseUpdateDto);
    }

    @Override
    public void deleteExistingCourse(Long courseId) {
        courseService.deleteCourse(courseId);
    }

    @Override
    public void assignStudentToCourse(Long courseId, Long studentId) {
        courseService.enrollStudentInCourse(courseId, studentId);
    }

    @Override
    public void removeStudentFromCourse(Long courseId, Long studentId) {
        courseService.unEnrollStudentFromCourse(courseId, studentId);
    }

    @Override
    public CourseResponseDto assignNewTeacherToCourse(Long courseId, Long teacherId) {
        return courseService.assignTeacherToCourse(courseId, teacherId);
    }

    @Override
    public TermDto createNewTerm(TermDto termDto) {
        return termService.createTerm(termDto);
    }

    @Override
    public List<TermDto> listAllTerms() {
        return termService.getAllTerms();
    }

    @Override
    public void deleteExistingTerm(Long termId) {
        termService.deleteTerm(termId);
    }
}
