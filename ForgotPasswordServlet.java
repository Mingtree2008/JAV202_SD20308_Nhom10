package controller;

import dao.UserDAO;
import entity.User;
import utils.EmailUtil; // Gọi class mà bạn vừa sửa
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    // Hiển thị form nhập Email
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }

    // Xử lý khi bấm nút "Gửi mật khẩu mới"
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        
        User user = userDAO.findByEmail(email);
        
        if (user != null) {
            // 1. Tạo mật khẩu ngẫu nhiên
            String newPassword = EmailUtil.generateRandomPassword();
            
            // 2. Cập nhật vào Database (Đã gọi hàm update viết thêm ở bài 2)
            user.setPassword(newPassword); 
            userDAO.update(user);
            
            // 3. Gửi Email (Hãy nhớ điền đúng email và app_password trong EmailUtil.java)
            EmailUtil.sendEmail(email, newPassword);
            
            request.setAttribute("successMessage", "Mật khẩu mới đã được gửi vào Email của bạn. Vui lòng kiểm tra hộp thư!");
        } else {
            request.setAttribute("errorMessage", "Email không tồn tại trong hệ thống!");
        }
        
        // Quay lại trang forgot password để hiển thị thông báo
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }
}