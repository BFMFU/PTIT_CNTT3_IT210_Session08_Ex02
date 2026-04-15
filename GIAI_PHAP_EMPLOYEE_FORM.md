# GIẢI PHÁP HOÀN CHỈNH - Employee Management Form Error Handling

## Tóm Tắt Vấn Đề & Giải Pháp

### Vấn Đề Cũ
- HR nhập tuổi 16 → Hệ thống hiển thị trang trắng "400 Bad Request"
- Dữ liệu nhập bị mất, HR bối rối

### Giải Pháp
- Thêm validation annotations vào EmployeeDto
- Cải thiện error handling trong EmployeeController
- Tạo Thymeleaf template hiển thị lỗi trực tiếp trên form (màu đỏ)

---

## Phần 1: Phân Tích Chi Tiết

Xem file: **PHAN_TICH_400_BAD_REQUEST.md**

Âm nhân chính:
1. DTO thiếu @Min(18) @Max(60) @Email validation annotations
2. Model không cung cấp error list cho template
3. Không có Exception Handler

---

## Phần 2: Thực Thi - Các File Tạo/Sửa

### 1. EmployeeDto.java (File tạo mới)
📍 `src/main/java/app/product/session08/model/dto/EmployeeDto.java`

Validation annotations thêm:
```java
@Min(value = 18, message = "Tuổi phải từ 18 trở lên")
@Max(value = 60, message = "Tuổi không được vượt quá 60")
private int age;

@Email(message = "Email không hợp lệ")
private String email;
```

### 2. EmployeeController.java (File sửa)
📍 `src/main/java/app/product/session08/controller/EmployeeController.java`

Các cải thiện:
- Kiểm tra `bindingResult.hasErrors()` → return "employee-form"
- Pass error list vào Model: `model.addAttribute("errors", bindingResult.getFieldErrors())`
- Thêm GET endpoint để hiển thị form trống
- Try-catch cho database errors

### 3. employee-form.html (File tạo mới)
📍 `src/main/webapp/WEB-INF/views/employee-form.html`

Hiển thị lỗi validation:
```html
<!-- Input age -->
<input type="number" id="age" th:field="*{age}"
       th:class="${#fields.hasErrors('age') ? 'error-input' : ''}"
       min="18" max="60">
       
<!-- Lỗi age -->
<span class="error-message" th:if="${#fields.hasErrors('age')}" 
      th:errors="*{age}"></span>
```

Khi HR nhập tuổi 16:
- Input có class="error-input" (border đỏ, background nhạt)
- Thông báo lỗi "Tuổi phải từ 18 trở lên" tự động hiển thị màu đỏ
- Dữ liệu vừa nhập được giữ lại trong form

### 4. success.html (File tạo mới)
📍 `src/main/webapp/WEB-INF/views/success.html`

Trang xác nhận thêm nhân viên thành công

---

## Dòng Thời Gian Xử Lý (Sau Fix)

```
HR nhập: age=16, email="test@example.com"
          ↓
Submit POST /hr/add-employee
          ↓
Spring Validation: @Min(18) FAILS
          ↓
BindingResult capture error
          ↓
Controller: bindingResult.hasErrors() = true
          ↓
Model add: errors, employee object
          ↓
Return: "employee-form" (Thymeleaf render)
          ↓
HTML render:
  - age input: class="error-input" (border đỏ)
  - Error span: "Tuổi phải từ 18 trở lên" (text đỏ)
  - Các field khác giữ value cũ
          ↓
HR nhìn thấy form + lỗi cụ thể
HR fix lỗi: age=25
HR gửi lại → Success!
```

---

## So Sánh Trước/Sau

| Senarion | Trước | Sau |
|----------|-------|-----|
| HR nhập age=16 | Trang trắng 400 Error | Form với lỗi màu đỏ |
| HR nhập email sai | Trang trắng 400 Error | Form với lỗi căn chỉnh |
| HR nhập hợp lệ | Redirect success | Redirect success |
| Dữ liệu HR nhập | Mất hết | Giữ lại trong form |

---

## File Cũ Cần Xóa

Các file từ bài tập trước (address validation) không còn cần thiết:

1. PHAN_TICH_VAN_DE.md (bài tập trước)
2. GIAI_PHAP_HOAN_CHINH.md (bài tập trước)
3. src/main/java/app/product/session08/model/dto/AddressDto.java (không dùng)
4. src/main/java/app/product/session08/controller/UserController.java (API cũ)

---

## Kết Luận

Giải pháp áp dụng:
✓ Bean Validation (JSR 380) trên DTO level
✓ Proper error handling trong controller
✓ Thymeleaf template display validation errors
✓ User experience cải thiện: HR nhìn thấy lỗi cụ thể, dữ liệu không bị mất
