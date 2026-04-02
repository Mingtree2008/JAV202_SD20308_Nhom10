package controller;

import dao.UserDAO;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.AuthUtil;

import java.io.IOException;
import java.util.List;

@WebServlet("/user-manager")
public class UserServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Bắt buộc đăng nhập & Phải là Manager mới được xem danh sách nhân viên
        if (!AuthUtil.isAuthenticated(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!AuthUtil.isManager(request)) {
            response.getWriter().println("Bạn không có quyền quản lý nhân sự!");
            return;
        }

        String searchName = request.getParameter("searchName");
        String searchEmail = request.getParameter("searchEmail");
        String searchStatus = request.getParameter("searchStatus");

        int page = 1;
        int limit = 10;
        String pageStr = request.getParameter("page");
        if (pageStr != null && !pageStr.isEmpty()) {
            page = Integer.parseInt(pageStr);
        }
        int offset = (page - 1) * limit;

        List<User> list = userDAO.searchAndPaginateUsers(searchName, searchEmail, searchStatus, offset, limit);
        long totalRecords = userDAO.countSearchUsers(searchName, searchEmail, searchStatus);
        int totalPages = (int) Math.ceil((double) totalRecords / limit);

        request.setAttribute("users", list);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        
        request.setAttribute("searchName", searchName);
        request.setAttribute("searchEmail", searchEmail);
        request.setAttribute("searchStatus", searchStatus);

        request.getRequestDispatcher("/WEB-INF/views/user-list.jsp").forward(request, response);
    }
}