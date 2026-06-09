package com.examplanner.service;

import com.examplanner.dto.CreateUserRequest;
import com.examplanner.dto.RoleUpdateRequest;
import com.examplanner.dto.UserResponse;
import com.examplanner.entity.Invigilator;
import com.examplanner.entity.Role;
import com.examplanner.entity.Student;
import com.examplanner.entity.User;
import com.examplanner.exception.BadRequestException;
import com.examplanner.exception.ConflictException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.InvigilatorRepository;
import com.examplanner.repository.StudentRepository;
import com.examplanner.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final InvigilatorRepository invigilatorRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (request.role() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Admin creation is not allowed. Admin is built-in.");
        }
        validateUniqueUser(request.username(), request.email(), request.referenceCode(), request.role());
        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .email(request.email())
                .role(request.role())
                .enabled(true)
                .build();
        User saved = userRepository.save(user);
        attachRoleProfile(saved, request.role(), request.referenceCode(), request.department());
        log.info("Created user {} with role {}", saved.getUsername(), saved.getRole());
        return DtoMapper.toUserResponse(userRepository.findById(saved.getId()).orElseThrow());
    }

    @Transactional
    public UserResponse updateRole(Long userId, RoleUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Cannot modify the role of the built-in admin.");
        }
        if (request.role() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Cannot assign Admin role. Admin is built-in.");
        }
        if (user.getRole() == request.role()) {
            return DtoMapper.toUserResponse(user);
        }

        removeProfiles(user);
        user.setRole(request.role());
        userRepository.save(user);
        attachRoleProfile(user, request.role(), generatedReference(request.role(), user.getId()), "General");
        log.info("Updated role for user {} to {}", user.getUsername(), request.role());
        return DtoMapper.toUserResponse(userRepository.findById(userId).orElseThrow());
    }

    @Transactional
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllWithProfiles().stream().map(DtoMapper::toUserResponse).toList();
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Cannot delete the built-in admin user.");
        }
        removeProfiles(user);
        userRepository.delete(user);
        log.info("Deleted user {}", user.getUsername());
    }

    private void validateUniqueUser(String username, String email, String referenceCode, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }
        if (role == Role.ROLE_STUDENT) {
            requireReference(referenceCode, "Student code is required");
            if (studentRepository.existsByStudentCode(referenceCode)) {
                throw new ConflictException("Student code already exists");
            }
        }
        if (role == Role.ROLE_INVIGILATOR) {
            requireReference(referenceCode, "Employee code is required");
            if (invigilatorRepository.existsByEmployeeCode(referenceCode)) {
                throw new ConflictException("Employee code already exists");
            }
        }
    }

    private void attachRoleProfile(User user, Role role, String referenceCode, String department) {
        if (role == Role.ROLE_STUDENT) {
            requireReference(referenceCode, "Student code is required");
            Student student = studentRepository.save(Student.builder()
                    .user(user)
                    .studentCode(referenceCode)
                    .department(defaultDepartment(department))
                    .build());
            user.setStudentProfile(student);
            return;
        }
        if (role == Role.ROLE_INVIGILATOR) {
            requireReference(referenceCode, "Employee code is required");
            Invigilator invigilator = invigilatorRepository.save(Invigilator.builder()
                    .user(user)
                    .employeeCode(referenceCode)
                    .department(defaultDepartment(department))
                    .build());
            user.setInvigilatorProfile(invigilator);
        }
    }

    private void removeProfiles(User user) {
        studentRepository.findByUserUsername(user.getUsername()).ifPresent(studentRepository::delete);
        invigilatorRepository.findByUserUsername(user.getUsername()).ifPresent(invigilatorRepository::delete);
    }

    private void requireReference(String referenceCode, String message) {
        if (referenceCode == null || referenceCode.isBlank()) {
            throw new BadRequestException(message);
        }
    }

    private String defaultDepartment(String department) {
        return department == null || department.isBlank() ? "General" : department;
    }

    private String generatedReference(Role role, Long userId) {
        return role == Role.ROLE_STUDENT ? "STD-" + userId : "INV-" + userId;
    }
}
