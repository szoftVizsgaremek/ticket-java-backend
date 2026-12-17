package com.example.ticketsystem.service;

import java.time.Instant;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ticketsystem.dto.request.CreateUserRequest;
import com.example.ticketsystem.dto.request.UpdateUserRequest;
import com.example.ticketsystem.dto.response.UserResponse;
import com.example.ticketsystem.dto.response.UserSummary;
import com.example.ticketsystem.exception.BadRequestException;
import com.example.ticketsystem.exception.ConflictException;
import com.example.ticketsystem.exception.ForbiddenException;
import com.example.ticketsystem.model.AuditAction;
import com.example.ticketsystem.model.Roles;
import com.example.ticketsystem.model.User;
import com.example.ticketsystem.policy.PasswordPolicy;
import com.example.ticketsystem.policy.UserPermissions;
import com.example.ticketsystem.repository.UserRepository;
import com.example.ticketsystem.util.TextRules;

@Service 
@Transactional (readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final AuditService auditService;
    private final SessionStore sessionStore;
    private final PasswordPolicy passwordPolicy;

    public UserService(UserRepository userRepository, AuditService auditService, SessionStore sessionStore, PasswordPolicy passwordPolicy) {
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.sessionStore = sessionStore;
        this.passwordPolicy = passwordPolicy;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getUsername(),
            user.getBirthDate(),
            user.getRole(),
            user.getJobTitle(),
            user.isActive(),
            user.getEmail()
        );
    }
    public UserResponse toResponseFor(User viewer, User target) {
        if (Roles.isAdminOrAbove(viewer.getRole()) || viewer.getId().equals(target.getId()) ) {
            return toResponse(target);
        } else {

            return new UserResponse(
                target.getId(),
                target.getName(),
                target.getUsername(),
                null,
                target.getRole(),
                target.getJobTitle(),
                target.isActive(),
                null
        );}
    }

    public UserSummary toSummary(User user) {
        return new UserSummary(
            user.getId(),
            user.getName(),
            user.getUsername(),
            user.getJobTitle(),
            user.isActive()
        );
    }

    private void applyProfile(User user, UpdateUserRequest req) {
        if (req.name() != null) {
            user.setName(TextRules.require(req.name(), 100, "Name"));
        }
        if (req.email() != null) {
            user.setEmail(TextRules.require(req.email(), 255, "Email"));
        }
        if (req.jobTitle() != null) {
            user.setJobTitle(TextRules.require(req.jobTitle(), 100, "Job title"));
        }
        if (req.birthDate() != null) {
            user.setBirthDate(req.birthDate());
        }
    }


    // Maybe would look better in PaswordPoilicy.java
    private void requireCurrentPassword(User user, String currentPassword) {
    if (!passwordPolicy.matches(currentPassword, user.getHash())) {
        throw new BadRequestException("Current password is incorrect");
    }
}
    private void applyPassword(User user, String newPassword, boolean selfChange) {
        if (passwordPolicy.matches(newPassword, user.getHash())) {
            throw new BadRequestException("New password can't match previous password");
        }
        user.setHash(passwordPolicy.hash(newPassword));
        user.setPasswordChangedAt(selfChange ? Instant.now() : null);
    }

    @Transactional 
    public UserResponse create(CreateUserRequest req, User caller) {
        if (
                req.name() == null || req.name().isBlank() ||
                req.username() == null || req.username().isBlank() ||
                req.email() == null || req.email().isBlank() ||
                req.password() == null || req.password().isBlank() ||
                req.jobTitle() == null || req.jobTitle().isBlank() ||
                req.birthDate() == null
            ) {
            throw new BadRequestException("Missing required fields");
        }

        boolean callerIsSuperAdmin = Roles.SUPERADMIN.equals(caller.getRole());
        String role = (req.role() == null) ? Roles.USER : req.role();

        if(!Roles.isValid(role)) {
            throw new BadRequestException("Invalid role");
        }

        if(!callerIsSuperAdmin && !Roles.USER.equals(role)) {
            throw new ForbiddenException("Forbidden");
        }

        String name = TextRules.require(req.name(), 100, "Name");
        String username = TextRules.require(req.username(), 50, "Username");
        String jobtitle = TextRules.require(req.jobTitle(), 100, "Job title");
        String email = TextRules.require(req.email(), 255, "Email");
        String hash = passwordPolicy.hash(req.password());

        User user = new User(name, username, hash, req.birthDate(), role, jobtitle, email);

        try {
            User saved = userRepository.save(user);
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Username and/or email already exists");
        }
    }

    @Transactional 
    public UserResponse update(Long targetId, UpdateUserRequest req, User caller) {
        User user = userRepository.findActiveOrThrow(targetId);
        String callerRole = caller.getRole();
        String targetRole = user.getRole();
        String currentJobTitle = user.getJobTitle();
        String currentEmail = user.getEmail();
        boolean callerIsSelf = targetId.equals(caller.getId());

        AuditAction passwordReset = null;
        AuditAction passwordChanged = null;
        AuditAction roleChanged = null;
        

        if(Roles.SUPERADMIN.equals(callerRole)) {
            
            applyProfile(user, req);

            if (req.password() != null) {
                requireCurrentPassword(user, user.getHash());
                if (!passwordPolicy.matches(req.currentPassword(), user.getHash())) {
                    throw new BadRequestException("Current password is incorrect");
                }
                applyPassword(user, req.password(), callerIsSelf);
                if (callerIsSelf) {
                    passwordChanged = AuditAction.PASSWORD_CHANGED;
                } else {
                    passwordReset = AuditAction.PASSWORD_RESET;
                }
                    
            }
            if (req.role() != null ) {
                if (Roles.isValid(req.role())) {
                    user.setRole(req.role());
                    roleChanged = AuditAction.ROLE_CHANGED;
                } else {
                    throw new BadRequestException("Role doesn't exist");
                }
            }
        } else if (callerIsSelf) {
            if (
                    req.name() != null && !req.name().isBlank() ||
                    req.email() != null && !req.email().isBlank() ||
                    req.role() != null && !req.role().isBlank() ||
                    req.jobTitle() != null && !req.jobTitle().isBlank() ||
                    req.birthDate() != null
                ) {
                throw new ForbiddenException("Forbidden");
            }

            if (req.password() != null) {
                requireCurrentPassword(user, user.getHash());
                applyPassword(user, req.password(), true);
                passwordChanged = AuditAction.PASSWORD_CHANGED; 
            }
            
        } else if(UserPermissions.canManage(caller, user)) {
            if (req.role() != null) {
                throw new ForbiddenException("Forbidden");    
            }
            
            applyProfile(user, req);
            
            if (req.password() != null) {
                applyPassword(user, req.password(), false);
                passwordReset = AuditAction.PASSWORD_RESET;
            }
        } else {
            throw new ForbiddenException("Forbidden");
        }

        try {
            userRepository.saveAndFlush(user);    
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Email already exists");
        }

        if (!currentEmail.equals(user.getEmail())) {
            auditService.log(caller, user, AuditAction.EMAIL_CHANGED, null);
        }
        if (!currentJobTitle.equals(user.getJobTitle())) {
            String details = String.format("%s -> %s", currentJobTitle, user.getJobTitle());
            auditService.log(caller, user, AuditAction.JOB_TITLE_CHANGED, details);
        }
        
        if (passwordChanged != null) {
            auditService.log(caller, user, passwordChanged, null);
        }

        if (passwordReset != null) {
            auditService.log(caller, user, passwordReset, null);
            sessionStore.invalidateAllForUser(targetId);
        }

        if (roleChanged != null && !targetRole.equals(user.getRole())) {
            String details = String.format("%s -> %s", targetRole, user.getRole());
            auditService.log(caller, user, roleChanged, details);
        }
        return toResponse(user);
    }

    @Transactional 
    public void deactivate(Long targetId, User caller) {
        User user = userRepository.findActiveOrThrow(targetId);
        if (!UserPermissions.canManage(caller, user)) {
            throw new ForbiddenException("Forbidden");
        }
        user.setActive(false);
        userRepository.save(user);
        auditService.log(caller, user, AuditAction.USER_DEACTIVATED, null);
        sessionStore.invalidateAllForUser(targetId);
    }

    @Transactional 
    public void reactivate(Long targetId, User caller) {
        User user = userRepository.findOrThrow(targetId);

        if (!UserPermissions.canManage(caller, user)) {
            throw new ForbiddenException("Forbidden");
        }

        user.setActive(true);
        user.setPasswordChangedAt(null);
        userRepository.save(user);
        auditService.log(caller, user, AuditAction.USER_REACTIVATED, null);
    }

    public List<UserResponse> listAll(User viewer) {
        return userRepository.findAllByActiveTrueOrderByNameAsc()
            .stream()
            .map(user -> toResponseFor(viewer, user))
            .toList();
    }

    public UserResponse getById(Long id, User viewer) {
        User user = userRepository.findOrThrow(id);
        return toResponseFor(viewer ,user);
    }
}