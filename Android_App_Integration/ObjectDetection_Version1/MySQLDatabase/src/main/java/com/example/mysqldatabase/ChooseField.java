package com.example.mysqldatabase;

import android.content.Intent;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ChooseField {

    Connection connection = null;
    Statement state = null;
    ResultSet rs = null;
    PreparedStatement ps = null;

    public boolean insert(String Field, Date Date, String State, String City, int ZipCode, String accountEmail, String DatabaseTable) throws Exception {
        try{

            //获取数据库连接
            connection = DBUtils.getConnect();
            Log.d("mysql","成功获取连接 insert:"+connection);
            //sql 语句
            String sql = "INSERT INTO " + DatabaseTable + "(Field,Date,State,City,ZipCode,user_email_id)VALUE(?,?,?,?,?,?)";
            ps = connection.prepareStatement(sql);
            ps.setString(1,Field);
            ps.setDate(2,new java.sql.Date(Date.getTime()));
            ps.setString(3,State);
            ps.setString(4,City);
            ps.setInt(5,ZipCode);
            ps.setString(6,accountEmail);
            //执行sql
            ps.execute();
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            DBUtils.release(connection,state,rs);
        }
        return true;
    }


    public boolean search(String Field, Date Date, String State, String City, int Zipcode,String DataBaseTable) throws Exception {

        try {
            //获取数据库连接
            connection = DBUtils.getConnect();
            Log.d("mysql", "成功获取连接 insert:" + connection);
            state = connection.createStatement();
            //Sql语句
            String sql = "select * from "+ DataBaseTable +" where Field='" + Field + "' and Date ='" + Date + "' and State='" + State + "' and City='" + City + "' and ZipCode='" + Zipcode + "'";
            rs = state.executeQuery(sql);
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            DBUtils.release(connection,state,rs);
        }
        return  true;
    }




}
