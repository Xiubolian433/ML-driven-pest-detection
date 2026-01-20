package com.example.mysqldatabase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;


public class DBUtils {

//    //This is for the database in Shuhao's computer
//    private final static String driver = "com.mysql.jdbc.Driver";
////    private final static String ip = "192.168.41.1";
//    private final static String ip = "10.138.229.113";
//    private final static String port = "3306";
//    private final static String dbName = "mystrawberrypest";
//    private final static String url = "jdbc:mysql://"+ ip + ":" + port + "/" + dbName +"?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
//    private final static String username = "root";
//    private final static String password = "admin";

    private final static String driver = "com.mysql.jdbc.Driver";
    private final static String ip = "10.242.84.32";
    private final static String port = "3306";
    private final static String dbName = "mystrawberrypest";
    private final static String url = "jdbc:mysql://"+ ip + ":" + port + "/" + dbName +"?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private final static String username = "congliang";
    private final static String password = "Strawberry123!";

    Connection conn=null;
    Statement st=null;
    ResultSet rs=null;


    static {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.out.println("加载驱动错误");
        }
    }

    //2. 获取连接
    public static Connection getConnect() throws Exception {
        return DriverManager.getConnection(url, username, password);
    }
    //3. 释放连接资源
    public static void release(Connection conn, Statement st, ResultSet rs) throws Exception {
        if (rs != null) {
            rs.close();
        }
        if (st != null) {
            st.close();
        }
        if (conn != null) {
            conn.close();
        }
    }
}
