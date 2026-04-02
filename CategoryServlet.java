package controller;

import java.io.IOException;
import java.util.Date;

import dao.CategoryDAO;
import entity.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/manager/category")
public class CategoryServlet extends HttpServlet {

    private final CategoryDAO dao = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Dùng req.getParameter chuẩn thay cho ParamUtil để tránh lỗi ngầm
        String action = req.getParameter("action");
        if (action == null || action.isEmpty()) {
            action = "list";
        }

        switch (action) {
            case "add":
                req.getRequestDispatcher("/WEB-INF/views/category-add.jsp").forward(req, resp);
                break;

            case "edit": 
                try {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Category cat = dao.findById(id);
                    if (cat == null) {
                        resp.sendRedirect(req.getContextPath() + "/manager/category");
                        return;
                    }
                    req.setAttribute("category", cat);
                    req.getRequestDispatcher("/WEB-INF/views/category-edit.jsp").forward(req, resp);
                } catch (Exception e) {
                    resp.sendRedirect(req.getContextPath() + "/manager/category");
                }
                break;

            case "delete": 
            
                try {
                    int id = Integer.parseInt(req.getParameter("id"));
                    dao.delete(id);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                resp.sendRedirect(req.getContextPath() + "/manager/category");
                break;

            default: // list
                req.setAttribute("categories", dao.findAll());
                req.getRequestDispatcher("/WEB-INF/views/category-list.jsp").forward(req, resp);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8"); 
        resp.setContentType("text/html;charset=UTF-8"); // Bắt buộc để hiện chữ lỗi Tiếng Việt

        try {
            String action = req.getParameter("action");

            if ("add".equals(action)) {
                // 1. Lấy dữ liệu trực tiếp bằng code chuẩn
                String typeName = req.getParameter("typeName");
                String describe = req.getParameter("describe");
                
                // Nếu checkbox được tick, nó sẽ gửi lên chữ "true"
                String statusStr = req.getParameter("status");
                boolean status = (statusStr != null && statusStr.equals("true"));

                // 2. Tạo đối tượng
                Category cat = new Category(typeName, new Date(), describe, status);
                
                // 3. Gọi DAO
                boolean isSuccess = dao.insert(cat);

                if (isSuccess) {
                    resp.sendRedirect(req.getContextPath() + "/manager/category");
                } else {
                    resp.getWriter().println("<h1 style='color:red;'>LỖI: THÊM VÀO DATABASE THẤT BẠI!</h1>");
                    resp.getWriter().println("<p>Có thể do trùng tên hoặc sai cấu trúc bảng SQL. Mở Console để xem nhé.</p>");
                }

            } else if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("typeId"));
                String typeName = req.getParameter("typeName");
                String describe = req.getParameter("describe");
                String statusStr = req.getParameter("status");
                boolean status = (statusStr != null && statusStr.equals("true"));

                Category cat = new Category(id, typeName, new Date(), describe, status);
                
                boolean isSuccess = dao.update(cat);
                
                if (isSuccess) {
                    resp.sendRedirect(req.getContextPath() + "/manager/category");
                } else {
                    resp.getWriter().println("<h1 style='color:red;'>LỖI: SỬA DATABASE THẤT BẠI!</h1>");
                }
            }
        } catch (Exception e) {
            // NẾU CÓ BẤT KỲ LỖI NGẦM NÀO, NÓ SẼ IN RA ĐÂY CHO BẠN BIẾT
            e.printStackTrace();
            resp.getWriter().println("<h1 style='color:red;'>PHÁT HIỆN LỖI CODE NGHIÊM TRỌNG!</h1>");
            resp.getWriter().println("<p>Chi tiết lỗi: <b>" + e.toString() + "</b></p>");
            resp.getWriter().println("<p>Nếu bạn thấy lỗi <i>NoSuchMethodException</i> hay <i>Category()</i>, nghĩa là file Category.java của bạn chưa có Constructor đúng.</p>");
        }
    }
}