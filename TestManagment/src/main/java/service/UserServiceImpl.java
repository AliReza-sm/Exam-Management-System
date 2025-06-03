package service;

import dto.UserDto.UserRegistrationDto;
import dto.UserDto.UserResponseDto;
import dto.UserDto.UserSearchCriteria;
import dto.UserDto.UserUpdateDto;
import entity.*;
import exception.AlreadyExistException;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import org.apache.commons.lang3.StringUtils;
import repository.StudentRepository;
import repository.TeacherRepository;
import repository.UserRepository;
import util.CodeGenerator;
import util.MyValidator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    public UserServiceImpl(UserRepository userRepository, StudentRepository studentRepository, TeacherRepository teacherRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    @Override
    public void ensureDefaultAdminExist() {
        try {
            userRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("admin not found"));
        } catch (Exception e1) {
            userRepository.startTransaction();
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("Admin");
            admin.setEmail("admin@admin.com");
            admin.setRole(Role.ADMIN);
            admin.setStatus(UserStatus.CONFIRMED);
            admin.setUsername("admin");
            admin.setPassword("admin");
            userRepository.save(admin);
            userRepository.commitTransaction();
        }
    }

    @Override
    public UserResponseDto updateAdminUserAndPass(String username, String password, String newUsername, String newPassword) {
        try {
            userRepository.startTransaction();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("admin user not found"));
            if (user.getRole() != Role.ADMIN) {
                throw new NotAllowedException("User is not an admin.");
            }
            if (user.getPassword().equals(password)) {
                if (!StringUtils.isNoneEmpty(newUsername) && !user.getUsername().equals(newUsername)) {
                    Optional<User> userByNewUsername = userRepository.findByUsername(newUsername);
                    if (userByNewUsername.isPresent()) {
                        throw new InvalidInputException("New username '" + newUsername + "' is already taken.");
                    }
                    user.setUsername(newUsername);
                }
                if (!StringUtils.isNoneEmpty(newPassword) && !user.getPassword().equals(newPassword)) {
                    user.setPassword(newPassword);
                }
            }
            User updatedAdmin = userRepository.update(user);
            userRepository.commitTransaction();
            return mapToUserResponseDto(updatedAdmin, null);
        } catch (Exception e) {
            userRepository.rollbackTransaction();
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        try {
            MyValidator.validate(registrationDto);
            userRepository.startTransaction();
            if (registrationDto.role() == Role.ADMIN) {
                throw new NotAllowedException("can not register new admin");
            }
            try {
                userRepository.findByUsername(registrationDto.username());
            } catch (Exception e) {
                User user;
                String code = null;

                if (registrationDto.role() == Role.STUDENT) {
                    Student student = new Student();
                    student.setFirstName(registrationDto.firstName());
                    student.setLastName(registrationDto.lastName());
                    student.setEmail(registrationDto.email());
                    student.setRole(registrationDto.role());
                    student.setUsername(registrationDto.username());
                    student.setPassword(registrationDto.password());
                    student.setStatus(UserStatus.PENDING_APPROVAL);

                    String studentCode = CodeGenerator.generateUniqueCodeWithPrefix("STU");
                    student.setStudentCode(studentCode);
                    code = studentCode;
                    user = studentRepository.save(student);
                } else if (registrationDto.role() == Role.TEACHER) {
                    Teacher teacher = new Teacher();
                    teacher.setFirstName(registrationDto.firstName());
                    teacher.setLastName(registrationDto.lastName());
                    teacher.setEmail(registrationDto.email());
                    teacher.setRole(registrationDto.role());
                    teacher.setUsername(registrationDto.username());
                    teacher.setPassword(registrationDto.password());
                    teacher.setStatus(UserStatus.PENDING_APPROVAL);

                    String teacherCode = CodeGenerator.generateUniqueCodeWithPrefix("TEA");
                    teacher.setTeacherCode(teacherCode);
                    code = teacherCode;
                    user = teacherRepository.save(teacher);
                } else {
                    throw new InvalidInputException("roll is wrong");
                }
                userRepository.commitTransaction();
                return mapToUserResponseDto(user, code);
            }
        } catch (Exception e) {
            userRepository.rollbackTransaction();
            throw new RuntimeException(e.getMessage());
        }
        throw new InvalidInputException("try with different username");
    }

    @Override
    public UserResponseDto login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("username or password is incorrect"));
        if (!user.getPassword().equals(password)) {
            throw new InvalidInputException("username or password is incorrect");
        }
        if (user.getStatus() == UserStatus.PENDING_APPROVAL) {
            throw new NotAllowedException("user is in pending approval");
        }
        return mapToUserResponseDto(user, getCodeForUser(user));
    }

    private UserResponseDto mapToUserResponseDto(User user, String code) {
        return new UserResponseDto(
                user.getId(), user.getFirstName(), user.getLastName(),
                user.getStatus(), user.getEmail(), user.getRole(),
                user.getUsername(), user.getPassword(), code
        );
    }

    @Override
    public UserResponseDto confirmRegistration(Long userId) {
        try {
            userRepository.startTransaction();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User with id: " + userId + " not found"));
            if (user.getStatus() != UserStatus.PENDING_APPROVAL) {
                throw new NotAllowedException("user is not in PENDING_APPROVAL state");
            }
            user.setStatus(UserStatus.CONFIRMED);
            User updatedUser = userRepository.save(user);
            userRepository.commitTransaction();
            return mapToUserResponseDto(updatedUser, getCodeForUser(updatedUser));
        } catch (Exception e) {
            userRepository.rollbackTransaction();
            throw new RuntimeException(e.getMessage());
        }
    }

    private String getCodeForUser(User user) {
        if (user instanceof Student) {
            return ((Student) user).getStudentCode();
        } else if (user instanceof Teacher) {
            return ((Teacher) user).getTeacherCode();
        }
        return null;
    }

    @Override
    public UserResponseDto updateUser(Long userId, UserUpdateDto updateDto) {
        try {
            userRepository.startTransaction();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User with id: " + userId + " not found"));

            if (updateDto.role() == Role.ADMIN || user.getRole() == Role.ADMIN) {
                throw new NotAllowedException("can not change the roll from or to an admin");
            }
            if (updateDto.firstName() != null) {
                user.setFirstName(updateDto.firstName());
            }
            if (updateDto.lastName() != null) {
                user.setLastName(updateDto.lastName());
            }
            if (updateDto.email() != null) {
                if (!user.getEmail().equals(updateDto.email()) || userRepository.findByEmail(updateDto.email()).isPresent()) {
                    throw new InvalidInputException("email is in use");
                }
                user.setEmail(updateDto.email());
            }
            if (updateDto.status() != null) {
                user.setStatus(updateDto.status());
            }
            if (updateDto.role() != null) {
                if (!user.getRole().equals(updateDto.role())) {
                    UserRegistrationDto userRegistrationDto;
                    if (user.getRole().equals(Role.STUDENT)) {
                        userRegistrationDto = new UserRegistrationDto(user.getFirstName(), user.getLastName()
                                , user.getEmail(), Role.TEACHER, user.getUsername(), user.getPassword());
                        studentRepository.delete((Student) user);
                        userRepository.commitTransaction();
                        return registerUser(userRegistrationDto);
                    } else {
                        userRegistrationDto = new UserRegistrationDto(user.getFirstName(), user.getLastName()
                                , user.getEmail(), Role.STUDENT, user.getUsername(), user.getPassword());
                        teacherRepository.delete((Teacher) user);
                        userRepository.commitTransaction();
                        return registerUser(userRegistrationDto);
                    }
                }
            }
            userRepository.commitTransaction();
            return mapToUserResponseDto(userRepository.update(user), getCodeForUser(user));
        } catch (Exception e) {
            userRepository.rollbackTransaction();
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<UserResponseDto> searchUsers(UserSearchCriteria userSearchCriteria) {
        return userRepository.findUsersByCriteria(userSearchCriteria)
                .stream()
                .map(user -> mapToUserResponseDto(user, getCodeForUser(user)))
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return mapToUserResponseDto(user, getCodeForUser(user));
    }

    @Override
    public UserResponseDto getUserByCode(String code) {
        if (code.contains("TEA")) {
            Teacher teacherByTeacherCode = teacherRepository.findByTeacherCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("teacher not found"));
            return mapToUserResponseDto(teacherByTeacherCode, code);
        } else if (code.contains("STU")) {
            Student studentByStudentCode = studentRepository.findByStudentCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("student not found"));
            return mapToUserResponseDto(studentByStudentCode, code);
        } else {
            throw new InvalidInputException("code is invalid");
        }
    }
}

