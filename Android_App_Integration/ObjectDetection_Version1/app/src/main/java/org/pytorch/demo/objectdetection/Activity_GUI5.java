package org.pytorch.demo.objectdetection;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;

import org.pytorch.demo.objectdetection.chart.ChartMainActivity;
import com.example.mysqldatabase.ChooseField;
import com.example.mysqldatabase.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Activity_GUI5 extends AppCompatActivity {
    private EditText editText_read_Field, editText_read_State, editText_read_City, editText_read_Zipcode;
    private Toolbar toolBar;
    private Button button_confirm,button_date;
    Connection connection = null;
    Statement state,state1 = null;
    ResultSet rs,rs1 = null;
    PreparedStatement ps = null;

    int year = 2022;
    int month = 11;
    int day = 8;

    public static double pest_TSSM=0;
    public static double pest_TSSM_Egg=0;
    public static double pest_Persimilis=0;
    public static double pest_Californicus=0;
    public static double pest_PREDATORY_Mite_Eggs=0;

//    public static double longitude_value;
//    public static double latitude_value;
//    public static int Pest_TSSM_value;
//    public static int Pest_TSSM_Egg_value;
//    public static int Pest_Persimilis_value;
//    public static int Pest_Californicus_value;
//    public static int Pest_PREDATORY_Mite_Eggs_value;
//    public static Date Date_value;
//    public static String Field_id_value;


    public double[][] pest_array= new double[10000][7];
    public static double[][] pest_array_final;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gui5);
        // 初始化控件
        editText_read_Field = findViewById(R.id.Read_Field);
        button_date = findViewById(R.id.Read_date);
        editText_read_State = findViewById(R.id.Read_state);
        editText_read_City = findViewById(R.id.Read_city);
        editText_read_Zipcode = findViewById(R.id.Read_zipcode);

       toolBar =  findViewById(R.id.tool_bar);

        //跳转回 GUI2
        toolBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                setResult(RESULT_OK,intent);
                finish();
            }
        });


        button_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(Activity_GUI5.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Activity_GUI5.this.year = year;
                        month = monthOfYear;
                        day = dayOfMonth;
                    }
                },2022,11,8).show();
                button_date.setText(year + "-" + month + "-" + day);
            }
        });




       button_confirm =  findViewById(R.id.button);
       button_confirm.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               //获取文本框中的内容
              String field = editText_read_Field.getText().toString();
              String d = button_date.getText().toString();
              java.sql.Date date = java.sql.Date.valueOf(d);
              String states = editText_read_State.getText().toString();
              String city = editText_read_City.getText().toString();
              int zipCode = Integer.parseInt(editText_read_Zipcode.getText().toString());

              new Thread(new Runnable() {
                  @Override
                  public void run() {
                      ChooseField chooseField = new ChooseField();
                      try {
                          //获取数据库连接
                          connection = DBUtils.getConnect();
                          Log.d("mysql", "成功获取连接 insert:" + connection);
                          state = connection.createStatement();
                          state1 = connection.createStatement();
                          //Sql语句
                          String sql_select_field = "select * from select_field where Field='" + field + "' and Date ='" + date + "' and State='" + states + "' and City='" + city + "' and ZipCode='" + zipCode + "'";
                          String sql_pest_numbers = "select * from pest_numbers_coordinates where Field_id ='" + field +"' and Date ='" + date +"'";
                          rs = state.executeQuery(sql_select_field);
                          rs1 = state1.executeQuery(sql_pest_numbers);
                          System.out.println("输出结果："+rs1);
                          int i = -1;

                          while(rs1.next()){
//                             // Log.d("MainActivity", "Longitude\t\t\tLatitude\tPest_TSSM\tPest_TSSM_Egg\tPest_Persimilis\tPest_Californicus\tPest_PREDATORY_Mite_Eggs\tDate\tField_id\t");
                               i = i + 1;
                               Double longitude_value = rs1.getDouble("Longitude");
                               Double latitude_value = rs1.getDouble("Latitude");
                               int Pest_TSSM_value = rs1.getInt("Pest_TSSM");
                               int Pest_TSSM_Egg_value = rs1.getInt("Pest_TSSM_Egg");
                               int Pest_Persimilis_value = rs1.getInt("Pest_Persimilis");
                               int Pest_Californicus_value = rs1.getInt("Pest_Californicus");
                               int Pest_PREDATORY_Mite_Eggs_value = rs1.getInt("Pest_PREDATORY_Mite_Eggs");
                               Date Date_value = rs1.getDate("Date");
                               String Field_id_value = rs1.getString("Field_id");

                               pest_TSSM = pest_TSSM + Pest_TSSM_value;
                               pest_TSSM_Egg = pest_TSSM_Egg + Pest_TSSM_Egg_value;
                               pest_Persimilis = pest_Persimilis + Pest_Persimilis_value;
                               pest_Californicus = pest_Californicus + Pest_Californicus_value;
                               pest_PREDATORY_Mite_Eggs = pest_PREDATORY_Mite_Eggs + Pest_PREDATORY_Mite_Eggs_value;

                               //save one row data
                               pest_array[i][0] = longitude_value;
                               pest_array[i][1] = latitude_value;
                               pest_array[i][2] = (double)Pest_TSSM_value;
                               pest_array[i][3] = (double)Pest_TSSM_Egg_value;
                               pest_array[i][4] = (double)Pest_Persimilis_value;
                               pest_array[i][5] = (double)Pest_Californicus_value;
                               pest_array[i][6] = (double)Pest_PREDATORY_Mite_Eggs_value;


                               Log.d("MainActivity", longitude_value + "\t"
                                      + latitude_value+"\t"
                                      + Pest_TSSM_value + "\t"
                                      + Pest_TSSM_Egg_value + "\t"
                                      + Pest_Persimilis_value + "\t"
                                      + Pest_Californicus_value + "\t"
                                      + Pest_PREDATORY_Mite_Eggs_value + "\t"
                                      + Date_value + "\t"
                                      + Field_id_value + "\t");
                          }

                          pest_array_final= new double[i+1][7];
                          for (int k =0; k< i+1; k++){
                              for (int j =0; j<7; j++){
                                  pest_array_final[k][j] = pest_array[k][j];
                              }

                          }

//                          测试
//                          for (int k =0; k< pest_array_final.length; k++){
//                              for (int j =0; j<7; j++){
//                                  System.out.println("array length" + pest_array_final.length);
//                                  System.out.println("测试" + k);
//                                  System.out.println("测试" + j);
//                                  System.out.println("测试" + pest_array[k][j]);
//                              }
//
//                          }

                          pest_TSSM = pest_TSSM/(i+1);
                          pest_TSSM_Egg = pest_TSSM_Egg/(i+1);
                          pest_Persimilis = pest_Persimilis/(i+1);
                          pest_Californicus = pest_Californicus/(i+1);
                          pest_PREDATORY_Mite_Eggs = pest_PREDATORY_Mite_Eggs/(i+1);


                          // 测试average
                          System.out.println("测试pest_TSSM"+pest_TSSM );
                          System.out.println("测试pest_TSSM_Egg"+pest_TSSM_Egg );

                          if(rs.next()){
                              startActivity(new Intent(getApplicationContext(), ChartMainActivity.class));
                              Looper.prepare();
                              Toast.makeText(Activity_GUI5.this, "Confirm Successfully!", Toast.LENGTH_LONG).show();
                              Log.d("GUI5","Confirm Successfully!");
                              Looper.loop();
                          }else{
                              Looper.prepare();
                              Toast.makeText(Activity_GUI5.this, "There is wrong information input!", Toast.LENGTH_LONG).show();
                              Log.d("GUI5","There is wrong information input!");
                              Looper.loop();
                          }
                      } catch (Exception e) {
                          e.printStackTrace();
                      }finally {
                          try {
                              DBUtils.release(connection,state1,rs1);
                              DBUtils.release(connection,state,rs);
                          } catch (Exception e) {
                              e.printStackTrace();
                          }
                      }
                  }
              }).start();
           }
       });

    }
}