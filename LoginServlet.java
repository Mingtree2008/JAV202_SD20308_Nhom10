package controller;

import java.io.IOException;

import dao.UserDAO;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.AuthUtil;
import utils.ParamUtil;

@WebServlet({"/login", "/logout"})
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String uri = request.getRequestURI();
        
        // Nếu người dùng gọi URL /logout
        if (uri.endsWith("/logout")) {
            AuthUtil.clear(request);
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        // Hiển thị trang đăng nhập
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Lấy dữ liệu từ form login (chú ý: name trong file jsp phải là "email")
        String email = ParamUtil.getString(request, "email", "");
        String password = ParamUtil.getString(request, "password", "");

        // Gọi DAO lấy User từ Database
        User user = userDAO.findByEmail(email);

        // Kiểm tra tài khoản và mật khẩu
        if (user == null || !user.getPassword().equals(password)) {
            request.setAttribute("error", "Email hoặc mật khẩu không đúng!");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        // Kiểm tra trạng thái tài khoản (status = 0 là bị khóa)
        if (!user.isStatus()) {
            request.setAttribute("error", "Tài khoản của bạn đã bị khóa!");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        // Đăng nhập thành công -> Lưu session
        AuthUtil.setUser(request, user);

        // Phân quyền chuyển hướng
        if ("admin".equalsIgnoreCase(user.getRole())) {
            // Nếu là admin -> vào trang quản lý
            response.sendRedirect(request.getContextPath() + "/drink-manager"); 
        } else {
            // Nếu là nhân viên (staff) -> vào trang bán hàng/danh sách
            response.sendRedirect(request.getContextPath() + "/drink-manager"); 
        }
    }
}