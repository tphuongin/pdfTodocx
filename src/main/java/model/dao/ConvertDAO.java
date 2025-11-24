package model.dao;

import model.bean.ConversionTask;
import model.bean.TaskStatus;
import util.DBConnection; 
import worker.WorkerMaster;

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
    "SELECT id, username, original_name, pdfFilePath, file_size, status, docxFilePath FROM Conversion_Task WHERE pdfFilePath LIKE ?";
private static final String LOCK_AND_GET_PENDING_TASK_SQL =
    "SELECT t.id, t.username, t.original_name, t.pdfFilePath, t.file_size, t.status, t.docxFilePath " +
    "FROM Conversion_Task t JOIN Conversion_Queue q ON t.id = q.task_id " +
    "WHERE t.status = 'PENDING' AND q.status = 'PENDING' ORDER BY q.created_at ASC LIMIT 1 FOR UPDATE";
private static final String UPDATE_TASK_STATUS_SQL =
    "UPDATE Conversion_Task SET status = ?, docxFilePath = ? WHERE id = ?";
private static final String DELETE_QUEUE_ITEM_SQL =
    "DELETE FROM Conversion_Queue WHERE task_id = ?";
private static final String COUNT_STATUS_SQL =
    "SELECT COUNT(*) FROM Conversion_Task WHERE pdfFilePath LIKE ? AND status = ?";
private static final String COUNT_TOTAL_SQL =
    "SELECT COUNT(*) FROM Conversion_Task WHERE pdfFilePath LIKE ?";

// ⭐ Lấy Connection
private Connection getConnection() throws SQLException {
    return DBConnection.getConnection();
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

private int executeCountQuery(String sessionToken, String status) throws SQLException {
    String sql = (status == null) ? COUNT_TOTAL_SQL : COUNT_STATUS_SQL;

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        // Luôn dùng forward slash
        ps.setString(1, sessionToken + "/%");

        if (status != null) {
            ps.setString(2, status);
        }

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    }

    return 0;
}

// --- PHƯƠNG THỨC COUNTING ---
public int countTotalTasks(String sessionToken) throws SQLException {
    return executeCountQuery(sessionToken, null);
}

public int countFinishedTasks(String sessionToken) throws SQLException {
    return executeCountQuery(sessionToken, TaskStatus.FINISHED.name());
}

public int countFailedTasks(String sessionToken) throws SQLException {
    return executeCountQuery(sessionToken, TaskStatus.FAILED.name());
}

public int countProcessingTasks(String sessionToken) throws SQLException {
    return executeCountQuery(sessionToken, TaskStatus.PROCESSING.name());
}

public int countPendingTasks(String sessionToken) throws SQLException {
    return executeCountQuery(sessionToken, TaskStatus.PENDING.name());
}

// --- LƯU TASK VÀ ENQUEUE ---
public int saveTaskAndEnqueue(String username, String originalName, String pdfFilePath, long fileSize) throws SQLException {
    int taskId = -1;
    Connection conn = null;

    try {
        conn = getConnection();
        conn.setAutoCommit(false);

        // 1. Ghi Task vào Conversion_Task
        // Chuyển separator sang /
        pdfFilePath = pdfFilePath.replace("\\", "/");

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

        conn.commit();

        // 3. Notify Worker
        WorkerMaster.notifyWorkerForNewTask();

        return taskId;

    } catch (SQLException e) {
        if (conn != null) conn.rollback();
        e.printStackTrace();
        throw e;
    } finally {
        if (conn != null) { conn.setAutoCommit(true); conn.close(); }
    }
}

// --- LẤY TASK CHO WORKER ---
public ConversionTask getPendingTaskForWorker() throws SQLException {
    Connection conn = null;
    ConversionTask task = null;

    try {
        conn = getConnection();
        conn.setAutoCommit(false);

        try (PreparedStatement ps = conn.prepareStatement(LOCK_AND_GET_PENDING_TASK_SQL);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                task = mapResultSetToTask(rs);
            }
        }

        if (task != null) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE Conversion_Task SET status = 'PROCESSING' WHERE id = ?")) {
                ps.setInt(1, task.getId());
                ps.executeUpdate();
            }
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

// --- LẤY TASK THEO SESSION TOKEN ---
public List<ConversionTask> getTasksBySessionToken(String sessionToken) throws SQLException {
    List<ConversionTask> tasks = new ArrayList<>();

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(SELECT_TASKS_BY_SESSION_TOKEN_SQL)) {

        ps.setString(1, sessionToken + "/%"); // luôn forward slash

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        }
    }

    return tasks;
}

// --- CẬP NHẬT TASK SAU XỬ LÝ ---
public boolean updateTaskStatus(int taskId, String status, String docxPath) throws SQLException {
    Connection conn = null;
    boolean success = false;

    try {
        conn = getConnection();
        conn.setAutoCommit(false);

        try (PreparedStatement ps = conn.prepareStatement(UPDATE_TASK_STATUS_SQL)) {
            ps.setString(1, status);
            ps.setString(2, docxPath);
            ps.setInt(3, taskId);
            success = ps.executeUpdate() > 0;
        }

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
public List<ConversionTask> getTasksByUsername(String username) throws SQLException {
List<ConversionTask> tasks = new ArrayList<>();
String sql = "SELECT id, username, original_name, pdfFilePath, file_size, status, docxFilePath FROM Conversion_Task WHERE username = ? ORDER BY id DESC";
try (Connection conn = getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    ps.setString(1, username);

    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            tasks.add(mapResultSetToTask(rs));
        }
    }
}

return tasks;

}


}
