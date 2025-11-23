package controller;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/UploadServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1,   // 1 MB
    maxFileSize = 1024 * 1024 * 50,        // 50 MB
    maxRequestSize = 1024 * 1024 * 250     // 250 MB
)
public class UploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final String UPLOAD_DIRECTORY_ROOT = "D:/pdf_converter_uploads/";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String uploadToken = request.getParameter("uploadToken");

        if (uploadToken == null || uploadToken.isEmpty()) {
            sendJsonResponse(out, "error", "Missing upload token.", null);
            return;
        }

        try {
            // Danh sách file nhận được
            Collection<Part> parts = request.getParts();
            List<String> savedFiles = new ArrayList<>();

            // Tạo thư mục theo token
            File uploadDir = new File(UPLOAD_DIRECTORY_ROOT + File.separator + uploadToken);

            if (!uploadDir.exists()) uploadDir.mkdirs();

            for (Part part : parts) {

                if (!"file".equals(part.getName()) || part.getSize() == 0)
                    continue;

                String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString();

                if (!originalName.toLowerCase().endsWith(".pdf")) {
                    sendJsonResponse(out, "error", "Invalid file type: " + originalName, null);
                    return;
                }

                // Đổi tên file
                String ext = originalName.substring(originalName.lastIndexOf("."));
                String newFileName = UUID.randomUUID().toString() + ext;

                // Đường dẫn final
                String filePath = uploadDir.getAbsolutePath() + File.separator + newFileName;

                // Ghi file
                part.write(filePath);

                savedFiles.add(newFileName);
            }

            sendJsonResponse(out, "success", "Uploaded " + savedFiles.size() + " file(s).", savedFiles);

        } catch (Exception e) {
            e.printStackTrace();
            sendJsonResponse(out, "error", "Upload failed: " + e.getMessage(), null);
        }
    }

    private void sendJsonResponse(PrintWriter out, String status, String message, List<String> fileNames) {
        StringBuilder json = new StringBuilder();

        json.append("{");
        json.append("\"status\":\"").append(status).append("\",");
        json.append("\"message\":\"").append(message.replace("\"", "\\\"")).append("\",");

        if (fileNames != null) {
            json.append("\"files\":[");
            for (int i = 0; i < fileNames.size(); i++) {
                json.append("\"").append(fileNames.get(i)).append("\"");
                if (i < fileNames.size() - 1) json.append(",");
            }
            json.append("]");
        } else {
            json.append("\"files\":[]");
        }

        json.append("}");

        out.print(json.toString());
        out.flush();
    }
}
