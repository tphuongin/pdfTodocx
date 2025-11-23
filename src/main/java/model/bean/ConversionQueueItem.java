package model.bean;

import model.bean.QueueStatus;
import java.sql.Timestamp;

public class ConversionQueueItem {
    private int id;
    private int taskId;
    private QueueStatus status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Getters and Setters (omitted for brevity)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) { this.status = status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}