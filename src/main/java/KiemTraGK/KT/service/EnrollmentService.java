package KiemTraGK.KT.service;

import KiemTraGK.KT.entity.*;
import KiemTraGK.KT.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Enrollment enroll(String username, Long courseId) {
        Student student = studentRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new IllegalStateException("Bạn đã đăng ký học phần này rồi!");
        }

        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .enrollDate(LocalDate.now())
            .build();

        return enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getMyEnrollments(String username) {
        Student student = studentRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return enrollmentRepository.findByStudent(student);
    }

    public boolean isEnrolled(String username, Long courseId) {
        return studentRepository.findByUsername(username)
            .map(student -> courseRepository.findById(courseId)
                .map(course -> enrollmentRepository.existsByStudentAndCourse(student, course))
                .orElse(false))
            .orElse(false);
    }
}
