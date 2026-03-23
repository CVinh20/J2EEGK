package KiemTraGK.KT.config;

import KiemTraGK.KT.entity.Role;
import KiemTraGK.KT.entity.Student;
import KiemTraGK.KT.entity.Category;
import KiemTraGK.KT.entity.Course;
import KiemTraGK.KT.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Init roles
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role r = new Role(); r.setName("ADMIN"); return roleRepository.save(r);
        });
        Role studentRole = roleRepository.findByName("STUDENT").orElseGet(() -> {
            Role r = new Role(); r.setName("STUDENT"); return roleRepository.save(r);
        });

        // Init admin account
        if (!studentRepository.existsByUsername("admin")) {
            Student admin = Student.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@example.com")
                .provider("local")
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();
            studentRepository.save(admin);
        }

        // Init categories
        if (categoryRepository.count() == 0) {
            Category cat1 = new Category(); cat1.setName("Công nghệ thông tin");
            Category cat2 = new Category(); cat2.setName("Kinh tế");
            Category cat3 = new Category(); cat3.setName("Ngoại ngữ");
            categoryRepository.save(cat1);
            categoryRepository.save(cat2);
            categoryRepository.save(cat3);

            // Init sample courses
            if (courseRepository.count() == 0) {
                courseRepository.save(Course.builder().name("Lập trình Java").credits(3)
                    .lecturer("GS. Nguyễn Văn A").category(cat1)
                    .image("/images/java.png").build());
                courseRepository.save(Course.builder().name("Cơ sở dữ liệu").credits(3)
                    .lecturer("TS. Trần Thị B").category(cat1)
                    .image("/images/db.png").build());
                courseRepository.save(Course.builder().name("Mạng máy tính").credits(2)
                    .lecturer("ThS. Lê Văn C").category(cat1)
                    .image("/images/network.png").build());
                courseRepository.save(Course.builder().name("Kinh tế vi mô").credits(3)
                    .lecturer("PGS. Phạm Thị D").category(cat2)
                    .image("/images/micro.png").build());
                courseRepository.save(Course.builder().name("Tiếng Anh chuyên ngành").credits(2)
                    .lecturer("ThS. Hoàng Văn E").category(cat3)
                    .image("/images/english.png").build());
                courseRepository.save(Course.builder().name("Trí tuệ nhân tạo").credits(3)
                    .lecturer("GS. Võ Thị F").category(cat1)
                    .image("/images/ai.png").build());
                courseRepository.save(Course.builder().name("Phát triển Web").credits(3)
                    .lecturer("TS. Đặng Văn G").category(cat1)
                    .image("/images/web.png").build());
                courseRepository.save(Course.builder().name("Marketing số").credits(2)
                    .lecturer("ThS. Bùi Thị H").category(cat2)
                    .image("/images/marketing.png").build());
            }
        }
    }
}
