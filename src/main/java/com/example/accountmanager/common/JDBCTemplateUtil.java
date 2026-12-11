package com.example.accountmanager.common;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class JDBCTemplateUtil {
    private static final Properties properties = new Properties();

    static {
        try (InputStream is = JDBCTemplateUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if(is == null) {
                throw new IllegalStateException("db.properties not found");
            }
            properties.load(is);
            Class.forName(properties.getProperty("db.driver"));
        } catch (IOException e) {
            throw new IllegalStateException("cannot read db.properties", e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("JDBC driver not found. " + properties.getProperty("db.driver"), e);
        }
    }

    private JDBCTemplateUtil(){}

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(
                    properties.getProperty("db.url"),
                    properties.getProperty("db.username"),
                    properties.getProperty("db.password")
            );
            conn.setAutoCommit(false);
            return conn;
        } catch (SQLException e) {
            throw new IllegalStateException("fail to connect DB" + e.getMessage(), e);
        }
    }

    public static void close(Connection conn) {
        try {
            if(conn != null && !conn.isClosed()) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void close(Statement stmt) {
        try {
            if (stmt != null && !stmt.isClosed()) stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void close(ResultSet rset) {
        try {
            if (rset != null && !rset.isClosed()) rset.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
