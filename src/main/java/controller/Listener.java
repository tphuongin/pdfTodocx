package controller;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import util.DBConnection;

@WebListener 
public class Listener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println(">>> Ứng dụng PdfToDocx đang khởi động...");

        DBConnection.loadConfig(sce.getServletContext());

        try (java.sql.Connection con = DBConnection.getConnection()) {
            if (con != null) {
                System.out.println(">>> KẾT NỐI DATABASE THÀNH CÔNG! <<<");
            } else {
                System.err.println(">>> LỖI KẾT NỐI: Connection object là NULL. Xem log lỗi.");
            }
        } catch (Exception e) {
            System.err.println(">>> LỖI KẾT NỐI DATABASE XẢY RA: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
         System.out.println(">>> Ứng dụng PdfToDocx đã dừng.");
    }
}