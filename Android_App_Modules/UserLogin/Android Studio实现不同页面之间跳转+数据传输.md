[14-实战演练--实现Android登录注册页面(下)_哔哩哔哩_bilibili](https://www.bilibili.com/video/BV1mp4y1h7Si/?spm_id_from=autoNext&vd_source=db16b6c4dc4d0cde4e168b75dad73599)

[Android studio制作登陆，注册页面，安卓开发学习！_哔哩哔哩_bilibili](https://www.bilibili.com/video/BV1hv411Y7L7?spm_id_from=333.788.top_right_bar_window_history.content.click)

[5、数据库事务_哔哩哔哩_bilibili](https://www.bilibili.com/video/BV1wt411n7pz?p=5&spm_id_from=333.788.top_right_bar_window_history.content.click)

[Android studio 注册登录页面 页面返回时数据回传_哔哩哔哩_bilibili](https://www.bilibili.com/video/BV1GS4y1P7Dn/?spm_id_from=333.788.recommend_more_video.1&vd_source=db16b6c4dc4d0cde4e168b75dad73599)



## Android Studio实现不同界面点击跳转+数据回传

+ 在第一个页面中设置按钮，然后使用Intent类，创建Intent类对象。
+ 使用intnet类对象中的setClass方法。
+ 设置startActivityForResult()

~~~java
btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 点击CreatAccount按钮跳转界面
                Intent intent  = new Intent();
                intent.setClass(MainActivity.this,SignUpActivity.class);
                startActivityForResult(intent,SignUp_RequestCode);
            }
        });
~~~

+ 创建想要跳转的第二个类。我们设置点击ok按钮后返回之前的页面。那么在第二个页面中设置按钮
+ 创建Intent对象。
+ 使用Intent对象中的putExtra方法
+ setResult
+ finish()

~~~java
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
~~~



+ 在回到第一个页面类当中。创建onActivityResult方法。这里边有2个判断。第一个判断requestCode是否等于startActivityForResult中的Code. 【确认数据是从哪个activity出去的】。 然后再比较第二个resultCode是否等于setResult当中的Code.【确认是从哪个Activity返回的数据】。 注意：putExtra() 当中的name 和 onActivityResult方法中data.getStringExtra() 当中的name要一样。就是通过name来确定是哪个putExtra返回的值。

~~~java

public int SignUp_RequestCode = 1;
@Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == SignUp_RequestCode){
            if(resultCode == RESULT_OK){
                String accEm = data.getStringExtra("etAccountEmail");
                String pw = data.getStringExtra("etPasswordConfirm");
                etAccountEmail.setText(accEm);
                etPassword.setText(pw);

                System.out.println("账户信息：" + accEm);
                System.out.println("密码信息" + pw);
            }
        }
    }
~~~

