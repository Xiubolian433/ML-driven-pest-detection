package org.pytorch.demo.objectdetection;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;


public class UserloggingActivity extends AppCompatActivity {
    public int SignUp_RequestCode = 1;
    public int MainActivity_RequestCode = 1;

    private Button btnLogin,btnCreateAccount;
    private EditText etAccountEmail,etPassword;
    public static String account;


//    实际开发中会去数据库中比对。 这里就先假定一个自己定义的用户名和密码用来和输入的信息进行比对判断
//    private String userName = "fxjzzyo";
//    private String pw = "123456";

    String accEm, psw;
    Connection connection = null;
    Statement state = null;
    ResultSet rs = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_logging);

        // Request GPS Permission
        ActivityCompat.requestPermissions(UserloggingActivity.this, new String[] {Manifest.permission.ACCESS_FINE_LOCATION}, 123);


        etAccountEmail = findViewById(R.id.inputEmail);
        etPassword = findViewById(R.id.inputPassword);
        btnCreateAccount = findViewById(R.id.buttonCreateAccount);

        btnLogin = findViewById(R.id.buttonLogin);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // 拿到用户输入框中的内容
                account = etAccountEmail.getText().toString();
                String password = etPassword.getText().toString();

                 //TODO: 数据库轮询然后和输入的信息进行比较判断。
                 //TODO: Toaset效果 实现

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            connection = com.example.mysqldatabase.DBUtils.getConnect();
                            state = connection.createStatement();
                            String sql = "select * from user_info where user_email='" + account + "' and user_password='"+ password+"'";
                            rs = state.executeQuery(sql);
                            if (rs.next()){
                                // 点击Login按钮跳转界面
                                Intent intent  = new Intent();
                                intent.setClass(UserloggingActivity.this, Activity_GUI2.class);
                                startActivity(intent);
                                Looper.prepare();
                                Toast.makeText(UserloggingActivity.this,"Login Successfully!",Toast.LENGTH_LONG).show();
                                Log.d("Login:",account + " Login Successfully!");
                                Looper.loop();
                            }else{
                                Looper.prepare();
                                Toast.makeText(UserloggingActivity.this,"Wrong UserName or Password!",Toast.LENGTH_LONG).show();
                                Log.d("Login:",account + " Login Fail!");
                                Looper.loop();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
            }
        });

        //  对比   TextUtils方法 返回一个布尔true  false
//                        if(TextUtils.equals(account,accEm)){
//                            if(TextUtils.equals(password,psw)){
//                                //Toast显示弹出信息
//                                Toast.makeText(MainActivity.this,"Login Successfully!",Toast.LENGTH_LONG).show();
//                                System.out.println("Login Successfully!");
//                            }else{
//                                //弹出密码错误
//                                Toast.makeText(MainActivity.this,"Wrong Password!",Toast.LENGTH_LONG).show();
//                                System.out.println("Wrong Password!");
//                            }
//                        }else {
//                            //弹出用户名错误
//                            Toast.makeText(MainActivity.this,"Wrong UserName!",Toast.LENGTH_LONG).show();
//                            System.out.println("Wrong UserName!");
//                        }


        btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 点击CreatAccount按钮跳转界面
                Intent intent  = new Intent();
                intent.setClass(UserloggingActivity.this, SignUpActivity.class);
                startActivityForResult(intent,SignUp_RequestCode);
            }
        });
    }

    @Override    // onActivityResult接收从另一个activity中返回的数据。 具体靠requestCode 和 resultCode 来识别是哪一个activity
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == SignUp_RequestCode){
            if(resultCode == RESULT_OK){
                 accEm = data.getStringExtra("etAccountEmail");
                 psw = data.getStringExtra("etPasswordConfirm");
                 //直接将注册的信息传到登录界面中，一般不使用
//                etAccountEmail.setText(accEm);
//                etPassword.setText(psw);

                System.out.println("账户信息：" + accEm);
                System.out.println("密码信息" + psw);
            }
        }

        if (requestCode == MainActivity_RequestCode) {
            if (resultCode == RESULT_OK) {
                Log.d("GUI2","back to Logging interface successfully");
            }else{
                Log.d("GUI2","back to Logging interface fail");
            }
        }
    }
}