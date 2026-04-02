package controller;

import dao.UserDAO;
import entity.User;
import utils.EmailUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    
    // Hàm này để hiển thị form nhập email
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }

    // Hàm này xử lý khi nhấn nút "Cấp lại mật khẩu"
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        UserDAO userDAO = new UserDAO();
        
        User user = userDAO.findByEmail(email);
        
        if (user != null) {
            // 1. Tạo mật khẩu mới
            String newPass = EmailUtil.generateRandomPassword();
            
            // 2. Lưu vào DB (Nếu project của bạn có mã hóa MD5/Bcrypt thì nhớ mã hóa biến newPass trước khi gọi setPassword)
            user.setPassword(newPass); 
            userDAO.update(user);
            
            // 3. Gửi email
            EmailUtil.sendEmail(email, newPass);
            
            request.setAttribute("message", "Mật khẩu mới đã được gửi vào email của bạn!");
        } else {
            request.setAttribute("error", "Email không tồn tại trong hệ thống!");
        }
        
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }
}