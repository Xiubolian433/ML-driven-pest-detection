package com.example.mysqldatabase;

import android.util.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserDao {

    private static final String TAG = "UserDao";
    Connection connection = null;
    Statement state = null;
    ResultSet rs = null;
    PreparedStatement ps = null;

   //查询用户的方法
    public boolean select(String table) throws Exception {
        try {
            connection = DBUtils.getConnect();
            state = connection.createStatement();
            String sql = "select * from " + table;
            rs = state.executeQuery(sql);
            while (rs.next()) {
                System.out.println(rs.getString(1) + " " + rs.getString(2));//就是输出第一列和第二列的值
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtils.release(connection, state, rs);
        }
        return true;
    }

    public boolean insert(String userName, String accountEmail, String passConfirm, String DatabaseTable) throws Exception {
        try {
            //获取链接
            connection = DBUtils.getConnect();
            Log.d(TAG,"成功获取连接 insert:"+connection);
            //写sql语句
            String sql = "INSERT INTO " + DatabaseTable + "(user_name,user_email,user_password)VALUE(?,?,?)";
            //预编译sql语句，提升效率
           ps =  connection.prepareStatement(sql);
           //向预先缺省符号插入值
            ps.setString(1,userName);
            ps.setString(2,accountEmail);
            ps.setString(3,passConfirm);
            //执行sql语句
            ps.execute();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtils.release(connection, state, rs);
        }
        return true;
    }
}



