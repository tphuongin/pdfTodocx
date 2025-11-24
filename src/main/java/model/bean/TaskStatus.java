package model.bean;

public enum TaskStatus {
    PENDING,    // Đang chờ trong hàng đợi
    PROCESSING, // Đang được Worker xử lý
    FINISHED,   // Hoàn thành thành công
    FAILED,     // Thất bại
    STOPPED,    // Đã bị dừng hoặc hủy bởi hệ thống/người dùng
    NOT_FOUND;  // Trạng thái được sử dụng khi không tìm thấy Task trong DB


	public static TaskStatus fromString(String status) {
        if (status == null) {
            return null;
        }
        try {
            return TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Log cảnh báo nếu chuỗi không hợp lệ
            System.err.println("WARNING: Invalid TaskStatus string received: " + status);
            return null; // Trả về null cho trạng thái không hợp lệ
        }
    }
}