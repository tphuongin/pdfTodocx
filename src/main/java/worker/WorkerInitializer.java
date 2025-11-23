	package worker;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class WorkerInitializer implements ServletContextListener {
    
    private JobWorker jobWorker;
    private Thread workerThread;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("WORKER MASTER: Starting Job Worker service...");
        
        jobWorker = new JobWorker();
        workerThread = new Thread(jobWorker);
        workerThread.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("WORKER MASTER: Shutting down Job Worker service...");
        if (jobWorker != null) {
            jobWorker.shutdown();
        }
        if (workerThread != null) {
            workerThread.interrupt();
        }
        System.out.println("WORKER MASTER: Shutdown complete.");
    }
}