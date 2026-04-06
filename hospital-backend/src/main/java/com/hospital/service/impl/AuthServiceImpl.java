package com.hospital.service.impl;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.exception.*;
import com.hospital.repository.*;
import com.hospital.security.JwtUtils;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtils jwtUtils;

    @Override
    @Transactional
    public ApiResponse<String> register(RegisterRequest registerRequest) {
        try {
            if (userRepository.existsByEmail(registerRequest.getEmail())) {
                throw new EmailAlreadyExistsException("Error: Email is already in use!");
            }

            User user = new User();
            user.setFullName(registerRequest.getFullName());
            user.setEmail(registerRequest.getEmail());
            user.setPassword(encoder.encode(registerRequest.getPassword()));
            user.setPhone(registerRequest.getPhone() != null ? registerRequest.getPhone() : "");
            user.setProfilePicture(null);
            user.setEnabled(true);

            String roleStr = registerRequest.getRole().toUpperCase();
            RoleName roleName;
            try {
                roleName = RoleName.valueOf(roleStr);
            } catch(IllegalArgumentException e) {
                throw new BadRequestException("Invalid role specified");
            }

            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Error: Role is not found."));
            user.getRoles().add(role);

            User savedUser = userRepository.save(user);

            if (roleName == RoleName.PATIENT) {
                Patient patient = new Patient();
                patient.setUser(savedUser);
                patientRepository.save(patient);
            } else if (roleName == RoleName.DOCTOR) {
                Doctor doctor = new Doctor();
                doctor.setUser(savedUser);
                // Must assign to a default department logic
                Department dept = departmentRepository.findAll().stream().findFirst()
                     .orElseThrow(() -> new ResourceNotFoundException("Error: No department available. Please contact admin."));
                doctor.setDepartment(dept);
                doctorRepository.save(doctor);
            }

            return new ApiResponse<>(true, "User registered successfully!", null);
        } catch (Exception e) {
            logger.error("Registration error for email: {}", registerRequest.getEmail(), e);
            // Re-throw our custom exceptions, catch others
            if (e instanceof EmailAlreadyExistsException || 
                e instanceof ResourceNotFoundException || 
                e instanceof BadRequestException) {
                throw e;
            }
            throw new BadRequestException("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<JwtResponse> login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();    
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            JwtResponse jwtResponse = new JwtResponse(jwt, userDetails.getId(), user.getFullName(), userDetails.getUsername(), roles);
            return new ApiResponse<>(true, "Login successful", jwtResponse);
        } catch (BadCredentialsException e) {
            logger.warn("Login failed for email: {} - Invalid credentials", loginRequest.getEmail());
            throw new BadRequestException("Invalid email or password");
        } catch (AuthenticationException e) {
            logger.warn("Login failed for email: {} - {}", loginRequest.getEmail(), e.getMessage());
            throw new BadRequestException("Authentication failed: Invalid credentials");
        } catch (Exception e) {
            logger.error("Login error for email: {}", loginRequest.getEmail(), e);
            throw e;
        }
    }
}
