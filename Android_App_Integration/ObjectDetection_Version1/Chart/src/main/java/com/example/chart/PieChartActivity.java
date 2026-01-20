package com.example.chart;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;

public class PieChartActivity extends AppCompatActivity {

    public String longitude_value;
    public String latitude_value;
    public String Pest_TSSM_value;
    public String Pest_TSSM_Egg_value;
    public String Pest_Persimilis_value;
    public String Pest_Californicus_value;
    public String Pest_PREDATORY_Mite_Eggs_value;
    public String Date_value;
    public String Field_id_value;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pie_chart);


        PieChart pieChart = findViewById(R.id.pieChart);

        ArrayList<PieEntry> visitors = new ArrayList<>();
        visitors.add(new PieEntry(Float.parseFloat(longitude_value),"longitude"));
        visitors.add(new PieEntry(Float.parseFloat(latitude_value),"latitude"));
        visitors.add(new PieEntry(Float.parseFloat(Pest_TSSM_value),"Pest_TSSM"));
        visitors.add(new PieEntry(Float.parseFloat(Pest_TSSM_Egg_value),"Pest_TSSM_Egg"));
        visitors.add(new PieEntry(Float.parseFloat(Pest_Persimilis_value),"Pest_Persimilis"));
        visitors.add(new PieEntry(Float.parseFloat(Pest_Californicus_value),"Pest_Californicus"));
        visitors.add(new PieEntry(Float.parseFloat(Pest_PREDATORY_Mite_Eggs_value),"Pest_PREDATORY_Mite_Eggs"));
        visitors.add(new PieEntry(Float.parseFloat(Date_value),"Date"));
        visitors.add(new PieEntry(Float.parseFloat(Field_id_value),"Field_id"));

        PieDataSet pieDataSet = new PieDataSet(visitors,"Visitors");
        pieDataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        pieDataSet.setValueTextColor(Color.BLACK);
        pieDataSet.setValueTextSize(16f);

        PieData pieData = new PieData(pieDataSet);

        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Visitors");
        pieChart.animate();


    }
}











