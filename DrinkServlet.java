package controller;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.List;

import dao.DrinkDAO;
import entity.Drink;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig; // Thêm mới
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part; // Thêm mới
import utils.AuthUtil;

@WebServlet({"/drink-manager", "/drink-add", "/drink-edit", "/drink-delete"})
// Cấu hình để Servlet có thể nhận file (Multipart)
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 10,      // 10MB
    maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class DrinkServlet extends HttpServlet {

    private DrinkDAO drinkDAO = new DrinkDAO();
    // Tên thư mục chứa ảnh trong thư mục webapp
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // ... (Giữ nguyên logic doGet của bạn) ...
        // Lưu ý: Đoạn code doGet không thay đổi
        if (!AuthUtil.isAuthenticated(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String uri = request.getRequestURI();

        try {
            if (uri.endsWith("/drink-manager")) {
                String searchName   = request.getParameter("searchName");
                String searchType   = request.getParameter("searchType");
                String searchStatus = request.getParameter("searchStatus");
                List<Drink> list;
                boolean hasFilter = (searchName   != null && !searchName.trim().isEmpty())
                                 || (searchType   != null && !searchType.trim().isEmpty())
                                 || (searchStatus != null && !searchStatus.trim().isEmpty());
                if (hasFilter) {
                    list = drinkDAO.searchAndPaginate(searchName, searchType, searchStatus, 0, Integer.MAX_VALUE);
                } else {
                    list = drinkDAO.getAllDrinks();
                }
                request.setAttribute("drinks", list);
                request.setAttribute("searchName",   searchName);
                request.setAttribute("searchType",   searchType);
                request.setAttribute("searchStatus", searchStatus);
                request.getRequestDispatcher("/WEB-INF/views/drink-list.jsp").forward(request, response);
            }
            else if (uri.endsWith("/drink-add")) {
                request.getRequestDispatcher("/WEB-INF/views/drink-form.jsp").forward(request, response);
            }
            else if (uri.endsWith("/drink-edit")) {
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    int drinkId = Integer.parseInt(idStr);
                    Drink drink = drinkDAO.findById(drinkId);
                    request.setAttribute("drink", drink);
                    request.getRequestDispatcher("/WEB-INF/views/drink-form.jsp").forward(request, response);
                } else {
                    response.sendRedirect(request.getContextPath() + "/drink-manager");
                }
            }
            else if (uri.endsWith("/drink-delete")) {
                if (!AuthUtil.isManager(request)) {
                    response.getWriter().println("Bạn không có quyền xóa!");
                    return;
                }
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    drinkDAO.delete(Integer.parseInt(idStr));
                }
                response.sendRedirect(request.getContextPath() + "/drink-manager");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Lỗi: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setCharacterEncoding("UTF-8");

            if (!AuthUtil.isManager(request)) {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().println("<h2 style='color:red;'>Bạn không có quyền thao tác!</h2>");
                return;
            }

            // 1. Lấy các thông tin text bình thường
            String idStr     = request.getParameter("drinkId");
            String name      = request.getParameter("drinkName");
            String typeIdStr = request.getParameter("typeId");
            String costStr   = request.getParameter("cost");
            String describe  = request.getParameter("describe");
            
            // 2. Xử lý Upload File
            String imageName = ""; 
            // Lấy Part (file) từ input có name="imageFile" trong form
            Part filePart = request.getPart("imageFile"); 
            String submittedFileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

            if (submittedFileName != null && !submittedFileName.isEmpty()) {
                // Đường dẫn tuyệt đối đến thư mục uploads trong webapp
                String applicationPath = request.getServletContext().getRealPath("");
                String uploadFilePath = applicationPath + File.separator + UPLOAD_DIR;

                // Tạo thư mục nếu chưa tồn tại
                File uploadDir = new File(uploadFilePath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                // Đổi tên file để tránh trùng lặp: timestamp_filename
                imageName = System.currentTimeMillis() + "_" + submittedFileName;
                filePart.write(uploadFilePath + File.separator + imageName);
            } else {
                // Nếu không chọn file mới (Trường hợp UPDATE), giữ lại tên ảnh cũ từ trường ẩn
                imageName = request.getParameter("oldImageName");
            }

            // 3. Khởi tạo đối tượng và lưu Database
            int typeId      = Integer.parseInt(typeIdStr);
            BigDecimal cost = new BigDecimal(costStr);

            Drink drink = new Drink(typeId, name, cost, imageName, describe);

            if (idStr == null || idStr.isEmpty()) {
                drinkDAO.insert(drink);
            } else {
                drink.setDrinkId(Integer.parseInt(idStr));
                drinkDAO.update(drink);
            }

            response.sendRedirect(request.getContextPath() + "/drink-manager");

        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<h2>Có lỗi xảy ra: " + e.getMessage() + "</h2>");
        }
    }
}