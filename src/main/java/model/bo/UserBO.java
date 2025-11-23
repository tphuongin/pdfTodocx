package model.bo;

import model.bean.User;
import model.dao.UserDAO;
import util.HashUtil;

public class UserBO {
	private UserDAO userDAO = new UserDAO();
	public User getUser(String username, String password) {
		return userDAO.getUser(username, password);
	}
	public String register(String username, String password) {
        if (userDAO.usernameExists(username)) {
            return "Username đã tồn tại! Vui lòng chọn username khác.";
        }

        String passwordHash = HashUtil.sha256(password);
        Boolean success = userDAO.addUser(username, passwordHash);
        if(success) {
        	return "Success";
        } 
        return "Đã có lỗi xảy ra";
    }
}