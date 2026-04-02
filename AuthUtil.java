    package utils;

    import entity.User;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpSession;

    public class AuthUtil {

        // Lưu User vào Session khi đăng nhập thành công
        public static void setUser(HttpServletRequest request, User user) {
            HttpSession session = request.getSession();
            session.setAttribute("USER", user);
        }

        // Lấy User đang đăng nhập
        public static User getUser(HttpServletRequest request) {
            HttpSession session = request.getSession();
            return (User) session.getAttribute("USER");
        }

        // Xóa Session khi đăng xuất
        public static void clear(HttpServletRequest request) {
            request.getSession().removeAttribute("USER");
        }

        // Kiểm tra xem đã đăng nhập chưa?
        public static boolean isAuthenticated(HttpServletRequest request) {
            return getUser(request) != null;
        }

        // Kiểm tra xem user có phải là Admin (Quản lý) không?
        public static boolean isManager(HttpServletRequest request) {
            User user = getUser(request);
            // Trong CSDL, role của bạn lưu là 'admin'
            return user != null && "admin".equalsIgnoreCase(user.getRole());
        }
    }