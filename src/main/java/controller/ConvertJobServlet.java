package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bo.ConvertBO;

import jakarta.servlet.ServletException; 
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@WebServlet("/ConvertJobServlet")
public class ConvertJobServlet extends HttpServlet {
    private final ConvertBO convertBO = new ConvertBO();

    private final String UPLOAD_DIRECTORY_ROOT = "D:/pdf_converter_uploads/";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        
        // 1. Lấy dữ liệu từ Request Parameters (Dạng chuỗi phân tách bởi '|')
        String uploadToken = request.getParameter("uploadToken");
        String username = request.getParameter("username");
        
        String originalNamesStr = request.getParameter("originalNames");
        String fileNamesInFolderStr = request.getParameter("fileNamesInFolder");
        String fileSizesStr = request.getParameter("fileSizes");
        
        // Nếu thiếu dữ liệu cốt lõi, không thể tiếp tục
        if (uploadToken == null || username == null || originalNamesStr == null || fileNamesInFolderStr == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=missingdata");
            return;
        }
        System.out.println("Servlet: Received conversion request from user: " + username + " with token: " + uploadToken);
        
        // 2. Phân tích chuỗi thành danh sách
        List<String> originalNames = Arrays.asList(originalNamesStr.split("\\|"));
        List<String> fileNamesInFolder = Arrays.asList(fileNamesInFolderStr.split("\\|"));
        
        // Xử lý List File Size
        List<Long> fileSizes;
        try {
            fileSizes = Arrays.stream(fileSizesStr.split("\\|"))
                                .map(Long::parseLong)
                                .collect(Collectors.toList());
            
            // Đảm bảo số lượng file khớp nhau
            if (originalNames.size() != fileSizes.size() || originalNames.size() != fileNamesInFolder.size()) {
                 throw new IllegalArgumentException("Mismatched list sizes: " + originalNames.size() + " vs " + fileSizes.size());
            }

            // 3. Lặp qua các file và tạo Task cho từng file
            List<Integer> submittedTaskIds = IntStream.range(0, originalNames.size())
                .mapToObj(i -> {
                    try {
                        long fileSize = fileSizes.get(i);
                        String pdfFilePath = uploadToken + File.separator + fileNamesInFolder.get(i);
                        
                        // Gọi BO để lưu Task vào DB và đẩy vào Queue
                        return convertBO.submitConversionJob(
                            username, 
                            originalNames.get(i), 
                            pdfFilePath, 
                            fileSize
                        );
                    } catch (Exception e) {
                        // In lỗi ra console server
                        System.err.println("Failed to submit task for file: " + originalNames.get(i) + ". Error: " + e.getMessage());
                        return -1; // Đánh dấu thất bại
                    }
                })
                .filter(id -> id != -1) // Chỉ giữ lại các Task ID được tạo thành công
                .collect(Collectors.toList());
                
            
            // 4. Điều hướng tới trang kết quả
            // Truyền token làm ID phiên. Result.jsp sẽ dùng token để tìm tất cả các task liên quan.
            if (!submittedTaskIds.isEmpty()) {
                // ⭐ ĐIỀU HƯỚNG THÀNH CÔNG ⭐
                response.sendRedirect(request.getContextPath() + "/jsp/result.jsp?sessionToken=" + uploadToken);
            } else {
                // Không có Task nào được tạo thành công
                response.sendRedirect(request.getContextPath() + "/index.jsp?error=notasks&token=" + uploadToken);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Điều hướng đến trang lỗi nếu xử lý trên Server thất bại
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=taskfailure&msg=" + e.getMessage());
        }
    }
}