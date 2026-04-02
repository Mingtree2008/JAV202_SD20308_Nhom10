package utils;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

public class FileUtil {

    /**
     * Upload file từ multipart request, lưu vào thư mục uploadDir
     * @return tên file đã lưu, hoặc null nếu không có file
     */
    public static String uploadFile(HttpServletRequest request, String partName, String uploadDir)
            throws IOException, Exception {

        Part filePart = request.getPart(partName);
        if (filePart == null || filePart.getSize() == 0) return null;

        String originalName = getFileName(filePart);
        if (originalName == null || originalName.isEmpty()) return null;

        String ext = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0) ext = originalName.substring(dotIndex);

        // Tên file duy nhất để tránh trùng
        String savedName = UUID.randomUUID().toString() + ext;

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        filePart.write(uploadDir + File.separator + savedName);
        return savedName;
    }

    /** Lấy tên file gốc từ Part header */
    private static String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition == null) return null;
        for (String token : contentDisposition.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return null;
    }
}