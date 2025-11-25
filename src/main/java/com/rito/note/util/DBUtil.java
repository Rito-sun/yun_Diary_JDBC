package com.rito.note.util;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * 数据库的工具类
 * 1、得到数据库连接
 * 2、关闭资源
 *
 */
public class DBUtil {
    // 定义配置对象
    private static Properties properties = new Properties();
    static {
        try {
            // 加载配置文件（输入流）
            InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            // 通过load()方法将输入流加载到配置文件对象中
            properties.load(in);
            // 通过配置对象的getProperty()方法得到驱动名，加载驱动
            Class.forName(properties.getProperty("driver"));
        } catch (Exception e) {
            e.printStackTrace(); // 打印异常
        }
    }
    /**
     * 得到数据库连接
     *
     * @return
     */
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // 得到数据库连接信息
            String url = properties.getProperty("url");
            String username = properties.getProperty("username");
            String password = properties.getProperty("password");
            // 得到数据库连接
            connection = DriverManager.getConnection(url, username, password);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return connection;
    }

    public static void close(Statement stmt, Connection conn) {
        if (stmt != null) {
            try {
                stmt.close();// 关闭资源
            } catch (SQLException e) {
                System.out.println("stmt对象没有关闭");
            }
        }
        if (conn != null) {
            try {
                conn.close();// 关闭资源
            } catch (SQLException e) {
                System.out.println("conn对象没有关闭");
            }
        }
    }

    /**
     * 关闭资源
     * 当资源对象不为空时，关闭资源
     *
     * @param rs
     * @param stmt
     * @param conn
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try {
                rs.close();// 关闭资源
            } catch (SQLException e) {
                System.out.println("rs对象没有关闭");
            }
        }
        close(stmt, conn);
    }
}

