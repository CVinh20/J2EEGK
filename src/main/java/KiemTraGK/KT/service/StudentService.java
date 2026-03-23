package KiemTraGK.KT.service;

import KiemTraGK.KT.entity.Role;
import KiemTraGK.KT.entity.Student;
import KiemTraGK.KT.repository.RoleRepository;
import KiemTraGK.KT.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Student register(String username, String rawPassword, String email) {
        if (studentRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username đã tồn tại!");
        }
        if (studentRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email đã tồn tại!");
        }

        Role studentRole = roleRepository.findByName("STUDENT")
            .orElseThrow(() -> new RuntimeException("Role STUDENT not found"));

        Student student = Student.builder()
            .username(username)
            .password(passwordEncoder.encode(rawPassword))
            .email(email)
            .provider("local")
            .roles(new HashSet<>(Set.of(studentRole)))
            .build();

        return studentRepository.save(student);
    }

    public Student findByUsername(String username) {
        return studentRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Student not found"));
    }
}
