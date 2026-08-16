package com.tatasteel.tsfwatershed.Home.ui.home;

import static androidx.core.app.ActivityCompat.finishAffinity;

import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Adapter.GridAdapter;
import com.tatasteel.tsfwatershed.Postlabel.Addpostlabelbenf;
import com.tatasteel.tsfwatershed.Postlabel.Listofpostlabelbenf;
import com.tatasteel.tsfwatershed.Prelabeltsf.Listofuploadedbenf;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Uploadbenfdetail;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.ViewOfflineCollectedDataActivity;

import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Viewaddmemberdetialwithagridetilas;
import com.tatasteel.tsfwatershed.databinding.FragmentHomeBinding;
import com.tatasteel.tsfwatershed.watersheduserform.Addfielddatacollectionbyemployee;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressDialog progressDialog;
    private DBHelper dbHelper;



    // Placeholder if you plan to use a slider later
    // private Slider slider;
    // private int[] sliderImages = {}; // Not used now, safe to remove

    private int[] gridIcons = {
            R.drawable.jobapplication,
            R.drawable.field,
            R.drawable.sync,
            R.drawable.pre_measurements,
            R.drawable.post_measurements,
            R.drawable.whssync,
            R.drawable.closebutton,
    };

    private String[] gridLabels = {
            "Add WHS Baseline",
            "Add WHS Agri Baseline",
            "Sync",
            "Add WHS Prelevel Measurements",
            "Add WHS Postlevel Measurements",
            "WHS Sync",

            "Close",

    };

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        dbHelper = new DBHelper(getContext());
        recyclerView = root.findViewById(R.id.recyclerView);

        // Set up a 3-column grid layout
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(new GridAdapter(getContext(), gridIcons, gridLabels));

        GridAdapter adapter = new GridAdapter(getContext(), gridIcons, gridLabels);
        adapter.setOnItemClickListener(position -> {
            // Handle click based on position
            switch (position) {
                case 0:
                    // Open Add Users
                    Intent intent = new Intent(getActivity(), Addfielddatacollectionbyemployee.class);
                    startActivity(intent);
                    break;
                case 1:
                    // Sync
                    Intent intentview = new Intent(getActivity(), Viewaddmemberdetialwithagridetilas.class);
                    startActivity(intentview);
                    break;
                case 2:
                    // Sync
                    Intent intentupload = new Intent(getActivity(), Uploadbenfdetail.class);
                    startActivity(intentupload);
//                    if (!isInternetAvailable(getActivity())) {
//
//                        Intent intentupload = new Intent(getActivity(), Uploadbenfdetail.class);
//                        startActivity(intentupload);
//
//                    }

                    break;
                case 3:
                    // Pre-Measurement
                    Intent intentPreMeasurement = new Intent(getActivity(), Listofuploadedbenf.class);
                    startActivity(intentPreMeasurement);



                    break;
                case 4:
                    // POST-Measurement
                    Intent intentPostMeasurement = new Intent(getActivity(), Listofpostlabelbenf.class);
                    startActivity(intentPostMeasurement);

//                    Intent intentPostMeasurement = new Intent(getActivity(), Addpostlabelbenf.class);
//                    startActivity(intentPostMeasurement);


                    break;

                case 5:
                   // WHS Sync
                    if (!isInternetAvailable(getContext())) {
                        Toast.makeText(getContext(),
                                "No Internet Connection",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    syncWHSData();
                    break;
                case 6:
                    if (getActivity() != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                            getActivity().finishAffinity();
                        } else {
                            getActivity().finish();
                        }
                    }
                    break;
            }
        });
        recyclerView.setAdapter(adapter);

        return root;


    }



    private void syncWHSData() {

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Syncing Data...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new Thread(() -> {

            SQLiteDatabase db = null;

            try {

                // =========================================
                // GET USER DATA FROM SHARED PREFERENCES
                // =========================================

                SharedPreferences sharedPreferences =
                        requireActivity().getSharedPreferences(
                                "UserLoginData",
                                Context.MODE_PRIVATE
                        );

                int userId =
                        sharedPreferences.getInt("user_id", 0);

                String token =
                        sharedPreferences.getString("token", "");

                String mobile =
                        sharedPreferences.getString("mobile", "");

                Log.e("USER_ID", String.valueOf(userId));
                Log.e("TOKEN", token);

                // =========================================
                // CHECK TOKEN
                // =========================================

                if (token.isEmpty()) {

                    requireActivity().runOnUiThread(() -> {

                        progressDialog.dismiss();

                        Toast.makeText(
                                getContext(),
                                "Token Not Found. Please Login Again",
                                Toast.LENGTH_LONG
                        ).show();

                    });

                    return;
                }

                // =========================================
                // OPEN SQLITE DATABASE
                // =========================================

                db = dbHelper.getReadableDatabase();

                // =========================================
                // FETCH BASELINE IDS
                // =========================================

                JSONArray baselineArray = new JSONArray();

                Cursor cursor = db.rawQuery(
                        "SELECT id FROM baselines WHERE onlineuploadstatus='SYNCED'",
                        null
                );

                if (cursor != null) {

                    while (cursor.moveToNext()) {

                        int baselineId =
                                cursor.getInt(
                                        cursor.getColumnIndexOrThrow("id")
                                );

                        baselineArray.put(baselineId);
                    }

                    cursor.close();
                }

                // =========================================
                // CHECK EMPTY BASELINE
                // =========================================

//                if (baselineArray.length() == 0) {
//
//                    requireActivity().runOnUiThread(() -> {
//
//                        progressDialog.dismiss();
//
//                        Toast.makeText(
//                                getContext(),
//                                "No Baseline Data Found Test ",
//                                Toast.LENGTH_LONG
//                        ).show();
//
//                    });
//
//                    return;
//                }



                // =========================================
                // CREATE JSON PAYLOAD
                // =========================================

                JSONObject jsonObject = new JSONObject();

                jsonObject.put("user_id", userId);

                jsonObject.put("baseline_id", baselineArray);

                Log.e("SYNC_PAYLOAD", jsonObject.toString());

                // =========================================
                // OKHTTP CLIENT
                // =========================================

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(
                                60,
                                java.util.concurrent.TimeUnit.SECONDS
                        )
                        .readTimeout(
                                60,
                                java.util.concurrent.TimeUnit.SECONDS
                        )
                        .writeTimeout(
                                60,
                                java.util.concurrent.TimeUnit.SECONDS
                        )
                        .build();

                // =========================================
                // REQUEST BODY
                // =========================================

                MediaType mediaType =
                        MediaType.parse("application/json");

                RequestBody body =
                        RequestBody.create(
                                mediaType,
                                jsonObject.toString()
                        );

                // =========================================
                // API REQUEST
                // =========================================

                Request request = new Request.Builder()
                        .url("https://tsfwatershed.in/api/sync-web-to-app")
                        .post(body)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + token)
                        .build();

                // =========================================
                // EXECUTE API
                // =========================================

                Response response =
                        client.newCall(request).execute();

                Log.e("RESPONSE_CODE",
                        String.valueOf(response.code()));

                if (response.body() == null) {

                    requireActivity().runOnUiThread(() -> {

                        progressDialog.dismiss();

                        Toast.makeText(
                                getContext(),
                                "Empty server response",
                                Toast.LENGTH_LONG
                        ).show();

                    });

                    return;
                }

                String responseData =
                        response.body().string();

                response.close();

                Log.e("SYNC_RESPONSE", responseData);

                // =========================================
                // JSON RESPONSE
                // =========================================

                JSONObject responseObject =
                        new JSONObject(responseData);

                boolean status =
                        responseObject.getBoolean("status");

                // =========================================
                // SUCCESS
                // =========================================

                if (status) {

                    SQLiteDatabase writableDb =
                            dbHelper.getWritableDatabase();

                    writableDb.beginTransaction();

                    try {

                        // =========================================
                        // BASELINES
                        // =========================================

                        JSONArray baselines = responseObject.getJSONArray("baseline");

                        for (int i = 0; i < baselines.length(); i++) {

                            JSONObject obj =
                                    baselines.getJSONObject(i);

                            ContentValues values =
                                    new ContentValues();

                            values.put("id",
                                    obj.getInt("id"));

                            values.put("project_id",
                                    obj.getInt("project_id"));

                            values.put("project_type_id",
                                    obj.getInt("project_type_id"));

                            values.put("unit_id",
                                    obj.getInt("unit_id"));

                            values.put("financial_year_id",
                                    obj.getInt("financial_year_id"));

                            values.put("date_of_survey",
                                    obj.getString("date_of_survey"));

                            values.put("name_of_respondent",
                                    obj.getString("name_of_respondent"));

                            values.put("mobile_number",
                                    obj.getString("mobile_number"));

                            values.put("alternet_mobile_number",
                                    obj.getString("alternet_mobile_number"));

                            values.put("state_id",
                                    obj.getInt("state_id"));

                            values.put("district_id",
                                    obj.getInt("district_id"));

                            values.put("block_id",
                                    obj.getInt("block_id"));

                            values.put("panchayat_id",
                                    obj.getInt("panchayat_id"));

                            values.put("village_id",
                                    obj.getInt("village_id"));

                            values.put("created_at",
                                    obj.getString("created_at"));

                            values.put("updated_at",
                                    obj.getString("updated_at"));

//                            values.put("onlineuploadstatus",
//                                    "SYNCED");

                            values.put("onlineuploadstatus",
                                    "True");

                            writableDb.insertWithOnConflict(
                                    "baselines",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );
                        }

                        // =========================================
                        // HOUSEHOLDS
                        // =========================================


                        // =========================================
// HOUSEHOLDS
// =========================================

                        JSONArray households = responseObject.optJSONArray("household");

                        if (households != null) {

                            Log.e("HOUSEHOLDS_COUNT",
                                    String.valueOf(households.length()));

                            for (int i = 0; i < households.length(); i++) {

                                try {

                                    JSONObject obj = households.getJSONObject(i);

                                    Log.e("HOUSEHOLD_JSON", obj.toString());

                                    ContentValues values = new ContentValues();

                                    values.put("id",
                                            obj.optInt("id", 0));

                                    values.put("name",
                                            obj.optString("name", ""));

                                    values.put("age",
                                            obj.optInt("age", 0));

                                    values.put("gender",
                                            obj.optString("gender", ""));

                                    values.put("category",
                                            obj.optString("category", ""));

                                    values.put("education_level",
                                            obj.optString("education_level", ""));

                                    // REQUIRED FIELD
                                    values.put("baseline_id",
                                            obj.optInt("baseline_id", 0));

                                    // REQUIRED FIELD IN SQLITE TABLE
                                    values.put("projectId",
                                            obj.optInt("project_id", 1));

                                    int baselineId = obj.optInt("baseline_id", 0);

                                    String mobileNumber = "";

                                    Cursor cursorMobile = writableDb.rawQuery(
                                            "SELECT mobile_number FROM baselines WHERE id = ?",
                                            new String[]{String.valueOf(baselineId)}
                                    );

                                    if (cursorMobile.moveToFirst()) {
                                        mobileNumber = cursorMobile.getString(
                                                cursorMobile.getColumnIndexOrThrow("mobile_number")
                                        );
                                    }

                                    cursorMobile.close();

                                    values.put("mobile_number", mobileNumber);


                                    values.put("created_at",
                                            obj.optString("created_at", ""));

                                    values.put("updated_at",
                                            obj.optString("updated_at", ""));

                                    long result = writableDb.insertWithOnConflict(
                                            "households",
                                            null,
                                            values,
                                            SQLiteDatabase.CONFLICT_REPLACE
                                    );

                                    Log.e(
                                            "HOUSEHOLD_INSERT_RESULT",
                                            "ID = " + obj.optInt("id") +
                                                    " RESULT = " + result
                                    );

                                } catch (Exception e) {

                                    Log.e(
                                            "HOUSEHOLD_INSERT_ERROR",
                                            e.getMessage(),
                                            e
                                    );
                                }
                            }

                        } else {

                            Log.e("HOUSEHOLDS", "No household array found");
                        }




//
//                        // =========================================
//                        // LANDS
//                        // =========================================
//
                        JSONArray lands = responseObject.optJSONArray("land");

                        if (lands != null) {

                            Log.e("LAND_COUNT", String.valueOf(lands.length()));

                            for (int i = 0; i < lands.length(); i++) {

                                try {

                                    JSONObject obj = lands.getJSONObject(i);

                                    Log.e("LAND_JSON", obj.toString());

                                    ContentValues values = new ContentValues();

                                    values.put("id",
                                            obj.optInt("id", 0));

                                    values.put("baseline_id",
                                            obj.optInt("baseline_id", 0));

                                    values.put("plot_khata",
                                            obj.optString("plot_khata", ""));

                                    values.put("land_type",
                                            obj.optString("land_type", ""));

                                    values.put("irrigated_area",
                                            obj.optDouble("irrigated_area", 0));

                                    values.put("non_irrigated_area",
                                            obj.optDouble("non_irrigated_area", 0));

                                    values.put("area",
                                            obj.optDouble("area", 0));

                                    values.put("irrigation_sources",
                                            obj.optString("irrigation_sources", ""));

                                    // REQUIRED COLUMN
                                    values.put("projectId",
                                            obj.optInt("project_id", 1));

                                    values.put("mobile_number",
                                            obj.optString("mobile_number", ""));



                                    values.put("created_at",
                                            obj.optString("created_at", ""));

                                    values.put("updated_at",
                                            obj.optString("updated_at", ""));

                                    long result = writableDb.insertWithOnConflict(
                                            "lands",
                                            null,
                                            values,
                                            SQLiteDatabase.CONFLICT_REPLACE
                                    );

                                    Log.e("LAND_INSERT_RESULT",
                                            "ID = " + obj.optInt("id") +
                                                    " RESULT = " + result);

                                } catch (Exception e) {

                                    Log.e("LAND_INSERT_ERROR",
                                            e.getMessage(),
                                            e);
                                }
                            }
                        }
//
//                        // =========================================
//                        // LIVESTOCK
//                        // =========================================
//
                        // =========================================
// LIVESTOCK
// =========================================

                        JSONArray livestock = responseObject.optJSONArray("livestock");

                        if (livestock != null) {

                            Log.e("LIVESTOCK_COUNT",
                                    String.valueOf(livestock.length()));

                            for (int i = 0; i < livestock.length(); i++) {

                                try {

                                    JSONObject obj = livestock.getJSONObject(i);

                                    Log.e("LIVESTOCK_JSON",
                                            obj.toString());

                                    ContentValues values = new ContentValues();

                                    values.put("id",
                                            obj.optInt("id", 0));

                                    values.put("name",
                                            obj.optString("name", ""));

                                    values.put("number",
                                            obj.optInt("number", 0));

                                    values.put("purpose_rearing",
                                            obj.optString("purpose_rearing", ""));

                                    values.put("total_income",
                                            obj.optDouble("total_income", 0));

                                    values.put("cost_rearing",
                                            obj.optDouble("cost_rearing", 0));

                                    values.put("net_income",
                                            obj.optDouble("net_income", 0));




                                    // REQUIRED COLUMN
                                    values.put("projectId",
                                            obj.optInt("project_id", 1));

                                    values.put("mobile_number",
                                            obj.optString("mobile_number", ""));

                                    // REQUIRED COLUMN
                                    values.put("name_of_beneficiary",
                                            obj.optString("name_of_beneficiary", ""));

                                    values.put("created_at",
                                            obj.optString("created_at", ""));

                                    values.put("updated_at",
                                            obj.optString("updated_at", ""));

                                    long result = writableDb.insertWithOnConflict(
                                            "livestock",
                                            null,
                                            values,
                                            SQLiteDatabase.CONFLICT_REPLACE
                                    );

                                    Log.e(
                                            "LIVESTOCK_INSERT_RESULT",
                                            "ID = " + obj.optInt("id")
                                                    + " RESULT = " + result
                                    );

                                } catch (Exception e) {

                                    Log.e(
                                            "LIVESTOCK_INSERT_ERROR",
                                            e.getMessage(),
                                            e
                                    );
                                }
                            }
                        }


                        JSONArray alliedSector =
                                responseObject.getJSONArray("allied_sector");

                        for (int i = 0; i < alliedSector.length(); i++) {

                            JSONObject obj = alliedSector.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id", obj.getInt("id"));

                            values.put("sector_name",
                                    obj.optString("sector_name", ""));

                            values.put("annual_production",
                                    obj.optDouble("annual_production", 0));

                            values.put("unit_of_measurement",
                                    obj.optString("unit_of_measurement", ""));

                            values.put("market_rate",
                                    obj.optDouble("market_rate", 0));

                            values.put("total_income",
                                    obj.optDouble("total_income", 0));

                            values.put("annual_expenditure",
                                    obj.optDouble("annual_expenditure", 0));

                            values.put("netIncome",
                                    obj.optDouble("net_income", 0));

                            values.put("projectId",
                                    obj.optInt("projectId", 1));

                            values.put("mobile_number",
                                    obj.optString("mobile_number", ""));

                            values.put("name_of_beneficiary",
                                    obj.optString("name_of_beneficiary", ""));

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            long result = writableDb.insertWithOnConflict(
                                    "other_allied_sector",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );

                            Log.e("ALLIED_INSERT_RESULT",
                                    String.valueOf(result));
                        }


                        JSONArray microEnterprises =
                                responseObject.getJSONArray("micro_enterprise");

                        for (int i = 0; i < microEnterprises.length(); i++) {

                            JSONObject obj = microEnterprises.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id",
                                    obj.optInt("id", 0));

                            values.put("has_enterprise",
                                    obj.optString("has_enterprise", "Yes"));

                            values.put("business_name",
                                    obj.optString("business_name", ""));

                            values.put("entrepreneur_name",
                                    obj.optString("entrepreneur_name", ""));

                            values.put("persons_employed",
                                    obj.optInt("persons_employed", 0));

                            values.put("total_income",
                                    obj.optDouble("total_income", 0));

                            values.put("annual_expenditure",
                                    obj.optDouble("annual_expenditure", 0));

                            values.put("net_income",
                                    obj.optDouble("net_income", 0));

                            values.put("projectId",
                                    obj.optInt("projectId", 1));

                            values.put("mobile_number",
                                    obj.optString("mobile_number", ""));

                            values.put("name_of_beneficiary",
                                    obj.optString("name_of_beneficiary", ""));

                            values.put("registration_status",
                                    obj.optString("registration_status", ""));

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            long result = writableDb.insertWithOnConflict(
                                    "micro_enterprises",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );

                            Log.e("MICRO_INSERT_RESULT",
                                    String.valueOf(result));
                        }


                        JSONArray dailyWages =
                                responseObject.getJSONArray("daily_wage_labor");

                        for (int i = 0; i < dailyWages.length(); i++) {

                            JSONObject obj = dailyWages.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id",
                                    obj.optInt("id", 0));

                            values.put("has_dailyWages",
                                    obj.optString("has_dailyWages", "Yes"));

                            values.put("no_of_family_members",
                                    obj.optInt("no_of_family_members", 0));

                            values.put("working_days",
                                    obj.optInt("working_days", 0));

                            values.put("seasonal_or_year_round",
                                    obj.optString("seasonal_or_year_round", ""));

                            values.put("distance_from_home_km",
                                    obj.optDouble("distance_from_home_km", 0));

                            values.put("wage_rate",
                                    obj.optDouble("wage_rate", 0));

                            values.put("net_income",
                                    obj.optDouble("net_income", 0));

                            values.put("projectId",
                                    obj.optInt("projectId", 1));

                            values.put("mobile_number",
                                    obj.optString("mobile_number", ""));

                            values.put("name_of_beneficiary",
                                    obj.optString("name_of_beneficiary", ""));

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            long result = writableDb.insertWithOnConflict(
                                    "daily_wage_labors",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );

                            Log.e("DAILY_WAGE_INSERT",
                                    String.valueOf(result));
                        }



                        JSONArray incomeArray =
                                responseObject.getJSONArray("source_of_family_income");

                        for (int i = 0; i < incomeArray.length(); i++) {

                            JSONObject obj = incomeArray.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id",
                                    obj.optInt("id", 0));

                            values.put("occupation",
                                    obj.optString("occupation", ""));

                            values.put("source_type",
                                    obj.optString("source_type", "NONE"));

                            values.put("no_of_days_engagement",
                                    obj.optInt("no_of_days_engagement", 0));

                            values.put("member_involved",
                                    obj.optInt("member_involved", 0));

                            values.put("annual_income",
                                    obj.optDouble("annual_income", 0));

                            values.put("projectId",
                                    obj.optInt("projectId", 1));

                            values.put("mobile_number",
                                    obj.optString("mobile_number", ""));

                            values.put("name_of_beneficiary",
                                    obj.optString("name_of_beneficiary", ""));

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            try {

                                long result = writableDb.insertWithOnConflict(
                                        "sources_of_income",
                                        null,
                                        values,
                                        SQLiteDatabase.CONFLICT_REPLACE
                                );

                                Log.e("INCOME_INSERT_RESULT",
                                        String.valueOf(result));

                            } catch (Exception e) {

                                Log.e("INCOME_INSERT_ERROR",
                                        e.getMessage());
                            }
                        }

//                        JSONArray waterUserGroups =
//                                responseObject.getJSONArray("water_user_groups");
//
//                        for (int i = 0; i < waterUserGroups.length(); i++) {
//
//                            JSONObject obj =
//                                    waterUserGroups.getJSONObject(i);
//
//                            ContentValues values =
//                                    new ContentValues();
//
//                            values.put("id",
//                                    obj.getInt("id"));
//
//                            // API id mapped to group_id column
//                            values.put("group_id",
//                                    obj.getInt("baseline_id"));
//
//                            values.put("name_of_beneficiary",
//                                    obj.optString("name_of_beneficiary", ""));
//
//                            values.put("category",
//                                    obj.optString("category", ""));
//
//                            values.put("plot_khata_no",
//                                    obj.optString("plot_khata_no", ""));
//
//                            values.put("land_comment",
//                                    obj.optDouble("land_comment", 0));
//
//                            values.put("potential_irrigation",
//                                    obj.optDouble("potential_irrigation", 0));
//
//                            values.put("projectId",
//                                    1);
//
//                            int Group_Id = obj.optInt("group_id", 0);
//
//                            String Benf_mobile_Number = "";
//
//                            Cursor cursorMobile = writableDb.rawQuery(
//                                    "SELECT mobile_number FROM households  WHERE baseline_id = ?",
//                                    new String[]{String.valueOf(Group_Id)}
//                            );
//
//                            if (cursorMobile.moveToFirst()) {
//                                Benf_mobile_Number = cursorMobile.getString(
//                                        cursorMobile.getColumnIndexOrThrow("mobile_number")
//                                );
//                            }
//
//                            cursorMobile.close();
//
//
//
//
//                            values.put("mobile_number",
//                                    Benf_mobile_Number);
//
//
//
//                            values.put("created_at",
//                                    obj.optString("created_at", ""));
//
//                            values.put("updated_at",
//                                    obj.optString("updated_at", ""));
//
//                            writableDb.insertWithOnConflict(
//                                    "water_user_groups",
//                                    null,
//                                    values,
//                                    SQLiteDatabase.CONFLICT_REPLACE
//                            );
//                        }


                        JSONArray waterUserGroups =
                                responseObject.getJSONArray("water_user_groups");

                        for (int i = 0; i < waterUserGroups.length(); i++) {

                            JSONObject obj = waterUserGroups.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id",
                                    obj.getInt("id"));

                            int baselineId =
                                    obj.optInt("baseline_id", 0);

                            values.put("group_id",
                                    baselineId);

                            values.put("name_of_beneficiary",
                                    obj.optString("name_of_beneficiary", ""));

                            values.put("category",
                                    obj.optString("category", ""));

                            values.put("plot_khata_no",
                                    obj.optString("plot_khata_no", ""));

                            values.put("land_comment",
                                    obj.optDouble("land_comment", 0));

                            values.put("potential_irrigation",
                                    obj.optDouble("potential_irrigation", 0));

                            values.put("projectId", 1);

                            // Fetch mobile number from households table
                            String beneficiaryMobileNumber = "";

                            Cursor cursorMobile = writableDb.rawQuery(
                                    "SELECT mobile_number FROM households WHERE baseline_id = ? LIMIT 1",
                                    new String[]{String.valueOf(baselineId)}
                            );

                            if (cursorMobile != null) {

                                if (cursorMobile.moveToFirst()) {

                                    beneficiaryMobileNumber =
                                            cursorMobile.getString(
                                                    cursorMobile.getColumnIndexOrThrow("mobile_number")
                                            );
                                }

                                cursorMobile.close();
                            }

                            values.put("mobile_number",
                                    beneficiaryMobileNumber);

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            writableDb.insertWithOnConflict(
                                    "water_user_groups",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );

                            Log.e("WUG_INSERT",
                                    "Baseline ID = " + baselineId +
                                            " Mobile = " + beneficiaryMobileNumber);
                        }


                        JSONArray cropping = responseObject.getJSONArray("cropping");

                        for (int i = 0; i < cropping.length(); i++) {

                            JSONObject obj = cropping.getJSONObject(i);

                            ContentValues values = new ContentValues();

                            values.put("id",
                                    obj.getInt("id"));

                            values.put("season_id",
                                    obj.getInt("season_id"));

                            values.put("category_id",
                                    obj.getInt("category_id"));

                            values.put("crop_id",
                                    obj.getInt("crop_id"));

                            // cultivation -> area
                            values.put("area",
                                    obj.optDouble("cultivation", 0));

                            values.put("production",
                                    obj.optDouble("production", 0));

                            values.put("productivity",
                                    obj.optDouble("productivity", 0));

                            values.put("market_rate",
                                    obj.optDouble("market_rate", 0));

                            values.put("price",
                                    obj.optDouble("price", 0));

                            values.put("total_income",
                                    obj.optDouble("total_income", 0));

                            // cost -> input_cost
                            values.put("input_cost",
                                    obj.optDouble("cost", 0));

                            // profit -> net_profit
                            values.put("net_profit",
                                    obj.optDouble("profit", 0));

                            values.put("projectId",
                                    "1");



                            values.put("mobile_number",
                                    "");

                            values.put("name_of_beneficiary",
                                    "");

                            values.put("created_at",
                                    obj.optString("created_at", ""));

                            values.put("updated_at",
                                    obj.optString("updated_at", ""));

                            writableDb.insertWithOnConflict(
                                    "crop_planning",
                                    null,
                                    values,
                                    SQLiteDatabase.CONFLICT_REPLACE
                            );
                        }

                        // =========================================
                        // TRANSACTION SUCCESS
                        // =========================================

                        writableDb.setTransactionSuccessful();

                        requireActivity().runOnUiThread(() -> {

                            progressDialog.dismiss();

                            Toast.makeText(
                                    getContext(),
                                    "WHS Sync Completed Successfully",
                                    Toast.LENGTH_LONG
                            ).show();

                        });

                    } catch (Exception e) {

                        e.printStackTrace();

                        requireActivity().runOnUiThread(() -> {

                            progressDialog.dismiss();

                            Toast.makeText(
                                    getContext(),
                                    "Database Error : " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();

                        });

                    } finally {

                        writableDb.endTransaction();
                        writableDb.close();
                    }

                } else {

                    requireActivity().runOnUiThread(() -> {

                        progressDialog.dismiss();

                        Toast.makeText(
                                getContext(),
                                "Sync Failed",
                                Toast.LENGTH_SHORT
                        ).show();

                    });
                }

            } catch (Exception e) {

                e.printStackTrace();

                requireActivity().runOnUiThread(() -> {

                    progressDialog.dismiss();

                    Toast.makeText(
                            getContext(),
                            "Error : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });

            } finally {

                if (db != null) {
                    db.close();
                }
            }

        }).start();
    }
    public boolean isInternetAvailable(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();

        } catch (Exception e) {
            return false;
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
