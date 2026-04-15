package app.product.session08.controller;

import app.product.session08.model.dto.EmployeeDto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hr")
public class EmployeeController {

    /**
     * Hiển thị form thêm nhân viên
     */
    @GetMapping("/add-employee")
    public String showAddEmployeeForm(Model model) {
        if (!model.containsAttribute("employee")) {
            model.addAttribute("employee", new EmployeeDto());
        }
        return "employee-form";
    }

    @PostMapping("/add-employee")
    public String saveEmployee(
            @Valid @ModelAttribute("employee") EmployeeDto employee,
            BindingResult bindingResult,
            Model model) {

        // Kiểm tra nếu có lỗi validation
        if (bindingResult.hasErrors()) {
            // Thêm danh sách lỗi vào Model để Template có thể hiển thị
            model.addAttribute("errors", bindingResult.getFieldErrors());
            
            // Trả về form để HR thấy lỗi và dữ liệu vừa nhập
            return "employee-form";
        }

        // Nếu validation thành công
        try {
            // Chuyển hướng đến trang thành công
            return "redirect:/hr/success";

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Lỗi khi lưu dữ liệu: " + e.getMessage());
            return "employee-form";
        }
    }

    /**
     * Hiển thị trang thành công
     */
    @GetMapping("/success")
    public String showSuccess() {
        return "success";
    }
}
