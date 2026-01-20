// Copyright (c) 2020 Facebook, Inc. and its affiliates.
// All rights reserved.
//
// This source code is licensed under the BSD-style license found in the
// LICENSE file in the root directory of this source tree.

package org.pytorch.demo.objectdetection;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gps_acquisition.GPSTracker;
import com.example.mysqldatabase.GetLocation;

import org.pytorch.IValue;
import org.pytorch.LiteModuleLoader;
import org.pytorch.Module;
import org.pytorch.Tensor;
import org.pytorch.torchvision.TensorImageUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements Runnable {
    private int mImageIndex = 0;
    //private String[] mTestImages = {"test1.png", "test2.jpg", "test3.png","aicook1.jpg","aicook2.jpg","aicook3.jpg"};
    //private String[] mTestImages =  {"pestTest.PNG","car2.PNG","car3.PNG","car4.PNG","car5.PNG",
    //        "car6.PNG","car7.PNG","car8.PNG","car9.PNG","car10.PNG",
    //        "person1.PNG","person2.PNG","person3.PNG","person4.PNG","person5.PNG",
    //        "person6.PNG","person7.PNG","person8.PNG","person9.PNG","person10.PNG"};

    //private String[] mTestImages =  {"pestTest.PNG","000002.jpg","000006.jpg","000013.jpg", "000030.jpg", "000047.jpg", "000069.jpg"};
    private String[] mTestImages =  {"000030.jpg", "000047.jpg", "000069.jpg"};

    private ImageView mImageView,toolbar;
    private ResultView mResultView;
    private Button mButtonDetect,mButtonSave;
    private ProgressBar mProgressBar;
    private Bitmap mBitmap = null;
    private Module mModule = null;
    private float mImgScaleX, mImgScaleY, mIvScaleX, mIvScaleY, mStartX, mStartY;
    public TextView classResultShow1,classResultShow2,classResultShow3,classResultShow4,classResultShow5,numberResultShow1,numberResultShow2,numberResultShow3,numberResultShow4,numberResultShow5;

    private ArrayList<Result> mResults2;
    private String clsind;
    private float latitude = 0.0f;
    private float lat = 0.0f;
    private float longitude = 0.0f;
    private float lon = 0.0f;
    private float accuracy = 0.0f;
    int i = 0;


    ArrayList<Float[]> arrayList_lon_lat = new ArrayList<Float[]>();
    ArrayList<Float[]> arrayList_lon_lat_temp = new ArrayList<Float[]>();

    ArrayList<Float> arrayList_accurancy = new ArrayList<Float>();
    private float min_value;
    Map<Float,ArrayList<Double[]>> map = new HashMap<>();
    ArrayList valueOfLonAndLat = new ArrayList();

    public String field;
    public java.sql.Date date;


    public String object_id;
    public float object_score;



    public static String assetFilePath(Context context, String assetName) throws IOException {
        File file = new File(context.getFilesDir(), assetName);
        //Congliang: change the link below, then we can read the yolo model from assets folder
        //if (file.exists() && file.length() > 0) {
        if (file.exists() && file.length() < 0) {
            Log.d("TAG","yolo model path:------------ "+file.getAbsolutePath());
            return file.getAbsolutePath();
        }

        try (InputStream is = context.getAssets().open(assetName)) {
            try (OutputStream os = new FileOutputStream(file)) {
                byte[] buffer = new byte[4 * 1024];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    os.write(buffer, 0, read);
                }
                os.flush();
            }
            Log.d("TAG","yolo model path:------------ "+file.getAbsolutePath());
            return file.getAbsolutePath();
        }
    }

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 1);
        }

        setContentView(R.layout.activity_main_yolo5);

        try {
            mBitmap = BitmapFactory.decodeStream(getAssets().open(mTestImages[mImageIndex]));
        } catch (IOException e) {
            Log.e("Object Detection", "Error reading assets", e);
            finish();
        }

        mImageView = findViewById(R.id.imageView);
        mImageView.setImageBitmap(mBitmap);
        mResultView = findViewById(R.id.resultView);
        mResultView.setVisibility(View.INVISIBLE);
        toolbar =  findViewById(R.id.toolbar);

        classResultShow1 = findViewById(R.id.classResult1);
        classResultShow2 = findViewById(R.id.classResult2);
        classResultShow3 = findViewById(R.id.classResult3);
        classResultShow4 = findViewById(R.id.classResult4);
        classResultShow5 = findViewById(R.id.classResult5);

        numberResultShow1 = findViewById(R.id.numberresult1);
        numberResultShow2 = findViewById(R.id.numberresult2);
        numberResultShow3 = findViewById(R.id.numberresult3);
        numberResultShow4 = findViewById(R.id.numberresult4);
        numberResultShow5 = findViewById(R.id.numberresult5);



        final Button buttonTest = findViewById(R.id.testButton);
        buttonTest.setText(("Test Image 1/3"));
        buttonTest.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                mResultView.setVisibility(View.INVISIBLE);
                mImageIndex = (mImageIndex + 1) % mTestImages.length;
                buttonTest.setText(String.format("Text Image %d/%d", mImageIndex + 1, mTestImages.length));

                try {
                    mBitmap = BitmapFactory.decodeStream(getAssets().open(mTestImages[mImageIndex]));
                    mImageView.setImageBitmap(mBitmap);
                } catch (IOException e) {
                    Log.e("Object Detection", "Error reading assets", e);
                    finish();
                }
            }
        });


        final Button buttonSelect = findViewById(R.id.selectButton);
        buttonSelect.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                mResultView.setVisibility(View.INVISIBLE);

                final CharSequence[] options = { "Choose from Photos", "Take Picture", "Cancel" };
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setTitle("New Test Image");

                builder.setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (options[item].equals("Take Picture")) {
                            Intent takePicture = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                            startActivityForResult(takePicture, 0);
                        }
                        else if (options[item].equals("Choose from Photos")) {
                            Intent pickPhoto = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.INTERNAL_CONTENT_URI);
                            startActivityForResult(pickPhoto , 1);
                        }
                        else if (options[item].equals("Cancel")) {
                            dialog.dismiss();
                        }
                    }
                });
                builder.show();
            }
        });

        final Button buttonLive = findViewById(R.id.liveButton);
        buttonLive.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
              final Intent intent = new Intent(MainActivity.this, ObjectDetectionActivity.class);
              startActivity(intent);
            }
        });


        mButtonDetect = findViewById(R.id.detectButton);
        mProgressBar = (ProgressBar) findViewById(R.id.progressBar);
        mButtonDetect.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                mButtonDetect.setEnabled(false);
                mProgressBar.setVisibility(ProgressBar.VISIBLE);
                mButtonDetect.setText(getString(R.string.run_model));

                mImgScaleX = (float)mBitmap.getWidth() / PrePostProcessor.mInputWidth;
                mImgScaleY = (float)mBitmap.getHeight() / PrePostProcessor.mInputHeight;

                mIvScaleX = (mBitmap.getWidth() > mBitmap.getHeight() ? (float)mImageView.getWidth() / mBitmap.getWidth() : (float)mImageView.getHeight() / mBitmap.getHeight());
                mIvScaleY  = (mBitmap.getHeight() > mBitmap.getWidth() ? (float)mImageView.getHeight() / mBitmap.getHeight() : (float)mImageView.getWidth() / mBitmap.getWidth());

                mStartX = (mImageView.getWidth() - mIvScaleX * mBitmap.getWidth())/2;
                mStartY = (mImageView.getHeight() -  mIvScaleY * mBitmap.getHeight())/2;

                i = i + 1;
                // get GPS locaton
                new  Thread(new Runnable() {
                    @Override
                    public void run() {
                        Looper.prepare();  //开启异步
                        GPSTracker gt = new GPSTracker(getApplicationContext());
                        Location l = gt.getLocation();
                        if( l == null){
                            Toast.makeText(getApplicationContext(),"GPS unable to get Value",Toast.LENGTH_SHORT).show();
                        }else {
                             longitude = (float) l.getLongitude();
                             latitude = (float) l.getLatitude();
                             accuracy = l.getAccuracy();

                             Float[] value_lon_lat_temp= new Float[]{longitude,latitude};
                            ArrayList<Float[]> value_lon_lat = new ArrayList<Float[]>();
                            value_lon_lat.add(value_lon_lat_temp);

                             if (i == 1){
                                 min_value = accuracy;
                                 arrayList_lon_lat = value_lon_lat;
                             }else{
                                 arrayList_lon_lat_temp = value_lon_lat;
                                 if(accuracy < min_value){
                                     min_value = accuracy;
                                     arrayList_lon_lat = arrayList_lon_lat_temp;
                                 }
                             }

                             lon = arrayList_lon_lat.get(0)[0];
                             lat = arrayList_lon_lat.get(0)[1];





//                             //将经纬度存放到arrayList集合中
//                             arrayList_lon_lat.add(value_lon_lat);
//                             arrayList_accurancy.add(accuracy);
//                             //将精度和经纬度List集合放到Map中。 Key为accuracy, value为lon和lat的arrayList集合
//                            ArrayList<Double[]> values = map.put(accuracy, arrayList_lon_lat);
//                            //将第一次获得的值当作最小值
//                            min_value = arrayList_accurancy.get(0);
//                            for(int i=1; i<=arrayList_accurancy.size()-1; i++){
//                                if(min_value > (float)arrayList_accurancy.get(i)){
//                                    min_value =(float) arrayList_accurancy.get(i);
//                                    //获得key。通过key找到对应的value
//                                    //TODO: 这个地方传过来的是一个空值。 没有拿到经纬度的值
//                                   valueOfLonAndLat = map.get(min_value);
//                                }
//                            }
//                            //得到arrayList中的经纬度
//                            for(int i=0; i < valueOfLonAndLat.size(); i++){
//                                lon = (Double) valueOfLonAndLat.get(i);
//                                lat = (Double) valueOfLonAndLat.get(i+1);
//                            }
//                            System.out.println("Min result:" + valueOfLonAndLat);

                            Toast.makeText(getApplicationContext(),"GPS Lat = "+lat+"\n Lon = "+lon+"\n Acc = "+accuracy,Toast.LENGTH_SHORT).show();
                            Log.d("Location info","GPS Lat = "+lat+"\n lon = "+lon);
                            Log.d("Location Accurancy","GPS Accuracy:"+accuracy);
                            Looper.loop();
                        }
                    }
                }).start();

                Thread thread = new Thread(MainActivity.this);
                thread.start();
            }
        });

        try {
            //mModule = LiteModuleLoader.load(MainActivity.assetFilePath(getApplicationContext(), "yolov5s.torchscript.ptl"));
            //BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open("classes.txt")));
            //mModule = LiteModuleLoader.load(MainActivity.assetFilePath(getApplicationContext(), "best.torchscript.ptl"));
            mModule = LiteModuleLoader.load(MainActivity.assetFilePath(getApplicationContext(), "best.torchscript.ptl"));
            BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open("classes_tssm_predatory.txt")));


            String line;
            List<String> classes = new ArrayList<>();
            while ((line = br.readLine()) != null) {
                classes.add(line);
            }
            PrePostProcessor.mClasses = new String[classes.size()];
            classes.toArray(PrePostProcessor.mClasses);
        } catch (IOException e) {
            Log.e("Object Detection", "Error reading assets", e);
            finish();
        }

        // Adding save button
        mButtonSave =  findViewById(R.id.saveButton);
        mProgressBar = (ProgressBar) findViewById(R.id.progressBar);
        mButtonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        // insert  pest data into database
                        //获取虫子数量
                        int Pest_TSSM = Integer.parseInt(numberResultShow1.getText().toString());
                        int Pest_TSSM_Egg = Integer.parseInt(numberResultShow2.getText().toString());
                        int Pest_Persimilis = Integer.parseInt(numberResultShow3.getText().toString());
                        int Pest_Californicus = Integer.parseInt(numberResultShow4.getText().toString());
                        int Pest_PREDATORY_Mite_Eggs = Integer.parseInt(numberResultShow5.getText().toString());

                        field = Activity_GUI3.Field;
                        date = Activity_GUI3.date;

                        //insert  data into database
                        Looper.prepare();  //开启异步
                        if (Double.isNaN(lon) || Double.isNaN(lat)){
                            Toast.makeText(getApplicationContext(),"No result value need to be stored into Database",Toast.LENGTH_LONG).show();
                        }else {
                            GetLocation gl = new GetLocation();
                            try {
                                gl.insertLocation(lon, lat, Pest_TSSM, Pest_TSSM_Egg, Pest_Persimilis, Pest_Californicus, Pest_PREDATORY_Mite_Eggs,date,field,"pest_numbers_coordinates");
                                Toast.makeText(getApplicationContext(),"data store successfully!",Toast.LENGTH_LONG).show();
                                Log.d("MySQLDatabase", "GPS and Pest info insert successfully！ ");
                                arrayList_accurancy.clear();
                                i = 0;
                                numberResultShow1.setText(0+"");
                                numberResultShow2.setText(0+"");
                                numberResultShow3.setText(0+"");
                                numberResultShow4.setText(0+"");
                                numberResultShow5.setText(0+"");
                                sum = 0;

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Looper.loop();
                        }

                    }
                }).start();
            }
        });

        toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                setResult(RESULT_OK,intent);
                finish();
            }
        });


    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_CANCELED) {
            switch (requestCode) {
                case 0:
                    if (resultCode == RESULT_OK && data != null) {
                        mBitmap = (Bitmap) data.getExtras().get("data");
                        Matrix matrix = new Matrix();
                        matrix.postRotate(90.0f);
                        mBitmap = Bitmap.createBitmap(mBitmap, 0, 0, mBitmap.getWidth(), mBitmap.getHeight(), matrix, true);
                        mImageView.setImageBitmap(mBitmap);
                    }
                    break;
                case 1:
                    if (resultCode == RESULT_OK && data != null) {
                        Uri selectedImage = data.getData();
                        String[] filePathColumn = {MediaStore.Images.Media.DATA};
                        if (selectedImage != null) {
                            Cursor cursor = getContentResolver().query(selectedImage,
                                    filePathColumn, null, null, null);
                            if (cursor != null) {
                                cursor.moveToFirst();
                                int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                                String picturePath = cursor.getString(columnIndex);
                                mBitmap = BitmapFactory.decodeFile(picturePath);
                                Matrix matrix = new Matrix();
                                matrix.postRotate(90.0f);
                                mBitmap = Bitmap.createBitmap(mBitmap, 0, 0, mBitmap.getWidth(), mBitmap.getHeight(), matrix, true);
                                mImageView.setImageBitmap(mBitmap);
                                cursor.close();
                            }
                        }
                    }
                    break;
            }
        }
    }
    //sum is reserved for perdatory mite count
    int sum = 0;
    int tssm_count = 0;
    int tssm_egg_count =0;
    int californicus_count = 0;
    int persimilis_count = 0;
    @Override
    public void run() {
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(mBitmap, PrePostProcessor.mInputWidth, PrePostProcessor.mInputHeight, true);
        final Tensor inputTensor = TensorImageUtils.bitmapToFloat32Tensor(resizedBitmap, PrePostProcessor.NO_MEAN_RGB, PrePostProcessor.NO_STD_RGB);
        IValue[] outputTuple = mModule.forward(IValue.from(inputTensor)).toTuple();
        final Tensor outputTensor = outputTuple[0].toTensor();
        final float[] outputs = outputTensor.getDataAsFloatArray();



        final ArrayList<Result> results =  PrePostProcessor.outputsToNMSPredictions(outputs, mImgScaleX, mImgScaleY, mIvScaleX, mIvScaleY, mStartX, mStartY);

      // show count result to the Textview (class and number)
        mResults2 = results;
        //iterate each bounding box
        for (Result result : mResults2) {
            clsind = PrePostProcessor.mClasses[result.classIndex];
           // classResultShow.setText(clsind);

            object_id = PrePostProcessor.mClasses[result.classIndex];
            object_score = result.score;

            float top = result.rect.top;
            float bottom = result.rect.bottom;
            float left = result.rect.left;
            float right = result.rect.right;


            Log.d("TAG","left:------------ "+left);
            Log.d("TAG","right:------------ "+right);
            Log.d("TAG","bottom:------------ "+bottom);
            Log.d("TAG","top:------------ "+top);


            Log.d("TAG","object id:------------ "+object_id);

            if (object_id.equals("tssm")){
                tssm_count++;
                Log.d("TAG","tssm number:------------ "+tssm_count);
            }
            if (object_id.equals("tssm_egg")){
                tssm_egg_count++;
            }
            if (object_id.equals("californicus")){
                californicus_count++;
            }
            if (object_id.equals("persimilis")){
                persimilis_count++;
            }

            sum++;
        }
        numberResultShow1.setText(""+tssm_count);
        numberResultShow2.setText(""+tssm_egg_count);
        numberResultShow3.setText(""+persimilis_count);
        numberResultShow4.setText(""+californicus_count);
        numberResultShow5.setText(""+sum);
        Log.d("TAG","Singal picture Number is "+sum);


        runOnUiThread(() -> {
            mButtonDetect.setEnabled(true);
            mButtonDetect.setText(getString(R.string.detect));
            mProgressBar.setVisibility(ProgressBar.INVISIBLE);
            mResultView.setResults(results);

            mResultView.invalidate();
            mResultView.setVisibility(View.VISIBLE);
        });
    }
}
