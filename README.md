🚗 RiskRoute AI
AI-Powered Traffic Risk Prediction & Smart Route Assistant

RiskRoute AI is an Android application designed to predict road accident risk using AI and guide users with safer route insights based on environmental, driver, and road conditions.
The app provides real-time route visualization, risk reports, and clean Material 3 UI with modern Android development practices.

📱 Features
🔐 User System

Secure Login & Registration

One-time login using SharedPreferences

Logout with session clear

🛰 Journey Entry

Enter Source & Destination

Smart swap button

Popular destination quick chips

Validation for incorrect inputs

🧠 AI Prediction Module

Sends road condition data to backend API

Predicts:

✔ Risk Category (Low / Medium / High)

✔ Probability of Accident (%)

Smooth loading overlay animations

Error-handling for network or API failures

🗺 Interactive Map Screen

Displays route between Source → Destination

Distance calculation

Estimated travel time

“Open in Google Maps” button

Custom markers and route line

No user location required (privacy-friendly)

🎨 UI & UX

Material Design 3

Modern splash screen

Animated buttons

Smooth screen transitions

Professional risk badges and cards

🛠 Tech Stack
Component	Technology
Language	Java
UI Framework	XML + Material Components
Backend API	Retrofit2 + JSON
Database	SQLite (Local DB)
Map Integration	Google Maps SDK
Session Handling	SharedPreferences
Geocoding	Android Geocoder API
📂 Project Structure
app/
 ├── java/com.example.traffic_riskpredictapp/
 │     ├── LoginActivity.java
 │     ├── RegisterActivity.java
 │     ├── DashboardActivity.java
 │     ├── PredictionInputActivity.java
 │     ├── RiskFragment.java
 │     ├── MapFragment.java
 │     ├── ApiClient.java
 │     ├── ApiService.java
 │     ├── DBHelper.java
 │     ├── PredictionRequest.java
 │     ├── PredictionResponse.java
 │
 └── res/
       ├── layout/
       ├── drawable/
       ├── menu/
       ├── values/

🚀 How It Works
1️⃣ User logs in

Session saved → user stays logged in until logout.

2️⃣ User enters journey details

Starting point

Destination

Swap button

Popular destinations

3️⃣ AI Input Screen

User provides:

Weather

Road type

Driver details

Vehicle type

Lighting conditions

Traffic density

Speed limit

Accident severity

4️⃣ API Prediction

Backend returns:

risk level

confidence score

5️⃣ RiskFragment displays:

Animated badge

Confidence percentage

Risk report

6️⃣ MapFragment displays:

Route line

Distance

Time estimate

Open route in Google Maps

⚙️ Installation
Prerequisites

✔ Android Studio Ladybug / Hedgehog
✔ Google Maps API Key
✔ Working backend API

Steps

Clone the repository:

git clone https://github.com/your-username/RiskRouteAI.git


Add your Google Maps API Key in manifest:

<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_API_KEY"/>


Add the backend base URL in ApiClient.java:

public static final String BASE_URL = "https://your-api-endpoint.com/";


Build & run the project.

🧪 Testing Tips

Use mock source/destination values

Use known JSON inputs for prediction

Check network availability

Test logout & session persistence

Validate spinner selections and input fields

🔒 Privacy & Security

No location permissions required

No background tracking

User passwords stored locally using SQLite (not cloud)

Session storage with SharedPreferences

🛠 Troubleshooting
❗ Risk prediction takes time

Optimize API response or remove artificial delays.

❗ Map shows wrong/blank route

Ensure Geocoder works OR use simulated coordinates.

❗ Logout does not work

Make sure:

prefs.edit().clear().apply();


is used before launching LoginActivity.

📜 License

This project is open-source and free for educational use.
Add your preferred license here.

👨‍💻 Developer

Shoyeb Chaudhari
Android Developer | AI Automation | Full Stack Beginner
