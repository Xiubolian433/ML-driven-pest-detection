/* Copyright 2017 Esri
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.pytorch.demo.objectdetection.spatialanalysis;
//package net.joydao.startools.ssl;



import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.esri.arcgisruntime.ArcGISRuntimeEnvironment;
import com.esri.arcgisruntime.concurrent.Job;
import com.esri.arcgisruntime.concurrent.ListenableFuture;
import com.esri.arcgisruntime.data.Feature;
import com.esri.arcgisruntime.data.FeatureCollection;
import com.esri.arcgisruntime.data.FeatureCollectionTable;
import com.esri.arcgisruntime.data.Field;
import com.esri.arcgisruntime.geometry.Envelope;
import com.esri.arcgisruntime.geometry.GeometryType;
import com.esri.arcgisruntime.geometry.Point;
import com.esri.arcgisruntime.geometry.SpatialReferences;
import com.esri.arcgisruntime.layers.ArcGISMapImageLayer;
import com.esri.arcgisruntime.layers.FeatureCollectionLayer;
import com.esri.arcgisruntime.loadable.LoadStatus;
import com.esri.arcgisruntime.mapping.ArcGISMap;
import com.esri.arcgisruntime.mapping.BasemapStyle;
import com.esri.arcgisruntime.mapping.Viewpoint;
import com.esri.arcgisruntime.mapping.view.DefaultMapViewOnTouchListener;
import com.esri.arcgisruntime.mapping.view.GraphicsOverlay;
import com.esri.arcgisruntime.mapping.view.MapView;
import com.esri.arcgisruntime.sample.viewshedgeoprocessing.BuildConfig;
import com.esri.arcgisruntime.symbology.SimpleMarkerSymbol;
import com.esri.arcgisruntime.symbology.SimpleRenderer;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingFeatures;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingJob;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingLinearUnit;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingParameters;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingResult;
import com.esri.arcgisruntime.tasks.geoprocessing.GeoprocessingTask;

import org.pytorch.demo.objectdetection.Activity_GUI5;


public class MainActivityGeo extends AppCompatActivity {

    private static final String TAG = MainActivityGeo.class.getSimpleName();

    private MapView mMapView;
    private GeoprocessingTask mGeoprocessingTask;
    private GeoprocessingJob mGeoprocessingJob;

    private GraphicsOverlay mInputGraphicsOverlay;
    private GraphicsOverlay mResultGraphicsOverlay;
    // objects that implement Loadable must be class fields to prevent being garbage collected before loading
    private FeatureCollectionTable mFeatureCollectionTable;
    private View mLoadingView;
    private boolean mIsCanceled;
    //Private String tssm;

    //double[][] pest_array = Activity_GUI5.pest_array_final;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.esri.arcgisruntime.sample.viewshedgeoprocessing.R.layout.activity_main_geo);

        // authentication with an API key or named user is required to access basemaps and other
        // location services
        ArcGISRuntimeEnvironment.setApiKey(BuildConfig.API_KEY);

        mIsCanceled = false;

        mInputGraphicsOverlay = new GraphicsOverlay();
        mResultGraphicsOverlay = new GraphicsOverlay();

        // inflate MapView and the LoadingView from layout
        mMapView = findViewById(com.esri.arcgisruntime.sample.viewshedgeoprocessing.R.id.mapView);
        mLoadingView = findViewById(com.esri.arcgisruntime.sample.viewshedgeoprocessing.R.id.loadingView);
        // create a map with a topographic basemap
        //ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_TOPOGRAPHIC);
        ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_IMAGERY);



        // set the map to be displayed in this view
        mMapView.setMap(map);
//        double[][] pest_array = {{-82.141946, 29.404835,1,3,4,6,7},{-82.142128,29.404831,3,4,5,6,7},{-82.142028,29.404694,8,3,5,2,4},{-82.141728,29.404845,1,4,2,3,6},
//                {-82.142310,29.404809,3,5,7,3,4}, {-82.141597,29.404984,8,5,6,4,2},{-82.141457,29.404897,2,5,1,5,3},{-82.141854,29.404527,8,5,3,7,5},{-82.141345,29.405024,1,2,3,4,5}};
        double[][] pest_array = {{-82.141946, 29.404835,1,3,4,6,7},{-82.142128,29.404831,3,4,5,6,7},{-82.142028,29.404694,8,3,5,2,4},{-82.141728,29.404845,1,4,2,3,6},
                {-82.142310,29.404809,3,5,7,3,4}, {-82.141597,29.404984,8,5,6,4,2},{-82.141457,29.404897,2,5,1,5,3},{-82.141854,29.404527,8,5,3,7,5}};
        //mMapView.setViewpoint(new Viewpoint(45.3790, 6.8490, 100000));

        //define the largest and smallest value for both longitude and latitude based on first two values
        double longitude_col_min;
        double longitude_col_max;
        double latitude_col_min;
        double latitude_col_max;
        //longitude
        if(pest_array[0][0] > pest_array[1][0]){
            longitude_col_min = pest_array[1][0];
            longitude_col_max = pest_array[0][0];
        }else{
            longitude_col_min = pest_array[0][0];
            longitude_col_max = pest_array[1][0];
        }
        //latitude
        if(pest_array[0][1] > pest_array[1][1]){
            latitude_col_min = pest_array[1][1];
            latitude_col_max = pest_array[0][1];
        }else{
            latitude_col_min = pest_array[0][1];
            latitude_col_max = pest_array[1][1];
        }
        //finding the largest and smallest values
        for(int i=2; i<pest_array.length; i++){
            if (pest_array[i][0] < longitude_col_min){
                longitude_col_min = pest_array[i][0];
            }
            if (pest_array[i][0] > longitude_col_max){
                longitude_col_max = pest_array[i][0];
            }
            if (pest_array[i][1] < latitude_col_min){
                latitude_col_min = pest_array[i][1];
            }
            if (pest_array[i][1] > latitude_col_max){
                latitude_col_max = pest_array[i][1];
            }
        }


        Envelope initialExtent = new Envelope( longitude_col_max, latitude_col_min, longitude_col_min, latitude_col_max,
                SpatialReferences.getWgs84());


        // create a viewpoint from envelope
        Viewpoint viewpoint = new Viewpoint(initialExtent);

        // set initial map extent
        mMapView.setViewpoint(viewpoint);


        // create feature collection and add to the map as a layer
        FeatureCollection featureCollection = new FeatureCollection();
        FeatureCollectionLayer featureCollectionLayer = new FeatureCollectionLayer(featureCollection);
        map.getOperationalLayers().add(featureCollectionLayer);




        // defines the schema for the geometry's attribute
        List<Field> pointFields = new ArrayList<>();
        pointFields.add(Field.createDouble("longitude", "longitude Name"));
        pointFields.add(Field.createDouble("latitude", "latitude Name"));
        pointFields.add(Field.createDouble("tssm", "TSSM Number"));
        pointFields.add(Field.createDouble("tssm_egg", "TSSM Egg Number"));
        pointFields.add(Field.createDouble("persimilis", "Persimilis Number"));
        pointFields.add(Field.createDouble("californicus", "Californicus Number"));
        pointFields.add(Field.createDouble("predatory_mite_egg", "Predatory Mite Egg Number"));

        // a feature collection table that creates point geometry
        FeatureCollectionTable pointsTable = new FeatureCollectionTable(pointFields, GeometryType.POINT, SpatialReferences.getWgs84());

        // set a default symbol for features in the collection table
        SimpleMarkerSymbol markerSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, 0xFFFF0000, 18);
        SimpleRenderer renderer = new SimpleRenderer(markerSymbol);
        pointsTable.setRenderer(renderer);

        // add feature collection table to feature collection
        featureCollection.getTables().add(pointsTable);



        // create feature using the collection table by passing an attribute and geometry
        //HashMap example: https://www.geeksforgeeks.org/java-util-hashmap-in-java-with-examples/
        Map<String, Object> attributes = new HashMap<>();
//        Point pointTemp = new Point(0, 0, SpatialReferences.getWgs84());
//        Feature addedFeature0 = pointsTable.createFeature(attributes, pointTemp);
        //iterate every row
        for(int rows=0;rows<pest_array.length;rows++) {
            //adding attributes value to the point
            attributes.put(pointFields.get(0).getName(), pest_array[rows][0]);
            attributes.put(pointFields.get(1).getName(), pest_array[rows][1]);
            attributes.put(pointFields.get(2).getName(), pest_array[rows][2]);
            attributes.put(pointFields.get(3).getName(), pest_array[rows][3]);
            attributes.put(pointFields.get(4).getName(), pest_array[rows][4]);
            attributes.put(pointFields.get(5).getName(), pest_array[rows][5]);
            attributes.put(pointFields.get(6).getName(), pest_array[rows][6]);

            System.out.println("This is a test=====================" + pest_array[rows][0]);
            System.out.println("This is a test=====================" + pest_array[rows][1]);
            System.out.println("This is a test=====================" + pest_array[rows][2]);
            System.out.println("This is a test=====================" + pest_array[rows][3]);
            System.out.println("This is a test=====================" + pest_array[rows][4]);
            System.out.println("This is a test=====================" + pest_array[rows][5]);
            System.out.println("This is a test=====================" + pest_array[rows][6]);


            Point point0 = new Point(pest_array[rows][0], pest_array[rows][1], SpatialReferences.getWgs84());
            Feature addedFeature0 = pointsTable.createFeature(attributes, point0);

            // add feature to collection table
            pointsTable.addFeatureAsync(addedFeature0);

//            System.out.println("getTotalFeatureCount=====================" + pointsTable.getTotalFeatureCount());
//            System.out.println("getTotalFeatureCount=====================" + pointsTable.getDisplayName());
        }


        //SSLAgent.getInstance().trustAllHttpsCertificates();
        mGeoprocessingTask = new GeoprocessingTask("https://10.242.84.32/arcgis/rest/services/Smartphone_pest_detection/Kriging/GPServer/Kriging");

        //mGeoprocessingTask = new GeoprocessingTask("https://if-abe-gg26ch2:6443/arcgis/rest/services/Smartphone_pest_detection/Kriging/GPServer/Kriging");
        //mGeoprocessingTask = new GeoprocessingTask("https://10.242.84.32:6443/arcgis/rest/services/Smartphone_pest_detection/Kriging/GPServer/Kriging");


        mMapView.setOnTouchListener(new DefaultMapViewOnTouchListener(getApplicationContext(), mMapView) {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                android.graphics.Point screenPoint = new android.graphics.Point(Math.round(e.getX()), Math.round(e.getY()));
                Point mapPoint = mMapView.screenToLocation(screenPoint);
                //addGraphicForPoint(mapPoint);
                //calculateViewshedAt(mapPoint);
                System.out.println("getTotalFeatureCount--------=====================" + pointsTable.getTotalFeatureCount());
                System.out.println("pointsTable--------=====================" + pointsTable.getLayerInfo());
                System.out.println("Fields of the pointsTable--------=====================" + pointsTable.getFields().get(1));

                spatialInterpolation(pointsTable);
                return super.onSingleTapConfirmed(e);
            }
        });

    }





    /**
     * spatial interpolation by using performGeoprocessing.
     *
     * param: feature layer in coordinates.
     */

    private void spatialInterpolation(FeatureCollectionTable featureCollectionTable) {
        // display the LoadingView while calculating the Viewshed
        mLoadingView.setVisibility(View.VISIBLE);

        // remove previous graphics
        mResultGraphicsOverlay.getGraphics().clear();

        // cancel any previous job
        if (mGeoprocessingJob != null) {
            mGeoprocessingJob.cancelAsync();
        }

//        List<Field> fields = new ArrayList<>(1);
//        // create field with same alias as name
//        Field field = Field.createString("observer", "", 8);
//        fields.add(field);
//
//        // create feature collection table for point geometry
//        mFeatureCollectionTable = new FeatureCollectionTable(fields, GeometryType.POINT, point.getSpatialReference());
//        mFeatureCollectionTable.loadAsync();
//
//        mFeatureCollectionTable = pointLayer;
//        mFeatureCollectionTable.loadAsync();

        // create a new feature and assign the geometry
//        Feature newFeature = mFeatureCollectionTable.createFeature();
        //newFeature.setGeometry(point);

//        // add newFeature and call performGeoprocessing on done loading
//        mFeatureCollectionTable.addFeatureAsync(newFeature);
//        mFeatureCollectionTable.addDoneLoadingListener(() -> {
//            if (mFeatureCollectionTable.getLoadStatus() == LoadStatus.LOADED) {
//                //performGeoprocessing(mFeatureCollectionTable);
//            }
//        });
        performGeoprocessing(featureCollectionTable);

    }



    /**
     * Creates a GeoprocessingJob from the GeoprocessingTask. Displays the resulting viewshed on the map.
     *
     * @param featureCollectionTable containing the observation point.
     */
    private void performGeoprocessing(final FeatureCollectionTable featureCollectionTable) {
        // geoprocessing parameters
        final ListenableFuture<GeoprocessingParameters> parameterFuture = mGeoprocessingTask.createDefaultParametersAsync();
        parameterFuture.addDoneListener(() -> {
            try {
                GeoprocessingParameters parameters = parameterFuture.get();
                parameters.setProcessSpatialReference(featureCollectionTable.getSpatialReference());
                parameters.setOutputSpatialReference(featureCollectionTable.getSpatialReference());

                // use the feature collection table to create the required GeoprocessingFeatures input
                parameters.getInputs().put("in_point_features", new GeoprocessingFeatures(featureCollectionTable));
                parameters.getInputs().put("cell_size", new GeoprocessingLinearUnit(1.987999999983E-05));
                //String tssm = featureCollectionTable.getFields().get(2).getName();
                //parameters.getInputs().put("z_field", new GeoprocessingString(featureCollectionTable.getFields().get(2).getName()));

                //CL: change the viewshed distance
                //GP service paramaters link: https://sampleserver6.arcgisonline.com/arcgis/rest/services/Viewshed/GPServer/Viewshed
                //parameters.getInputs().put("Viewshed_Distance", new GeoprocessingLinearUnit(500));

                // initialize job from mGeoprocessingTask
                mGeoprocessingJob = mGeoprocessingTask.createJob(parameters);

                // start the job
                mGeoprocessingJob.start();




                // create a dialog to show progress of the geoprocessing job
                final ProgressDialog progressDialog = new ProgressDialog(this);
                progressDialog.setTitle("Running geoprocessing job");
                progressDialog.setIndeterminate(false);
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.setMax(100);
                progressDialog.setCancelable(false);
                progressDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", (dialog, which) -> {
                    dialog.dismiss();
                    // set canceled flag to true
                    mIsCanceled = true;
                    mGeoprocessingJob.cancelAsync();
                });
                progressDialog.show();

                // update progress
                mGeoprocessingJob.addProgressChangedListener(() -> progressDialog.setProgress(mGeoprocessingJob.getProgress()));

                mGeoprocessingJob.addJobDoneListener(() -> {
                    progressDialog.dismiss();


//                // listen for job success
//                mGeoprocessingJob.addJobDoneListener(() -> {
//                    // hide the LoadingView when job is done loading
//                    mLoadingView.setVisibility(View.GONE);
                    if (mGeoprocessingJob.getStatus() == Job.Status.SUCCEEDED) {


                        Log.i(TAG, "Job succeeded.");

                        GeoprocessingResult geoprocessingResult = mGeoprocessingJob.getResult();
                        final ArcGISMapImageLayer hotspotMapImageLayer = geoprocessingResult.getMapImageLayer();

                        //GeoprocessingRaster resultrasters = geoprocessingResult.getOutputs().get("Hotspot_Raster");

                        // add the new layer to the map
                        mMapView.getMap().getOperationalLayers().add(hotspotMapImageLayer);

                        hotspotMapImageLayer.addDoneLoadingListener(() -> {
                            if (hotspotMapImageLayer.getLoadStatus() == LoadStatus.LOADED) {
                                // set the map viewpoint to the MapImageLayer, once loaded
                                mMapView.setViewpointGeometryAsync(hotspotMapImageLayer.getFullExtent());
                            } else {
                                Toast.makeText(this, "Error loading hot spot image layer: " + hotspotMapImageLayer.getLoadError().getCause().getMessage(),
                                        Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error loading hot spot image layer: " + hotspotMapImageLayer.getLoadError().getCause().getMessage());
                            }
                        });
                    } else if (mIsCanceled) {
                        Toast.makeText(this, "Job canceled.", Toast.LENGTH_SHORT).show();
                        Log.i(TAG, "Job cancelled.");
                    } else {
                        Log.e(TAG, "Job did not succeed!");
                        Toast.makeText(this, "Job did not succeed!", Toast.LENGTH_LONG).show();

                        System.out.println("Geoprocessing task Uri:=====================" + mGeoprocessingTask.getUri());
                        //System.out.println("Geoprocessing task error info:=====================" + mGeoprocessingTask.getLoadError());
                        System.out.println("Geoprocessing task error info:=====================" + mGeoprocessingTask.getLoadError().getCause());
                    }

//                        GeoprocessingResult geoprocessingResult = mGeoprocessingJob.getResult();
//                        // get the viewshed from geoprocessingResult
//                        GeoprocessingFeatures resultFeatures = (GeoprocessingFeatures) geoprocessingResult.getOutputs()
//                                .get("Viewshed_Result");
//                        FeatureSet featureSet = resultFeatures.getFeatures();
//                        for (Feature feature : featureSet) {
//                            Graphic graphic = new Graphic(feature.getGeometry());
//                            mResultGraphicsOverlay.getGraphics().add(graphic);
//                        }
//                    } else {
//                        String error = "Geoprocessing result failed: " + mGeoprocessingJob.getError().getCause().getMessage();
//                        Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show();
//                        Log.e(TAG, error);
//                    }
                });
            } catch (InterruptedException | ExecutionException e) {
                String error = "Error getting geoprocessing result: " + e.getMessage();
                Toast.makeText(MainActivityGeo.this, error, Toast.LENGTH_LONG).show();
                Log.e(TAG, error);
            }
        });
    }





    //above is my code
















//
//    /**
//     * Creates a Point Feature Collection Table with one Point and adds it to the Feature collection that was passed.
//     *
//     * @param featureCollection that the point Feature Collection Table will be added to
//     */
//    private void createPointTable(FeatureCollection featureCollection) {
//
//        // defines the schema for the geometry's attribute
//        List<Field> pointFields = new ArrayList<>();
//        pointFields.add(Field.createDouble("longitude", "longitude Name"));
//        pointFields.add(Field.createDouble("latitude", "latitude Name"));
//        pointFields.add(Field.createDouble("tssm", "TSSM Number"));
//        pointFields.add(Field.createDouble("tssm_egg", "TSSM Egg Number"));
//        pointFields.add(Field.createDouble("persimilis", "Persimilis Number"));
//        pointFields.add(Field.createDouble("californicus", "Californicus Number"));
//        pointFields.add(Field.createDouble("predatory_mite_egg", "Predatory Mite Egg Number"));
//
//        // a feature collection table that creates point geometry
//        FeatureCollectionTable pointsTable = new FeatureCollectionTable(pointFields, GeometryType.POINT, SpatialReferences.getWgs84());
//
//        // set a default symbol for features in the collection table
//        SimpleMarkerSymbol markerSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, 0xFFFF0000, 18);
//        SimpleRenderer renderer = new SimpleRenderer(markerSymbol);
//        pointsTable.setRenderer(renderer);
//
//        // add feature collection table to feature collection
//        featureCollection.getTables().add(pointsTable);
//
//
//
//        //simulate some coordinates and pest counting data for testing
//        //Object[][] object_array = new Object[1024][7];
//        double[][] pest_array = {{-82.141946, 29.404835,1,3,4,6,7},{-82.142128,29.404831,3,4,5,6,7},{-82.142028,29.404694,8,3,5,2,4},{-82.141728,29.404845,1,4,2,3,6},
//                {-82.142310,29.404809,3,5,7,3,4}, {-82.141597,29.404984,8,5,6,4,2},{-82.141457,29.404897,2,5,1,5,3},{-82.141854,29.404527,8,5,3,7,5},{-82.141345,29.405024,1,2,3,4,5}};
//
////    double[][] pest_array = {{-82.142289,29.404765,3,5,7,3,4}, {-82.141614,29.404971,8,5,6,4,2},{-82.141465,29.404696,2,5,1,5,3},{-82.141630,29.404551,8,5,3,7,5}};
//
//
//        // create feature using the collection table by passing an attribute and geometry
//        //HashMap example: https://www.geeksforgeeks.org/java-util-hashmap-in-java-with-examples/
//        Map<String, Object> attributes = new HashMap<>();
//
//        //iterate every row
//        for(int rows=0;rows<pest_array.length;rows++){
//            //adding attributes value to the point
//            attributes.put(pointFields.get(0).getName(), pest_array[rows][0]);
//            attributes.put(pointFields.get(1).getName(), pest_array[rows][1]);
//            attributes.put(pointFields.get(2).getName(), pest_array[rows][2]);
//            attributes.put(pointFields.get(3).getName(), pest_array[rows][3]);
//            attributes.put(pointFields.get(4).getName(), pest_array[rows][4]);
//            attributes.put(pointFields.get(5).getName(), pest_array[rows][5]);
//            attributes.put(pointFields.get(6).getName(), pest_array[rows][6]);
//
//            System.out.println("This is a test====================="+pest_array[rows][0]);
//            System.out.println("This is a test====================="+pest_array[rows][1]);
//            System.out.println("This is a test====================="+pest_array[rows][2]);
//            System.out.println("This is a test====================="+pest_array[rows][3]);
//            System.out.println("This is a test====================="+pest_array[rows][4]);
//            System.out.println("This is a test====================="+pest_array[rows][5]);
//            System.out.println("This is a test====================="+pest_array[rows][6]);
//
//
//            Point point0 = new Point(pest_array[rows][0], pest_array[rows][1], SpatialReferences.getWgs84());
//            Feature addedFeature0 = pointsTable.createFeature(attributes, point0);
//            // add feature to collection table
//            pointsTable.addFeatureAsync(addedFeature0);
//
//
//        }
//
//








//
//        /**
//     * Find largest and smallest value for both longitude and latitude.
//     *
//     * param: pest coordinates array
//     */
//    private void addGraphicForPoint(double[][] pest_array){
//        // remove existing graphics
//        //define the largest and smallest value for both longitude and latitude based on first two values
//        double longitude_col_min;
//        double longitude_col_max;
//        double latitude_col_min;
//        double latitude_col_max;
//        //longitude
//        if(pest_array[0][0] > pest_array[1][0]){
//            longitude_col_min = pest_array[1][0];
//            longitude_col_max = pest_array[0][0];
//        }else{
//            longitude_col_min = pest_array[0][0];
//            longitude_col_max = pest_array[1][0];
//        }
//        //latitude
//        if(pest_array[0][1] > pest_array[1][1]){
//            latitude_col_min = pest_array[1][1];
//            latitude_col_max = pest_array[0][1];
//        }else{
//            latitude_col_min = pest_array[0][1];
//            latitude_col_max = pest_array[1][1];
//        }
//        //finding the largest and smallest values
//        for(int i=2; i<pest_array.length; i++){
//            if (pest_array[i][0] < longitude_col_min){
//                longitude_col_min = pest_array[i][0];
//            }
//            if (pest_array[i][0] > longitude_col_max){
//                longitude_col_max = pest_array[i][0];
//            }
//            if (pest_array[i][1] < latitude_col_min){
//                latitude_col_min = pest_array[i][1];
//            }
//            if (pest_array[i][1] > latitude_col_max){
//                latitude_col_max = pest_array[i][1];
//            }
//
//        return new Object[] {longitude_col_max, latitude_col_min, longitude_col_min, latitude_col_max};
//            return new Object[] { longitude_col_max, latitude_col_min, longitude_col_min, latitude_col_max };
//        }
//
//    }














//CL: code below is for viewshed geoprocessing
//
//
//public class MainActivity extends AppCompatActivity {
//
//    private static final String TAG = MainActivity.class.getSimpleName();
//
//    private MapView mMapView;
//    private GeoprocessingTask mGeoprocessingTask;
//    private GeoprocessingJob mGeoprocessingJob;
//
//    private GraphicsOverlay mInputGraphicsOverlay;
//    private GraphicsOverlay mResultGraphicsOverlay;
//    // objects that implement Loadable must be class fields to prevent being garbage collected before loading
//    private FeatureCollectionTable mFeatureCollectionTable;
//    private View mLoadingView;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main);
//
//        // authentication with an API key or named user is required to access basemaps and other
//        // location services
//        ArcGISRuntimeEnvironment.setApiKey(BuildConfig.API_KEY);
//
//        mInputGraphicsOverlay = new GraphicsOverlay();
//        mResultGraphicsOverlay = new GraphicsOverlay();
//
//        // inflate MapView and the LoadingView from layout
//        mMapView = findViewById(R.id.mapView);
//        mLoadingView = findViewById(R.id.loadingView);
//        // create a map with a topographic basemap
//        ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_TOPOGRAPHIC);
//        //ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_IMAGERY);
//        // set the map to be displayed in this view
//        mMapView.setMap(map);
//        mMapView.setViewpoint(new Viewpoint(45.3790, 6.8490, 100000));
//
//        // renderer for graphics overlays
//        SimpleMarkerSymbol pointSymbol = new SimpleMarkerSymbol(SimpleMarkerSymbol.Style.CIRCLE, Color.RED, 10);
//        SimpleRenderer renderer = new SimpleRenderer(pointSymbol);
//        mInputGraphicsOverlay.setRenderer(renderer);
//
//        int fillColor = Color.argb(120, 226, 119, 40);
//        FillSymbol fillSymbol = new SimpleFillSymbol(SimpleFillSymbol.Style.SOLID, fillColor, null);
//        mResultGraphicsOverlay.setRenderer(new SimpleRenderer(fillSymbol));
//
//        // add graphics overlays to the map view
//        mMapView.getGraphicsOverlays().add(mResultGraphicsOverlay);
//        mMapView.getGraphicsOverlays().add(mInputGraphicsOverlay);
//
//        //mGeoprocessingTask = new GeoprocessingTask("https://if-abe-gg26ch2:6443/arcgis/rest/services/Smartphone_pest_detection/Kriging/GPServer/Kriging");
//        //mGeoprocessingTask = new GeoprocessingTask(getString(R.string.viewshed_service));
//        mGeoprocessingTask = new GeoprocessingTask("https://sampleserver6.arcgisonline.com/arcgis/rest/services/Viewshed/GPServer/Viewshed");
//
//        mMapView.setOnTouchListener(new DefaultMapViewOnTouchListener(getApplicationContext(), mMapView) {
//            @Override
//            public boolean onSingleTapConfirmed(MotionEvent e) {
//                android.graphics.Point screenPoint = new android.graphics.Point(Math.round(e.getX()), Math.round(e.getY()));
//                Point mapPoint = mMapView.screenToLocation(screenPoint);
//                addGraphicForPoint(mapPoint);
//                calculateViewshedAt(mapPoint);
//                return super.onSingleTapConfirmed(e);
//            }
//        });
//    }
//
//    /**
//     * Adds a graphic at the chosen mapPoint.
//     *
//     * @param point in MapView coordinates.
//     */
//    private void addGraphicForPoint(Point point) {
//        // remove existing graphics
//        mInputGraphicsOverlay.getGraphics().clear();
//
//        // new graphic
//        Graphic graphic = new Graphic(point);
//
//        // add new graphic to the graphics overlay
//        mInputGraphicsOverlay.getGraphics().add(graphic);
//    }
//
//    /**
//     * Uses the given point to create a FeatureCollectionTable which is passed to performGeoprocessing.
//     *
//     * @param point in MapView coordinates.
//     */
//    private void calculateViewshedAt(Point point) {
//        // display the LoadingView while calculating the Viewshed
//        mLoadingView.setVisibility(View.VISIBLE);
//
//        // remove previous graphics
//        mResultGraphicsOverlay.getGraphics().clear();
//
//        // cancel any previous job
//        if (mGeoprocessingJob != null) {
//            mGeoprocessingJob.cancelAsync();
//        }
//
//        List<Field> fields = new ArrayList<>(1);
//        // create field with same alias as name
//        Field field = Field.createString("observer", "", 8);
//        fields.add(field);
//
//        // create feature collection table for point geometry
//        mFeatureCollectionTable = new FeatureCollectionTable(fields, GeometryType.POINT, point.getSpatialReference());
//        mFeatureCollectionTable.loadAsync();
//
//        // create a new feature and assign the geometry
//        Feature newFeature = mFeatureCollectionTable.createFeature();
//        newFeature.setGeometry(point);
//
//        // add newFeature and call performGeoprocessing on done loading
//        mFeatureCollectionTable.addFeatureAsync(newFeature);
//        mFeatureCollectionTable.addDoneLoadingListener(() -> {
//            if (mFeatureCollectionTable.getLoadStatus() == LoadStatus.LOADED) {
//                performGeoprocessing(mFeatureCollectionTable);
//            }
//        });
//
//    }
//
//    /**
//     * Creates a GeoprocessingJob from the GeoprocessingTask. Displays the resulting viewshed on the map.
//     *
//     * @param featureCollectionTable containing the observation point.
//     */
//    private void performGeoprocessing(final FeatureCollectionTable featureCollectionTable) {
//        // geoprocessing parameters
//        final ListenableFuture<GeoprocessingParameters> parameterFuture = mGeoprocessingTask.createDefaultParametersAsync();
//        parameterFuture.addDoneListener(() -> {
//            try {
//                GeoprocessingParameters parameters = parameterFuture.get();
//                parameters.setProcessSpatialReference(featureCollectionTable.getSpatialReference());
//                parameters.setOutputSpatialReference(featureCollectionTable.getSpatialReference());
//
//                // use the feature collection table to create the required GeoprocessingFeatures input
//                parameters.getInputs().put("Input_Observation_Point", new GeoprocessingFeatures(featureCollectionTable));
//
//
//                //CL: change the viewshed distance
//                //GP service paramaters link: https://sampleserver6.arcgisonline.com/arcgis/rest/services/Viewshed/GPServer/Viewshed
//                parameters.getInputs().put("Viewshed_Distance", new GeoprocessingLinearUnit(5000));
//
//                // initialize job from mGeoprocessingTask
//                mGeoprocessingJob = mGeoprocessingTask.createJob(parameters);
//
//                // start the job
//                mGeoprocessingJob.start();
//
//                // listen for job success
//                mGeoprocessingJob.addJobDoneListener(() -> {
//                    // hide the LoadingView when job is done loading
//                    mLoadingView.setVisibility(View.GONE);
//                    if (mGeoprocessingJob.getStatus() == Job.Status.SUCCEEDED) {
//                        GeoprocessingResult geoprocessingResult = mGeoprocessingJob.getResult();
//                        // get the viewshed from geoprocessingResult
//                        GeoprocessingFeatures resultFeatures = (GeoprocessingFeatures) geoprocessingResult.getOutputs()
//                                .get("Viewshed_Result");
//                        FeatureSet featureSet = resultFeatures.getFeatures();
//                        for (Feature feature : featureSet) {
//                            Graphic graphic = new Graphic(feature.getGeometry());
//                            mResultGraphicsOverlay.getGraphics().add(graphic);
//                        }
//                    } else {
//                        String error = "Geoprocessing result failed: " + mGeoprocessingJob.getError().getCause().getMessage();
//                        Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show();
//                        Log.e(TAG, error);
//                    }
//                });
//            } catch (InterruptedException | ExecutionException e) {
//                String error = "Error getting geoprocessing result: " + e.getMessage();
//                Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show();
//                Log.e(TAG, error);
//            }
//        });
//    }







    @Override
    protected void onResume() {
        super.onResume();
        mMapView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mMapView.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mMapView.dispose();
    }
}
