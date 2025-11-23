package model.bean;
                                                                                                                                                                                                                                                            
public enum QueueStatus {
    PENDING,      // Đang chờ đến lượt xử lý
    PROCESSING,   // Đang được một Worker xử lý
    STOPPED;      // Bị dừng lại/Hủy bỏ khỏi queue
}