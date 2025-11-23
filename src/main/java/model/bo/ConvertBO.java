package model.bo;

import model.dao.ConvertDAO;
import model.bean.User; 

import java.sql.SQLException;
import java.util.List;

public class ConvertBO {
    private final ConvertDAO convertDAO = new ConvertDAO();

    public int submitConversionJob(String username, String originalName, String pdfFilePath, long fileSize) throws SQLException {
    	System.out.println("BO: Submitting conversion job for user: " + username + ", file: " + originalName);
        // 1. Kiểm tra logic nghiệp vụ (ví dụ: hạn mức người dùng)
        // ...
        
        // 2. Lưu Task vào DB và đẩy vào Queue
        return convertDAO.saveTaskAndEnqueue(username, originalName, pdfFilePath, fileSize);
    }
}