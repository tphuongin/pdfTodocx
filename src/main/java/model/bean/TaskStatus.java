package model.bean;

public enum TaskStatus {
    PENDING,
    PROCESSING,
    FINISHED,
    FAILED,
    STOPPED;
	public static TaskStatus fromString(String status) {
        return TaskStatus.valueOf(status.toUpperCase());
    }
}