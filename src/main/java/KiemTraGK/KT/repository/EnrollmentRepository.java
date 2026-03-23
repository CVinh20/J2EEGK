package KiemTraGK.KT.repository;

import KiemTraGK.KT.entity.Enrollment;
import KiemTraGK.KT.entity.Student;
import KiemTraGK.KT.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent(Student student);
    boolean existsByStudentAndCourse(Student student, Course course);
    List<Enrollment> findByStudentStudentId(Long studentId);
}
