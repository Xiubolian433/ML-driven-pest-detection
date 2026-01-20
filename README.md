# PestAI Smartphone-Project
This repo is usded for developing smartphone app for TSSM detection

gitignore file:
https://wenku.baidu.com/view/98c4506b2d3f5727a5e9856a561252d381eb2048.html?_wkts_=1671568087312&bdQuery=Android+studio+%E9%A1%B9%E7%9B%AE%E6%96%87%E4%BB%B6%E6%98%AF%E4%B8%8D%E6%98%AF%E9%83%BD%E5%BF%85%E9%A1%BB%E4%B8%8A%E4%BC%A0github



### Android_App_Integration stores a complete runnable project.

### Android_App_Modules stores several models that make up the project. Corresponding to different development stages of the project.


[Solved] failed to initialize editor in android studio
https://exerror.com/failed-to-initialize-editor-in-android-studio/

# Project Overview
This project implements the deployment of the YOLOv5 object detection model on the Android mobile terminal. A mobile application developed based on the YOLOv5 model that can use a mobile phone to take pictures and has image processing and recognition functions.


<img width="600" alt="detect" src=https://user-images.githubusercontent.com/89632568/221734420-61103dc1-e48b-4321-b2d4-4e6739d31180.png>
<img width="600" alt="detect" src=https://user-images.githubusercontent.com/89632568/221734450-0007ca06-7065-4383-a674-97d19c53c289.png>


# Architecture of Project

Project include three models "app", "gps_location" and "MySQLDatabase". "app" include all GUI interface and responsible for running YOLOv5 model. "gps_location" is mainly responsible for realizing the method of obtaining geographic location and latitude and longitude information. Then call in the app. "MySQLDatabase" responsible for all connection between database and Android Studio.


# Develope Tool Version

MySQL:8.0.31

Android Studio: Android Studio Dolphin | 2021.3.1 Patch 1.

Android Gradle Plugin Version:7.2.1

Gradle Version:7.4.2

Develop platform: Mac or Windows

# GUI Interface Desgin
### Login
![GUI1_logging](https://user-images.githubusercontent.com/89632568/208811369-1ab7b008-f76a-44cb-ac63-446893f3396e.png)

### SignUp
<img width="333" alt="sign" src="https://user-images.githubusercontent.com/89632568/208812733-1f66de56-010b-4bb1-9b0a-4a06c305c08a.png">


### GUI 2
![GUI2](https://user-images.githubusercontent.com/89632568/208811799-63455b62-5bb4-4b98-a512-258239d6c2b2.png)

### GUI 3
![GUI3](https://user-images.githubusercontent.com/89632568/208811866-79454e6e-0254-4429-8ceb-be2c8d1c29ae.png)

### GUI 4
![GUI4_detecte](https://user-images.githubusercontent.com/89632568/208811910-79b3e9a5-9ffc-4884-a26b-b23dbf5f0d40.png)

### GUI 5
![GUI5](https://user-images.githubusercontent.com/89632568/208811947-bf7c9120-b5c9-462a-8d1f-5dd7e6f31bfb.png)

### Data Analyze & Map
<img width="333" alt="newPieChart" src="https://user-images.githubusercontent.com/89632568/208812922-b44d8a47-a600-476c-9a16-84e89ba54c40.png">

### Map
![point_spatial_distruition](https://user-images.githubusercontent.com/89632568/208812891-532ea5d3-a233-47a6-b38d-00624150c684.png)



# Design Database
For this project, we use MySQL database and Android Studio to develop. And version of MySQL is 8.0.31. Version of Android Studio is Android Studio Dolphin | 2021.3.1 Patch 1.

## How to connect to MySQL.
Use JDBC MySQL drive. For Android Studio, version of JDBC only 5.1.49 can be accepted. Add package "mysql-connector-java-5.1.49.jar" under lib of project and "add as a library". You can find it at https://github.com/congliangzhou/Smartphone-Project/tree/main/Android_App_Modules/UserLogin/jar%E5%8C%85

<img width="351" alt="image" src="https://user-images.githubusercontent.com/89632568/203381811-f898403d-bc16-4d0f-a4d0-c69001902bec.png">

Then write connect code. For better management of project in the future, I separated the code for connecting to the database as a class.

<img width="963" alt="image" src="https://user-images.githubusercontent.com/89632568/203380378-c8a80ca2-ba31-49e0-aae5-65f064ab425d.png">

### For different databases, we only need to modify the IP address which you want to connect, database name, username and password. The most important thing is you must comfirm tables and database name is same in different databse, otherwise an error will show on the terminal. Base on develop experience, error is mostly cause by wrong SQL grammer, so please double check carefully.

### If you want to modify the name of database or tables, please fource on around the SQL code to modify names of database or names of tables you want.

### Again, please double check the names of database or tables are corresponding between database and Android Studio.

# Architecture of database
## 1. ER diagram of database
There are three entities. “user_info” has three attribute named "user name", "user email" and "user password"; “select_field” is used to store field information. The specific content includes field name, Date, State, City ZipCode and user_email_id. User_email_id is a foreign key used to confirm which user collects their own data. “pest_number_coordinates” is used to store result of model detection which include nine attributes, they are longitude and latitude of pictures, Pest_TSSM, Pest_TSSM_Egg, Pest_Persimilis, Pest_Californicus, Pest_Predatory_Mite_Eggs, date and Field_id. Field_id is a foreign key used to confirm which field user collects their own data. 
![image](https://user-images.githubusercontent.com/89632568/216870304-6135a5a0-5f54-49bd-9845-6451f66d5818.png)
## 2. Relationship Schema of database
This is the Relationship Schema of MySQL database. user_email is the primary key of the user_info. user_email_id is the foreign key of the select_field and Field_id is the foreign key of the pest_number_coordinates. Foreign keys are used to associate three tables.
![image](https://user-images.githubusercontent.com/89632568/216871459-49859608-9ee5-4768-a26e-afb8372280e4.png)
## 3. Database operation with Navicat 
![数据库](https://user-images.githubusercontent.com/89632568/203382054-da7c0ac8-82dd-42ee-8f79-9c6f33916783.PNG)

The User_info table stores login and registration information for users. The select_field table stores geographic location, time, state, and city information. The pest_numbers_coordinates table stores the latitude and longitude of the photo location, the date, and the number of insects. Through the foreign key setting, the three tables are combined together, so that different users can view their own specific information





