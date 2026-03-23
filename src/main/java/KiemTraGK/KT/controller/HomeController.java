package KiemTraGK.KT.controller;

import KiemTraGK.KT.entity.Course;
import KiemTraGK.KT.service.CourseService;
import KiemTraGK.KT.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @GetMapping({"/", "/home", "/courses"})
    public String home(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword,
            Model model,
            Authentication authentication) {

        Page<Course> coursePage = courseService.getCourses(page, 5, keyword);
        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursePage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalElements", coursePage.getTotalElements());

        // Page numbers for display
        if (coursePage.getTotalPages() > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(0, coursePage.getTotalPages() - 1)
                .boxed().collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        // Check enrolled courses for current student
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isStudent = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STUDENT"));
            model.addAttribute("isStudent", isStudent);
            if (isStudent) {
                List<Long> enrolledIds = enrollmentService.getMyEnrollments(authentication.getName())
                    .stream().map(e -> e.getCourse().getId()).collect(Collectors.toList());
                model.addAttribute("enrolledIds", enrolledIds);
            }
        }

        return "home";
    }
}
