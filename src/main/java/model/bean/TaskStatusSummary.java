package model.bean;

/**
 * Model Bean để tóm tắt trạng thái của tất cả các Conversion Task
 * thuộc về một sessionToken duy nhất.
 */
public class TaskStatusSummary {
    private int totalTasks;
    private int finishedCount;
    private int processingCount;
    private int pendingCount;
    private int failedCount;

    public TaskStatusSummary(int totalTasks, int finishedCount, int processingCount, int pendingCount, int failedCount) {
        this.totalTasks = totalTasks;
        this.finishedCount = finishedCount;
        this.processingCount = processingCount;
        this.pendingCount = pendingCount;
        this.failedCount = failedCount;
    }

    // --- Getters ---

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getFinishedCount() {
        return finishedCount;
    }

    public int getProcessingCount() {
        return processingCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getFailedCount() {
        return failedCount;
    }
}