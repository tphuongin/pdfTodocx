package model.bean;

import java.sql.Timestamp;

public class ConversionTask {
    private int id;
    private String username;
    private String originalName;
    private String pdfFilePath;
    private String docxFilePath;
    private long fileSize;
    
    // ⭐ Sử dụng Enum độc lập
    private TaskStatus status; 
    
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Constructor (Bạn nên tạo constructor)
    // ...

    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getPdfFilePath() { return pdfFilePath; }
    public void setPdfFilePath(String pdfFilePath) { this.pdfFilePath = pdfFilePath; }
    public String getDocxFilePath() { return docxFilePath; }
    public void setDocxFilePath(String docxFilePath) { this.docxFilePath = docxFilePath; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    
    // Getter/Setter cho TaskStatus
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}