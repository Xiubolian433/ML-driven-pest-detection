package org.pytorch.demo.objectdetection;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toolbar;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mysqldatabase.ChooseField;
import com.example.mysqldatabase.GetLocation;

import java.sql.Date;

public class Activity_GUI3 extends AppCompatActivity {
    public int org_pytorch_demo_objectdetection_MainActivity_RequestCode = 1;
    private EditText editText_write_Field, editText_write_State, editText_write_City, editText_write_Zipcode;
    private Button button_date;
    private Toolbar toolBar;
    private Button button_confirm;

    static String Field;
    static Date date;

    int year = 2022;
    int month = 11;
    int day = 8;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gui3);

        // 初始化控件
        editText_write_Field = findViewById(R.id.Write_Field);
        button_date = findViewById(R.id.date);
        editText_write_State = findViewById(R.id.Write_state);
        editText_write_City = findViewById(R.id.Write_city);
        editText_write_Zipcode = findViewById(R.id.Write_zipcode);

        button_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(Activity_GUI3.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Activity_GUI3.this.year = year;
                        month = monthOfYear;
                        day = dayOfMonth;
                    }
                },2022,11,8).show();
                button_date.setText(year + "-" + month + "-" + day);
            }
        });


        button_confirm = findViewById(R.id.button);

        button_confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //获取输入框中的内容
                Field = editText_write_Field.getText().toString();
                String d = button_date.getText().toString();
                date = Date.valueOf(d);
                String State = editText_write_State.getText().toString();
                String City = editText_write_City.getText().toString();
                int ZipCode = Integer.parseInt(editText_write_Zipcode.getText().toString());
                String accountEmail = UserloggingActivity.account;

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        //将获取的数据插入数据库
                        ChooseField chooseField = new ChooseField();
                        GetLocation getLocation = new GetLocation();
                        try {
                            chooseField.insert(Field,date,State,City,ZipCode,accountEmail,"select_field");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();

                //跳转界面
                Intent intent = new Intent();
                intent.setClass(Activity_GUI3.this,MainActivity.class);
                startActivity(intent);
            }
        });



        toolBar = findViewById(R.id.tool_bar);

        //跳转回 GUI2
        toolBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }


    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == org_pytorch_demo_objectdetection_MainActivity_RequestCode) {
            if (resultCode == RESULT_OK) {
                Log.d("GUI3", "back to org_pytorch_demo_objectdetection_MainActivity successfully");
            } else {
                Log.d("GUI3", "back to org_pytorch_demo_objectdetection_MainActivity fail");
            }
        }
    }
}
