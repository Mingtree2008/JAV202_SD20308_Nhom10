package filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.AuthUtil;

public class AuthFilter implements Filter {

    private static final String[] PUBLIC_URLS = { "/login", "/logout" };

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        // 1. Cho phép tài nguyên tĩnh (css, js, ảnh)
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Cho phép vào trang Đăng nhập / Đăng xuất thoải mái
        for (String pub : PUBLIC_URLS) {
            if (path.startsWith(pub)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 3. KIỂM TRA ĐĂNG NHẬP: Chưa đăng nhập -> Đuổi ra trang Login
        if (!AuthUtil.isAuthenticated(request)) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // 4. PHÂN QUYỀN URL: 
        // Bất kỳ đường dẫn nào bắt đầu bằng "/manager/" (vd: Quản lý danh mục) đều BẮT BUỘC PHẢI LÀ ADMIN
        if (path.startsWith("/manager/") && !AuthUtil.isManager(request)) {
            // Nếu là Staff (nhân viên) cố tình gõ link này -> Chặn lại báo lỗi 403
            response.setContentType("text/html; charset=UTF-8");
            response.getWriter().println("<h1>Lỗi 403: Bạn là Nhân viên, không có quyền truy cập trang Quản lý Danh mục!</h1>");
            response.getWriter().println("<a href='" + contextPath + "/drink-manager'>Quay lại trang Đồ uống</a>");
            return;
        }

        // Nếu hợp lệ hết thì cho đi tiếp
        chain.doFilter(request, response);
    }

    @Override public void init(FilterConfig config) {}
    @Override public void destroy() {}
}