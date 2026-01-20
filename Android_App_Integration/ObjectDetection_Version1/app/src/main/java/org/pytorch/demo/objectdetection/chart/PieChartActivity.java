package org.pytorch.demo.objectdetection.chart;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.pytorch.demo.objectdetection.Activity_GUI5;
import org.pytorch.demo.objectdetection.R;

import java.sql.Date;
import java.util.ArrayList;

public class PieChartActivity extends AppCompatActivity {


    protected double Pest_TSSM_value = Activity_GUI5.pest_TSSM;
    protected double Pest_TSSM_Egg_value = Activity_GUI5.pest_TSSM_Egg;
    protected double Pest_Persimilis_value = Activity_GUI5.pest_Persimilis;
    protected double Pest_Californicus_value = Activity_GUI5.pest_Californicus;
    protected double Pest_PREDATORY_Mite_Eggs_value = Activity_GUI5.pest_PREDATORY_Mite_Eggs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pie_chart);


        PieChart pieChart = findViewById(R.id.pieChart);

        ArrayList<PieEntry> visitors = new ArrayList<>();
        visitors.add(new PieEntry((float) Pest_TSSM_value,"TSSM"));
        visitors.add(new PieEntry((float)Pest_TSSM_Egg_value,"TSSM_Egg"));
        visitors.add(new PieEntry((float)Pest_Persimilis_value,"Persimilis"));
        visitors.add(new PieEntry((float)Pest_Californicus_value,"Californicus"));
        visitors.add(new PieEntry((float)Pest_PREDATORY_Mite_Eggs_value,"Predatory_Mite_Eggs"));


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











