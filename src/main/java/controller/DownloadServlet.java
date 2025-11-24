package controller;

import model.dao.ConvertDAO;
import model.bean.ConversionTask;
import model.bean.TaskStatus;

import java.io.*;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.sql.SQLException;
import java.nio.file.Files;
import java.util.UUID;

@WebServlet("/DownloadServlet")
public class DownloadServlet extends HttpServlet {
    private final ConvertDAO convertDAO = new ConvertDAO();
    
    // Phải khớp với đường dẫn gốc trong ConversionService
    private final String UPLOAD_DIRECTORY_ROOT = "D:/pdf_converter_uploads/";
    
    // Kích thước buffer cho việc copy file
    private static final int BUFFER_SIZE = 1024;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String sessionToken = request.getParameter("sessionToken");
        
        if (sessionToken == null || sessionToken.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing session token.");
            return;
        }

        try {
            // 1. Lấy danh sách các Task đã HOÀN THÀNH (FINISHED)
            List<ConversionTask> tasks = convertDAO.getTasksBySessionToken(sessionToken);
            
            // Lọc ra chỉ những file đã hoàn thành
            List<File> filesToZip = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.FINISHED)
                .map(t -> new File(UPLOAD_DIRECTORY_ROOT, t.getDocxFilePath()))
                .filter(File::exists)
                .toList();

            if (filesToZip.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "No finished files found for this session.");
                return;
            }

            // 2. Thiết lập Response Header cho file ZIP
            String zipFileName = "Converted_Files_" + sessionToken.substring(0, 8) + ".zip";
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + zipFileName + "\"");
            
            // 3. Tạo file ZIP và ghi vào Response Output Stream
            try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
                
                for (File docxFile : filesToZip) {
                    // Tên file trong ZIP (sử dụng Original Name để thân thiện hơn)
                    String originalName = getOriginalFileName(tasks, docxFile.getName());
                    String entryName = originalName.replace(".pdf", ".docx");
                    
                    ZipEntry zipEntry = new ZipEntry(entryName);
                    zos.putNextEntry(zipEntry);

                    // Copy file DOCX vào Zip Output Stream
                    Files.copy(docxFile.toPath(), zos);
                    
                    zos.closeEntry();
                }
            }

        } catch (SQLException e) {
            System.err.println("DB Error retrieving tasks for download: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error during file retrieval.");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred during zipping.");
        }
    }
    
    /**
     * Hàm phụ trợ để lấy tên file gốc từ Task List.
     */
    private String getOriginalFileName(List<ConversionTask> tasks, String docxFileNameInFolder) {
        // Docx file name là: [original_name]_[task_id].docx
        // Tìm Task tương ứng để lấy original_name
        return tasks.stream()
                .filter(t -> t.getDocxFilePath() != null && t.getDocxFilePath().endsWith(docxFileNameInFolder))
                .findFirst()
                .map(t -> t.getOriginalName())
                .orElse("Downloaded_File_" + UUID.randomUUID().toString().substring(0, 8) + ".docx");
    }
}