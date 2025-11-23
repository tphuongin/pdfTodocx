package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@WebServlet("/CleanUploadServlet")
public class CleanUploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "D:/pdf_converter_uploads/";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String token = request.getParameter("token");
        response.setContentType("text/plain");

        if (token != null && !token.trim().isEmpty()) {
            // ⭐ Đảm bảo token được dọn dẹp (recursive clean)
            boolean success = cleanUploadedFolder(token);
            
            if (success) {
                response.getWriter().write("CLEANUP_SUCCESS");
            } else {
                // Nếu thất bại, có thể là do file bị khóa/quyền truy cập
                response.getWriter().write("CLEANUP_FAILED: Failed to delete directory or files within. Check server logs for details.");
            }
        } else {
            response.getWriter().write("ERROR: Missing token.");
        }
    }

    // ⭐⭐⭐ HÀM CHÍNH (Đã Tách) ⭐⭐⭐
    public boolean cleanUploadedFolder(String token) {
        // D:/pdf_converter_uploads/token_UUID
        File folder = new File(UPLOAD_DIR + File.separator + token); 
        System.out.println(folder);

        if (!folder.exists()) {
            return true; // Coi như thành công nếu thư mục không tồn tại
        }
        
        return deleteDirectory(folder);
    }
    
    // ⭐⭐⭐ HÀM XÓA ĐỆ QUY (Mới) ⭐⭐⭐
    private boolean deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    // Gọi đệ quy để xóa nội dung con trước
                    boolean success = deleteDirectory(child);
                    if (!success) return false;
                }
            }
        }
        // Cuối cùng, xóa thư mục rỗng hoặc file hiện tại
        return dir.delete();
    }
}