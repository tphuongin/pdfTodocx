package worker;

import model.bean.ConversionTask;
import model.dao.ConvertDAO;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JobWorker implements Runnable {

    private final ConvertDAO convertDAO = new ConvertDAO();
    private final ConversionService conversionService = new ConversionService();

    private static final int JOB_EXECUTOR_POOL_SIZE = 2;
    private final ExecutorService jobExecutor = Executors.newFixedThreadPool(JOB_EXECUTOR_POOL_SIZE);
    private ServerSocket serverSocket;

    public JobWorker() {
        WorkerMaster.registerWorker("127.0.0.1:" + WorkerMaster.WORKER_PORT);
    }

    public void startListener() {
        try {
            serverSocket = new ServerSocket(WorkerMaster.WORKER_PORT);
            System.out.println("WORKER LISTENER: Started listening on port " + WorkerMaster.WORKER_PORT);

            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                jobExecutor.execute(() -> handleMasterCommand(clientSocket));
            }
        } catch (IOException e) {
            if (!serverSocket.isClosed()) {
                System.err.println("WORKER LISTENER: Listener stopped unexpectedly: " + e.getMessage());
            }
        } finally {
            shutdown();
        }
    }

    private void handleMasterCommand(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String command = reader.readLine();
            if ("CHECK_QUEUE".equals(command)) {
                jobExecutor.execute(this::processNextJob);
            }
        } catch (IOException e) {
            System.err.println("WORKER LISTENER: Error reading command.");
        }
    }

    private void processNextJob() {
        ConversionTask task = null;
        try {
            task = convertDAO.getPendingTaskForWorker();
            if (task != null) {
                System.out.println("WORKER EXECUTOR: Retrieved Task " + task.getId() + ". Delegating to Service.");
                conversionService.processTask(task);
                System.out.println("WORKER EXECUTOR: Task " + task.getId() + " processing cycle finished.");
                
                // Gọi tiếp nếu còn job
                processNextJob();
            }
        } catch (SQLException e) {
            System.err.println("WORKER EXECUTOR: SQL/DB error while fetching task. Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("WORKER EXECUTOR: Unexpected error in main worker loop. Error: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        startListener();
    }

    public void shutdown() {
        // >>> SỬA ĐỔI QUAN TRỌNG: Dừng dịch vụ LibreOffice <<<
        ConversionService.stopOfficeManager(); 
        
        jobExecutor.shutdownNow();
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error closing worker listener socket: " + e.getMessage());
        }
    }
}