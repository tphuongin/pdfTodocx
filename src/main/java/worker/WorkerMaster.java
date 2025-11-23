package worker;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class WorkerMaster {
    // Port mà Worker lắng nghe (Phải khớp với JobWorker)
    public static final int WORKER_PORT = 8001; 
    
    // Lưu trữ địa chỉ Worker
    // Set này phải là thread-safe vì nhiều DAO có thể cố gắng truy cập đồng thời
    private static final Set<String> ACTIVE_WORKERS = Collections.synchronizedSet(new HashSet<>());
    
    /**
     * Worker gọi hàm này khi khởi động để đăng ký.
     */
    public static void registerWorker(String workerAddress) {
        ACTIVE_WORKERS.add(workerAddress);
        System.out.println("MASTER: Worker registered: " + workerAddress + ". Total active: " + ACTIVE_WORKERS.size());
    }

    /**
     * Gửi thông báo CHECK_QUEUE đến TẤT CẢ các Worker đang hoạt động.
     * (Được DAO gọi sau khi Task được lưu thành công).
     */
    public static void notifyWorkerForNewTask() {
        if (ACTIVE_WORKERS.isEmpty()) {
            System.out.println("MASTER: No workers available to notify.");
            return;
        }
        
        Set<String> failedWorkers = new HashSet<>();
        
        // Lặp qua TẤT CẢ các Worker để đảm bảo cạnh tranh công bằng
        for (String targetWorkerAddress : ACTIVE_WORKERS) {
            try (Socket socket = new Socket("127.0.0.1", WORKER_PORT);
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
                
                writer.println("CHECK_QUEUE"); 
                System.out.println("MASTER: Sent 'CHECK_QUEUE' notification to " + targetWorkerAddress);
                
            } catch (IOException e) {
                // Xử lý khi Worker không phản hồi (ví dụ: bị crash)
                System.err.println("MASTER: Failed to connect to worker " + targetWorkerAddress + ". Removing.");
                failedWorkers.add(targetWorkerAddress);
            }
        }
        
        // Dọn dẹp Worker đã thất bại
        ACTIVE_WORKERS.removeAll(failedWorkers);
    }
}