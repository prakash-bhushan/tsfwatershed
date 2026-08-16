package com.tatasteel.tsfwatershed.Usermanagement;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.tatasteel.tsfwatershed.API.ApiClient;
import com.tatasteel.tsfwatershed.API.ApiService;
import com.tatasteel.tsfwatershed.API.LoginRequest;
import com.tatasteel.tsfwatershed.API.LoginResponse;
import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.MainActivity;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.watersheduserform.Addfielddatacollectionbyemployee;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Callback;

public class Userlogin extends AppCompatActivity {
    private EditText inputEmail, inputPassword;
    private Button btnLogin;

    private ProgressDialog loadingDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserLoginData", MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        if (isLoggedIn) {
            startActivity(new Intent(Userlogin.this, Homedashbord.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_userlogin);

        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = inputEmail.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showAlert("Error !!", "Please enter both User Name and Password to continue.");
                return;
            }

            if (!isInternetAvailable()) {
                showNoInternetDialog();
                return;
            }

            showLoadingDialog();

            // Create a new thread to avoid NetworkOnMainThreadException
            new Thread(() -> {
                try {
                    OkHttpClient client = new OkHttpClient();

                    MediaType mediaType = MediaType.parse("application/json");
                    String jsonBody = "{ \"email\": \"" + email + "\", \"password\": \"" + password + "\" }";
                    RequestBody body = RequestBody.create(mediaType, jsonBody);

                    Request request = new Request.Builder()
                            .url("https://tsfwatershed.in/api/login")
                            .post(body)
                            .addHeader("Content-Type", "application/json")
                            .build();

                    Response response = client.newCall(request).execute();

                    assert response.body() != null;
                    String responseData = response.body().string();

                    runOnUiThread(() -> {
                        hideLoadingDialog();

                        if (response.isSuccessful()) {
                            try {
                                JSONObject jsonObject = new JSONObject(responseData);
                                String token = jsonObject.getString("token");
                                JSONObject userObject = jsonObject.getJSONObject("user");
                                String name = userObject.getString("name");
                                String emailreponce = userObject.getString("email");
                               // int userId = userObject.getInt("user_id");
                                int userId = userObject.getInt("id");
                                String mobile = userObject.getString("mobile");
                                int unit_id = userObject.getInt("unit_id");
                                int state_id = userObject.getInt("state_id");
                                int role_id = userObject.getInt("role_id");



                                // 🔒 Save login info locally
                                saveLoginData(token, name, emailreponce, userId, mobile,unit_id,state_id,role_id);

                                Toast.makeText(Userlogin.this, "Login Successful", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(Userlogin.this, Homedashbord.class);
                                startActivity(intent);
                                finish();

                            } catch (JSONException e) {
                                showAlert("Error", "Failed to parse response");
                                e.printStackTrace();
                            }
                        } else {
                            showAlert("Login Failed", "Invalid email or password");
                        }
                    });


                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        hideLoadingDialog();
                        showAlert("Error", "Something went wrong: " + e.getMessage());
                    });
                }
            }).start();
        });

    }

    private void saveLoginData(String token, String name, String email, int userId, String mobile,int unit_id,int state_id,int role_id) {
      SharedPreferences sharedPreferences = getSharedPreferences("UserLoginData", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("token", token);
        editor.putString("name", name);
        editor.putString("email", email);
        editor.putInt("user_id", userId);
        editor.putString("mobile", mobile);
        editor.putInt("unit_id", unit_id);
        editor.putInt("state_id", state_id);
        editor.putInt("role_id", role_id);
        editor.apply();
    }



    private void showAlert(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", null)
                .show();
    }

    // Internet check
    private boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }

    // Show no internet alert
    private void showNoInternetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("No Internet Connection")
                .setMessage("Please check your internet connection and try again.")
                .setCancelable(false)
                .setPositiveButton("OK", null)
                .show();
    }

    // Show loading
    private void showLoadingDialog() {
        if (loadingDialog == null) {
            loadingDialog = new ProgressDialog(this);
            loadingDialog.setMessage("Logging in...");
            loadingDialog.setCancelable(false);
        }
        loadingDialog.show();
    }

    // Hide loading
    private void hideLoadingDialog() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
}