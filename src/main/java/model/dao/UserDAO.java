package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.bean.User;
import util.DBConnection;
import util.HashUtil;

public class UserDAO {
	public User getUser(String username, String passwordInput) {
	    String sql = "SELECT * FROM user WHERE username=?";
	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, username);

	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                String hashInDB = rs.getString("password");
	                String inputHash = HashUtil.sha256(passwordInput);

	                if (hashInDB.equals(inputHash)) {
	                    String name = rs.getString("username");
	                    return new User(name); 
	                }
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	
	public boolean usernameExists(String username) {
        String sql = "SELECT username FROM user WHERE username=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true; 
        }
    }
	
	public boolean addUser(String username, String hashPassword) {
		String sql = "INSERT INTO user(username, password) VALUES (?,?)";
		User user = new User(username, hashPassword);
		try(Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)){
			ps.setString(1, username);
			ps.setString(2, hashPassword);
			int rows = ps.executeUpdate();
			return rows > 0; 
		} catch (SQLException e) {
            e.printStackTrace();
    		return false;
        }

	}

}
