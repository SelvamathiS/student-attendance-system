package com.example.StudentAttendenceSystem.Security;

import com.example.StudentAttendenceSystem.Model.Student;
import com.example.StudentAttendenceSystem.Reposistory.StudentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Read from environment variables; nothing is stored in the code
    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;
    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;
    @Value("${TEACHER_EMAIL:}")
    private String teacherEmail;
    @Value("${TEACHER_PASSWORD:}")
    private String teacherPassword;

    private String adminHash;
    private String teacherHash;

    @PostConstruct
    void init() {
        // Encode once at startup. If a variable is missing, that account is disabled.
        if (!adminEmail.isBlank() && !adminPassword.isBlank()) {
            adminHash = passwordEncoder.encode(adminPassword);
        }
        if (!teacherEmail.isBlank() && !teacherPassword.isBlank()) {
            teacherHash = passwordEncoder.encode(teacherPassword);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        if (adminHash != null && adminEmail.equalsIgnoreCase(email)) {
            return User.withUsername(adminEmail)
                    .password(adminHash)
                    .roles("ADMIN")
                    .build();
        }

        if (teacherHash != null && teacherEmail.equalsIgnoreCase(email)) {
            return User.withUsername(teacherEmail)
                    .password(teacherHash)
                    .roles("TEACHER")
                    .build();
        }

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return User.withUsername(student.getEmail())
                .password(student.getPassword())
                .roles(student.getRole())
                .build();
    }
}