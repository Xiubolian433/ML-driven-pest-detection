package org.pytorch.demo.objectdetection;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toolbar;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class Activity_GUI2 extends AppCompatActivity {

    private Button button_data_collection, button_data_analyze;
    private Toolbar toolBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gui2);

        button_data_collection = findViewById(R.id.button_data_collection);
        button_data_analyze = findViewById(R.id.button_data_analyze);
        toolBar = findViewById(R.id.tool_bar);

        button_data_collection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转界面
                Intent intent  = new Intent();
                intent.setClass(Activity_GUI2.this,Activity_GUI3.class);
                startActivity(intent);
            }
        });

        button_data_analyze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //跳转界面
                Intent intent  = new Intent();
                intent.setClass(Activity_GUI2.this,Activity_GUI5.class);
                startActivity(intent);
            }
        });

        //跳转回 GUI2
        toolBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                setResult(RESULT_OK,intent);
                finish();
            }
        });

    }



    public int GUI3_RequestCode = 1;
    public int GUI5_RequestCode = 1;
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data){
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GUI3_RequestCode) {
            if (resultCode == RESULT_OK) {
                Log.d("GUI3","back to GUI2 successfully");
            }else{
                Log.d("GUI3","back to GUI2 fail");
            }
        }

        if (requestCode == GUI5_RequestCode) {
            if (resultCode == RESULT_OK) {
                Log.d("GUI5","back to GUI2 successfully");
            }else{
                Log.d("GUI5","back to GUI2 fail");
            }
        }
    }



}