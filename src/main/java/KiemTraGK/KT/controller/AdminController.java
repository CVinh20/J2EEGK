package KiemTraGK.KT.controller;

import KiemTraGK.KT.entity.Category;
import KiemTraGK.KT.entity.Course;
import KiemTraGK.KT.repository.CategoryRepository;
import KiemTraGK.KT.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final CourseService courseService;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("courses", courseService.getCourses(0, 100, "").getContent());
        return "admin/dashboard";
    }

    @GetMapping("/courses")
    public String listCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword,
            Model model) {
        var coursePage = courseService.getCourses(page, 10, keyword);
        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursePage.getTotalPages());
        model.addAttribute("keyword", keyword);
        return "admin/courses";
    }

    @GetMapping("/courses/new")
    public String newCourseForm(Model model) {
        model.addAttribute("course", new Course());
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "admin/course-form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(
            @ModelAttribute Course course,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            RedirectAttributes redirectAttributes) {
        try {
            if (categoryId != null) {
                categoryRepository.findById(categoryId).ifPresent(course::setCategory);
            }
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = courseService.saveImage(imageFile);
                course.setImage(imageUrl);
            }
            courseService.save(course);
            redirectAttributes.addFlashAttribute("success", "Lưu học phần thành công!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi upload ảnh: " + e.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/courses/edit/{id}")
    public String editCourseForm(@PathVariable Long id, Model model) {
        Course course = courseService.findById(id);
        model.addAttribute("course", course);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/course-form";
    }

    @PostMapping("/courses/delete/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Đã xóa học phần!");
        return "redirect:/admin/courses";
    }
}
