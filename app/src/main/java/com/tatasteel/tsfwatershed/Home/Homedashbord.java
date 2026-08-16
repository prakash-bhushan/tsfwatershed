package com.tatasteel.tsfwatershed.Home;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.tatasteel.tsfwatershed.Adapter.SliderAdapter;
import com.tatasteel.tsfwatershed.MainActivity;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Usermanagement.Userlogin;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.databinding.ActivityHomedashbordBinding;

import java.util.Arrays;
import java.util.List;

import me.relex.circleindicator.CircleIndicator3;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Homedashbord extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityHomedashbordBinding binding;
    private ProgressDialog loadingDialog;
    private DBHelper dbHelper;   // 👈 add this

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomedashbordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.appBarHomedashbord.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_slideshow)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_homedashbord);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        dbHelper = new DBHelper(this);
        //  SharedPreferences sharedPreferences = getSharedPreferences("UserLoginData", MODE_PRIVATE);
        //  String email = sharedPreferences.getString("email", "Unknown");
        View headerView = navigationView.getHeaderView(0);
        TextView textUserName = headerView.findViewById(R.id.textUserName);

// Get name from SharedPreferences
        SharedPreferences sharedPreferencesuser = getSharedPreferences("UserLoginData", MODE_PRIVATE);
        String userName = sharedPreferencesuser.getString("email", "Unknown User");
        int unit_id = sharedPreferencesuser.getInt("unit_id", 0);
        int state_id = sharedPreferencesuser.getInt("state_id", 0);
        int role_id = sharedPreferencesuser.getInt("role_id", 0);

        if (textUserName != null) {
            textUserName.setText(userName);
        } else {
            Log.e("Homedashbord", "Header textUserName not found!");
        }
        //  textUserName.setText(userName);

        ViewPager2 viewPager2 = findViewById(R.id.imageSlider);
        CircleIndicator3 indicator = findViewById(R.id.indicator);
        List<Integer> images = Arrays.asList(
                R.drawable.img1,
                R.drawable.img2,
                R.drawable.img3,
                R.drawable.img4
        );

        SliderAdapter adapter = new SliderAdapter(this, images);
        viewPager2.setAdapter(adapter);
        indicator.setViewPager(viewPager2);

        // Auto slide logic
        Handler sliderHandler = new Handler(Looper.getMainLooper());
        Runnable sliderRunnable = new Runnable() {
            @Override
            public void run() {
                int currentItem = viewPager2.getCurrentItem();
                int nextItem = (currentItem + 1) % images.size();
                viewPager2.setCurrentItem(nextItem, true);
                sliderHandler.postDelayed(this, 2000); // 2 seconds delay
            }
        };

// Start auto-slide
        sliderHandler.postDelayed(sliderRunnable, 2000);


        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 2000); // reset timer
            }
        });

        NavigationUI.setupWithNavController(navigationView, navController);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_slideshow) {
                // 🔐 Handle logout
                SharedPreferences sharedPreferences = getSharedPreferences("UserLoginData", MODE_PRIVATE);
                String token = sharedPreferences.getString("token", null);
                showLoadingDialog();
                new Thread(() -> {
                    try {
                        OkHttpClient client = new OkHttpClient();

                        // Usually logout doesn't need a body, but if your API needs it, include it
                        MediaType mediaType = MediaType.parse("application/json");
                        RequestBody body = RequestBody.create(mediaType, "{}"); // or you can send email/password if needed

                        Request request = new Request.Builder()
                                .url("https://tsfwatershed.in/api/logout")
                                .post(body)
                                .addHeader("Authorization", "Bearer " + token)
                                .addHeader("Content-Type", "application/json")
                                .build();

                        Response response = client.newCall(request).execute();
                        String responseData = response.body().string();

                        runOnUiThread(() -> {
                            hideLoadingDialog();
                            if (response.isSuccessful()) {
                                clearAllTables();
                                // ✅ Clear SharedPreferences
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.clear();
                                editor.apply();


                                // 🔄 Navigate to login screen
                                Intent intent = new Intent(Homedashbord.this, Userlogin.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();

                                //delete all the table data from table



                            } else {
                                // showAlert("Logout Failed", "Server responded with error");
                            }
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            hideLoadingDialog();
                            // showAlert("Error", "Something went wrong: " + e.getMessage());
                        });
                    }
                }).start();

//                SharedPreferences.Editor editor = sharedPreferences.edit();
//                editor.clear();
//                editor.apply();
//               // Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
//
//                // 🔄 Go to login screen
//                Intent intent = new Intent(Homedashbord.this, MainActivity.class); // change to your Login Activity
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clear back stack
//                startActivity(intent);
//                finish();
                return true;
            }

            // For other items, let NavigationUI handle them
            return NavigationUI.onNavDestinationSelected(item, navController)
                    || super.onOptionsItemSelected(item);
        });



//        btnLogout.setOnClickListener(v -> {
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//            editor.clear();
//            editor.apply();
//
//            startActivity(new Intent(HomeActivity.this, MainActivity.class));
//            finish();
//        });
        //Text All label define
    }

    public void clearAllTables() {

        Log.d("DB_DELETE", "clearAllTables() called");

        if (dbHelper == null) {
            Log.e("DB_ERROR", "DBHelper is null!");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            db.beginTransaction();

            db.delete("baselines", null, null);
            db.delete("households", null, null);
            db.delete("lands", null, null);
            db.delete("water_harvesting_structures", null, null);
            db.delete("beneficiary_documents", null, null);
            db.delete("technical_feasibilities", null, null);
            db.delete("water_user_groups", null, null);
            db.delete("crop_planning", null, null);
            db.delete("livestock", null, null);
            db.delete("other_allied_sector", null, null);
            db.delete("micro_enterprises", null, null);
            db.delete("daily_wage_labors", null, null);
            db.delete("sources_of_income", null, null);

            db.setTransactionSuccessful();

            Log.d("DB_DELETE", "All tables deleted");

        } catch (Exception e) {
            Log.e("DB_DELETE", "Error deleting tables", e);
        } finally {
            db.endTransaction();
        }

        Cursor c = db.rawQuery("SELECT COUNT(*) FROM baselines", null);
        if (c.moveToFirst()) {
            Log.d("DB_DELETE", "Baselines count after delete = " + c.getInt(0));
        }
        c.close();

        db.close();
    }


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


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.homedashbord, menu);

        MenuItem profileItem = menu.findItem(R.id.action_profile);
        if (profileItem != null) {
            View actionView = profileItem.getActionView();
            if (actionView != null) {
                TextView textInitial = actionView.findViewById(R.id.textInitial);
                if (textInitial != null) {
                    SharedPreferences sharedPreferencesuser = getSharedPreferences("UserLoginData", MODE_PRIVATE);
                    String userName = sharedPreferencesuser.getString("email", "email");
                    String initial = userName.trim().isEmpty() ? "?" : userName.trim().substring(0, 1).toUpperCase();
                    textInitial.setText(initial);

                    actionView.setOnClickListener(v ->
                            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }

        return true;
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            // Handle profile icon click
            // Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();

            // Optional: Navigate to Profile Activity
            //startActivity(new Intent(Homedashbord.this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_homedashbord);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}