package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

import jakarta.servlet.ServletContext;

public class DBConnection {
    private static String url;
    private static String user;
    private static String pass;
    private static String driver;

    public static void loadConfig(ServletContext context) {
        try {
            InputStream is = context.getResourceAsStream("/WEB-INF/db.properties");
            Properties props = new Properties();
            props.load(is);

            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            pass = props.getProperty("db.pass");
            driver = props.getProperty("db.driver");

            Class.forName(driver);
            System.out.println("DB config loaded OK!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
