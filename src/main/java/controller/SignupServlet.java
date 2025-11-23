package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bo.UserBO;

@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet{
	private UserBO userBO = new UserBO();
	protected void doPost(HttpServletRequest request, HttpServletResponse response) 
			throws IOException, ServletException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		String result = userBO.register(username, password);
		if(result.equals("Success")) {
			response.sendRedirect("jsp/Login.jsp");
		} else {
			request.setAttribute("errorMsg", result);
			request.getRequestDispatcher("/jsp/Signup.jsp").forward(request, response);
		}		
	}
}