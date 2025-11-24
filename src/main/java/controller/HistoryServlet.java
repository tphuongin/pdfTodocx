package controller;

import model.bo.ConvertBO;
import model.bean.ConversionTask;


import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/HistoryServlet")
public class HistoryServlet extends HttpServlet {
    private final ConvertBO convertBO = new ConvertBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // ⭐ Lấy username từ Session (Giả định bạn đã có logic đăng nhập)
        HttpSession session = request.getSession(false);
        String username = (session != null && session.getAttribute("username") != null) ? 
                          (String) session.getAttribute("username") : 
                          "tphihi"; // Dùng username mặc định cho môi trường test
        
        if (username == null) {
            // Nếu không có session và không có username, chuyển hướng về trang đăng nhập
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=unauthorized");
            return;
        }

        try {
            // 1. Truy vấn DB để lấy lịch sử chuyển đổi của người dùng
            List<ConversionTask> historyList = convertBO.getConversionHistory(username);
            
            // 2. Lưu danh sách vào Request Attribute
            request.setAttribute("historyList", historyList);
            request.setAttribute("currentUsername", username);
            
            // 3. Forward sang trang JSP để hiển thị
            request.getRequestDispatcher("/jsp/history.jsp").forward(request, response);
            
        } catch (SQLException e) {
            System.err.println("DB Error retrieving conversion history for user " + username + ": " + e.getMessage());
            request.setAttribute("errorMessage", "Database error: Failed to load conversion history.");
            request.getRequestDispatcher("/jsp/history.jsp").forward(request, response);
        }
    }
}