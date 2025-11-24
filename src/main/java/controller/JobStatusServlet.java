package controller;

import model.bo.ConvertBO;
import model.bean.TaskStatus;
import model.bean.TaskStatusSummary;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/JobStatusServlet")
public class JobStatusServlet extends HttpServlet {
    // Sử dụng ConvertBO để truy vấn trạng thái từ DB
    private final ConvertBO convertBO = new ConvertBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // Phản hồi là văn bản thuần (Plain Text)
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();
        
        String sessionToken = request.getParameter("sessionToken");

        if (sessionToken == null || sessionToken.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write("STATUS:FAILED|Missing sessionToken.");
            return;
        }

        try {
            // Lấy thông tin tóm tắt trạng thái của tất cả các task thuộc token này
            TaskStatusSummary summary = convertBO.getTaskStatusSummary(sessionToken);
            
            // Xác định trạng thái tổng thể
            String overallStatus;
            String message;

            if (summary.getTotalTasks() == 0) {
                overallStatus = TaskStatus.NOT_FOUND.name();
                message = "No tasks found for this session.";
            } else if (summary.getFailedCount() > 0) {
                // Nếu có bất kỳ Task nào thất bại, hiển thị FAILED
                overallStatus = TaskStatus.FAILED.name();
                message = String.format("%d/%d files failed conversion.", 
                                        summary.getFailedCount(), summary.getTotalTasks());
            } else if (summary.getPendingCount() > 0 || summary.getProcessingCount() > 0) {
                // Nếu có Task đang chờ hoặc đang xử lý, hiển thị PROCESSING
                overallStatus = TaskStatus.PROCESSING.name();
                message = String.format("%d/%d files processed (Pending/Working).", 
                                        summary.getFinishedCount(), summary.getTotalTasks());
            } else {
                // Nếu Total > 0 và không có task nào thất bại, pending, hay đang xử lý, thì tất cả đã HOÀN THÀNH
                overallStatus = TaskStatus.FINISHED.name();
                message = String.format("%d/%d files processed.", 
                                        summary.getFinishedCount(), summary.getTotalTasks());
            }

            // Ghi phản hồi dưới dạng chuỗi PLAIN TEXT (ví dụ: STATUS:FINISHED|3/3 files processed.)
            out.write(String.format("STATUS:%s|%s", overallStatus, message));

        } catch (SQLException e) {
            System.err.println("Database error during status check for token: " + sessionToken + ". Error: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("STATUS:FAILED|Database error during status check.");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("STATUS:FAILED|Unexpected server error.");
        }
    }
}