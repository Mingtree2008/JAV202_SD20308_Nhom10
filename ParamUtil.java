package utils;

import jakarta.servlet.http.HttpServletRequest;

public class ParamUtil {

    // Lấy chuỗi, nếu null thì trả về giá trị mặc định
    public static String getString(HttpServletRequest request, String paramName, String defaultValue) {
        String value = request.getParameter(paramName);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }

    // Lấy số nguyên, nếu lỗi trả về giá trị mặc định
    public static int getInt(HttpServletRequest request, String paramName, int defaultValue) {
        String value = request.getParameter(paramName);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                System.out.println("Lỗi parse int tại tham số: " + paramName);
            }
        }
        return defaultValue;
    }

    // Lấy boolean (thường dùng cho checkbox hoặc trạng thái)
    public static boolean getBoolean(HttpServletRequest request, String paramName, boolean defaultValue) {
        String value = request.getParameter(paramName);
        if (value != null && !value.trim().isEmpty()) {
            // "true", "on", "yes", "1" sẽ tính là true
            value = value.toLowerCase().trim();
            return value.equals("true") || value.equals("on") || value.equals("1") || value.equals("yes");
        }
        return defaultValue;
    }
}