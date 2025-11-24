package model.bo;

import model.dao.ConvertDAO;
import model.bean.TaskStatusSummary; 
import model.bean.User; 
import model.bean.TaskStatus;
import model.bean.ConversionTask; // Thêm import này

import java.sql.SQLException;
import java.util.List;
import java.util.Collections;

public class ConvertBO {
    private final ConvertDAO convertDAO = new ConvertDAO();

    // 1. PHƯƠNG THỨC TRUY VẤN TRẠNG THÁI: Cần cho JobStatusServlet
    public TaskStatusSummary getTaskStatusSummary(String sessionToken) throws SQLException {
        
        // Gọi DAO để lấy các giá trị count từ DB
        int total = convertDAO.countTotalTasks(sessionToken);
        int finished = convertDAO.countFinishedTasks(sessionToken);
        int failed = convertDAO.countFailedTasks(sessionToken);
        int processing = convertDAO.countProcessingTasks(sessionToken);
        int pending = convertDAO.countPendingTasks(sessionToken);
        
        // Kiểm tra logic để đảm bảo không có giá trị âm
        if (pending < 0) pending = 0; 
        
        // --- LOG KIỂM TRA TRẠNG THÁI ---
        System.out.println("BO: Task Status Summary for token " + sessionToken + " - Total: " + total + ", Finished: " + finished + ", Processing: " + processing + ", Pending: " + pending + ", Failed: " + failed);
        // ------------------------------

        // Trả về đối tượng tóm tắt trạng thái
        return new TaskStatusSummary(total, finished, processing, pending, failed);
    }
    
    // 2. PHƯƠNG THỨC SUBMIT JOB: Cần cho ConvertJobServlet (trả về Task ID)
    public int submitConversionJob(String username, String originalName, String pdfFilePath, long fileSize) throws SQLException {
        System.out.println("BO: Submitting conversion job for user: " + username + ", file: " + originalName);
        
        // Logic thực tế: Lưu Task vào DB và đẩy vào Queue
        return convertDAO.saveTaskAndEnqueue(username, originalName, pdfFilePath, fileSize); 
    }
    
    /**
     * ⭐ PHƯƠNG THỨC MỚI: Lấy tất cả Task của người dùng (Cần cho HistoryServlet)
     */
    public List<ConversionTask> getConversionHistory(String username) throws SQLException {
        if (username == null) {
            return Collections.emptyList();
        }
        // Gọi DAO để lấy lịch sử dựa trên username
        return convertDAO.getTasksByUsername(username); 
    }
}