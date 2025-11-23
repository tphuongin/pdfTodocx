package model.dao;

import model.bean.ConversionTask;
import model.bean.TaskStatus;
import util.DBConnection; 
import worker.WorkerMaster; // ⭐ BỔ SUNG: Import WorkerMaster để gửi thông báo

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConvertDAO {
    
    // DB: Tên bảng và SQL
    private static final String INSERT_TASK_SQL = 
        "INSERT INTO Conversion_Task (username, original_name, pdfFilePath, file_size, status) VALUES (?, ?, ?, ?, 'PENDING')";
    private static final String INSERT_QUEUE_SQL = 
        "INSERT INTO Conversion_Queue (task_id, status) VALUES (?, 'PENDING')";
    private static final String SELECT_TASKS_BY_SESSION_TOKEN_SQL = 
        "SELECT * FROM Conversion_Task WHERE pdfFilePath LIKE ?"; // Dùng cho result.jsp
    
    // ⭐ SQL cho Worker lấy Task (Sử dụng FOR UPDATE để khóa Task)
    private static final String LOCK_AND_GET_PENDING_TASK_SQL =
         "SELECT t.id, t.username, t.original_name, t.pdfFilePath, t.file_size, t.status, t.docxFilePath FROM Conversion_Task t JOIN Conversion_Queue q ON t.id = q.task_id " +
         "WHERE t.status = 'PENDING' AND q.status = 'PENDING' ORDER BY q.created_at ASC LIMIT 1 FOR UPDATE";
        
    private static final String UPDATE_TASK_STATUS_SQL = 
        "UPDATE Conversion_Task SET status = ?, docxFilePath = ? WHERE id = ?";
    private static final String DELETE_QUEUE_ITEM_SQL =
        "DELETE FROM Conversion_Queue WHERE task_id = ?";
    
    // Giả định có DBContext hoặc Connection Manager
    private Connection getConnection() throws SQLException {
        // ⭐ THAY THẾ bằng logic lấy Connection thực tế của bạn
        throw new UnsupportedOperationException("DB Connection not implemented.");
    }
    
    private ConversionTask mapResultSetToTask(ResultSet rs) throws SQLException {
        ConversionTask task = new ConversionTask();
        task.setId(rs.getInt("id"));
        task.setUsername(rs.getString("username"));
        task.setOriginalName(rs.getString("original_name"));
        task.setPdfFilePath(rs.getString("pdfFilePath"));
        task.setDocxFilePath(rs.getString("docxFilePath"));
        task.setFileSize(rs.getLong("file_size"));
        task.setStatus(TaskStatus.fromString(rs.getString("status")));
        return task;
    }
    
    /**
     * Lưu thông tin Task vào DB và đẩy Task ID vào Conversion_Queue (Sử dụng Transaction)
     */
    public int saveTaskAndEnqueue(String username, String originalName, String pdfFilePath, long fileSize) throws SQLException {
        int taskId = -1;
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction
            
            // 1. Ghi Task vào Conversion_Task
            try (PreparedStatement stmtTask = conn.prepareStatement(INSERT_TASK_SQL, Statement.RETURN_GENERATED_KEYS)) {
                stmtTask.setString(1, username);
                stmtTask.setString(2, originalName);
                stmtTask.setString(3, pdfFilePath);
                stmtTask.setLong(4, fileSize);
                stmtTask.executeUpdate();
                
                try (ResultSet rs = stmtTask.getGeneratedKeys()) {
                    if (rs.next()) {
                        taskId = rs.getInt(1);
                    } else {
                        throw new SQLException("DAO Error: Failed to get generated key for Conversion_Task.");
                    }
                }
            }
            
            // 2. Đẩy Task ID vào Conversion_Queue
            try (PreparedStatement stmtQueue = conn.prepareStatement(INSERT_QUEUE_SQL)) {
                stmtQueue.setInt(1, taskId);
                stmtQueue.executeUpdate();
            }
            
            conn.commit(); // Hoàn tất Transaction
            
            // ⭐ 3. Gửi thông báo TCP sau khi Task được commit thành công
            WorkerMaster.notifyWorkerForNewTask(); 
            
            return taskId;
            
        } catch (SQLException e) {
            if (conn != null) { conn.rollback(); }
            e.printStackTrace();
            throw e; 
        } finally {
            if (conn != null) { conn.setAutoCommit(true); conn.close(); }
        }
    }
    
    /**
     * ⭐ DÀNH CHO WORKER: Lấy Task đầu tiên đang chờ xử lý và khóa nó (Atomic Operation)
     */
    public ConversionTask getPendingTaskForWorker() throws SQLException {
        Connection conn = null;
        ConversionTask task = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 
            
            // 1. Lấy Task ID đầu tiên đang chờ xử lý và khóa hàng (FOR UPDATE)
            try (PreparedStatement ps = conn.prepareStatement(LOCK_AND_GET_PENDING_TASK_SQL);
                 ResultSet rs = ps.executeQuery()) {
                
                if (rs.next()) {
                    task = mapResultSetToTask(rs);
                }
            }
            
            if (task != null) {
                // 2. Cập nhật trạng thái Task và Queue Item thành PROCESSING
                // Task
                try (PreparedStatement ps = conn.prepareStatement("UPDATE Conversion_Task SET status = 'PROCESSING' WHERE id = ?")) {
                    ps.setInt(1, task.getId());
                    ps.executeUpdate();
                }
                // Queue
                try (PreparedStatement ps = conn.prepareStatement("UPDATE Conversion_Queue SET status = 'PROCESSING' WHERE task_id = ?")) {
                    ps.setInt(1, task.getId());
                    ps.executeUpdate();
                }
                
                conn.commit();
                return task;
            }
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            e.printStackTrace();
            throw e;
        } finally {
            if (conn != null) { conn.setAutoCommit(true); conn.close(); }
        }
        return null;
    }
    
    /**
     * Lấy Task Status cho result.jsp
     */
    public List<ConversionTask> getTasksBySessionToken(String sessionToken) throws SQLException {
        List<ConversionTask> tasks = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_TASKS_BY_SESSION_TOKEN_SQL)) {

            // Ví dụ: token_UUID/%
            ps.setString(1, sessionToken + File.separator + "%"); 
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }
        return tasks;
    }
    
    /**
     * Cập nhật trạng thái Task sau khi Worker xử lý xong và XÓA khỏi Queue.
     */
    public boolean updateTaskStatus(int taskId, String status, String docxPath) throws SQLException {
        Connection conn = null;
        boolean success = false;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Cập nhật trạng thái và đường dẫn DOCX
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_TASK_STATUS_SQL)) {
                ps.setString(1, status);
                ps.setString(2, docxPath);
                ps.setInt(3, taskId);
                success = ps.executeUpdate() > 0;
            }
            
            // 2. Xóa Task khỏi Conversion_Queue
            try (PreparedStatement ps = conn.prepareStatement(DELETE_QUEUE_ITEM_SQL)) {
                ps.setInt(1, taskId);
                ps.executeUpdate();
            }
            
            conn.commit();
            return success;
            
        } catch (SQLException e) {
             if (conn != null) conn.rollback();
             e.printStackTrace();
             throw e;
        } finally {
            if (conn != null) { conn.setAutoCommit(true); conn.close(); }
        }
    }
}