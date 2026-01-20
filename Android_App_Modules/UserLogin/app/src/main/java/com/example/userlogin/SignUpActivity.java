package com.example.userlogin;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity implements View.OnClickListener{

    private static final String TAG = "tag";
    private Button btnRegister,back;
    private EditText etUserName,etAccountEmail,etPassword,etPasswordConfirm;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sign_up);

        btnRegister = findViewById(R.id.buttonSignUp);
        etUserName = findViewById(R.id.username);
        etAccountEmail = findViewById(R.id.signupEmail);
        etPassword = findViewById(R.id.signupPassword);
        etPasswordConfirm = findViewById(R.id.signupConfirmPassword);
        back = findViewById(R.id.back);

        btnRegister.setOnClickListener(this);  //this表示把SignUpActivity这个类作为点击事件的收听者

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("etAccountEmail",etAccountEmail.getText().toString());
                intent.putExtra("etPasswordConfirm",etPasswordConfirm.getText().toString());
                setResult(RESULT_OK,intent);
                finish();
            }
        });
    }

    @Override
    public void onClick(View v) {
        String userName = etUserName.getText().toString();
        String email = etAccountEmail.getText().toString();
        String password = etPassword.getText().toString();
        String passConfirm = etPasswordConfirm.getText().toString();

        if(TextUtils.isEmpty(userName)){
            Toast.makeText(SignUpActivity.this, "UserName Can't Be Empty!", Toast.LENGTH_LONG).show();
            Log.d(TAG,"UserName Can't Be Empty!");
            return;
        }
        if (TextUtils.isEmpty(email)){
            Toast.makeText(SignUpActivity.this, "Email Can't Be Empty!", Toast.LENGTH_LONG).show();
            Log.d(TAG,"Email Can't Be Empty!");
            return;
        }

        if (TextUtils.isEmpty(password)){
            Toast.makeText(SignUpActivity.this, "Password Can't Be Empty!", Toast.LENGTH_LONG).show();
            Log.d(TAG,"Password Can't Be Empty!");
            return;
        }
        if (!TextUtils.equals(password,passConfirm)){
            Toast.makeText(SignUpActivity.this, "Password Should be Same!", Toast.LENGTH_LONG).show();
            Log.d(TAG,"Password Should be Same!");
            return;
        }
        Toast.makeText(SignUpActivity.this, "Registe Successful!", Toast.LENGTH_LONG).show();
             Log.d(TAG,"Registe Successful!");


          new Thread(new Runnable() {
              @Override
              public void run() {
                  UserDao userDao = new UserDao();
                  try {
                      userDao.insert(userName,email,passConfirm,"register");
                  } catch (Exception e) {
                      e.printStackTrace();
                  }
              }
          }).start();


    }

}

