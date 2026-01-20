package com.example.mysqldatabase;

import android.util.Log;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class GetLocation {

    private static final String TAG = "GetLocation";
    Connection connection = null;
    Statement state = null;
    ResultSet rs = null;
    PreparedStatement ps = null;

    public boolean insertLocation(float Longitude, float Latitude, int Pest_TSSM, int Pest_TSSM_Egg, int Pest_Persimilis, int Pest_Californicus, int Pest_PREDATORY_Mite_Eggs, Date date, String Field,String DatabaseTable)throws Exception {
        try {
            //获取链接
            connection = DBUtils.getConnect();
            Log.d(TAG,"成功获取连接 insert:"+connection);
            //写sql语句
            String sql = "INSERT INTO " + DatabaseTable + "(Longitude,Latitude,Pest_TSSM,Pest_TSSM_Egg,Pest_Persimilis,Pest_Californicus,Pest_PREDATORY_Mite_Eggs,Date,Field_id)VALUE(?,?,?,?,?,?,?,?,?)";
            //预编译sql语句，提升效率
            ps =  connection.prepareStatement(sql);
            //向预先缺省符号插入值
            ps.setDouble(1,Longitude);
            ps.setDouble(2,Latitude);
            ps.setDouble(3,Pest_TSSM);
            ps.setDouble(4,Pest_TSSM_Egg);
            ps.setDouble(5,Pest_Persimilis);
            ps.setDouble(6,Pest_Californicus);
            ps.setDouble(7,Pest_PREDATORY_Mite_Eggs);
            ps.setDate(8,new java.sql.Date(date.getTime()));
            ps.setString(9,Field);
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
