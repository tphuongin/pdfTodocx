package controller;


import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.User;
import model.bo.UserBO;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet{
	private UserBO userBO = new UserBO();
	
	 protected void doPost(HttpServletRequest request, HttpServletResponse response) 
			throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		User user = userBO.getUser(username, password);
		if(user == null) {
			request.setAttribute("errorMsg", "Thông tin đăng nhập không đúng!");
			request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
		} else {
			HttpSession session = request.getSession();
			session.setAttribute("user", username);
			session.setMaxInactiveInterval(30 * 60);
			response.sendRedirect(request.getContextPath() + "/index.jsp");
		}
	}
}