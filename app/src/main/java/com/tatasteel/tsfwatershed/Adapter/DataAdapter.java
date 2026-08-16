package com.tatasteel.tsfwatershed.Adapter;

import static android.app.PendingIntent.getActivity;
import static android.content.Context.MODE_PRIVATE;

import static java.security.AccessController.getContext;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.ConnectionDetector;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.watersheduserform.Viewofflinedata;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class DataAdapter extends RecyclerView.Adapter<DataAdapter.ViewHolder> {
    String financialYearId ;
    private List<BaselineModel> dataList;
    String userName;
    int user_id;
    String mobilenumber;
    String beneficiaryName = "";
    String plotKhataNo = "";
    public DataAdapter(List<BaselineModel> dataList) {
        this.dataList = dataList;
    }
    ConnectionDetector cd ;
    Context context;
    private SharedPreferences sharedPreferences;


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRespondent, tvMobile;
        Button btnEdit, btnUpload,btnagribaseline;

        public ViewHolder(View itemView) {
            super(itemView);
            tvRespondent = itemView.findViewById(R.id.tvRespondent);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnUpload = itemView.findViewById(R.id.btnUpload);
            btnagribaseline = itemView.findViewById(R.id.btnagribaseline);
                    }
    }

    @Override
    public DataAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_baseline, parent, false);
        SharedPreferences sharedPreferencesuser = parent.getContext()
                .getSharedPreferences("UserLoginData", MODE_PRIVATE);
        userName = sharedPreferencesuser.getString("email", "email");
        user_id  = Integer.parseInt(String.valueOf(sharedPreferencesuser.getInt("user_id", user_id)));

        mobilenumber = sharedPreferencesuser.getString("mobile", "");

        Log.d("USER_PREF", "Email : " + userName);
        Log.d("USER_PREF", "User Id : " + user_id);
        Log.d("USER_PREF", "Mobile : " + mobilenumber);


        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(DataAdapter.ViewHolder holder, int position) {
        BaselineModel model = dataList.get(position);
        holder.tvRespondent.setText(model.getRespondent());
        holder.tvMobile.setText("Mobile: " + model.getMobile());
        cd = new ConnectionDetector(this);
        String status = model.getOnlineuploadstatus();


        // 🔒 Disable buttons if already uploaded
        if (status != null && status.equalsIgnoreCase("True")) {
            holder.btnUpload.setEnabled(false);
            holder.btnUpload.setAlpha(0.5f); // make it look disabled
            holder.btnEdit.setEnabled(false);
            holder.btnEdit.setAlpha(0.5f);
            holder.btnagribaseline.setEnabled(true);
            holder.btnagribaseline.setAlpha(1f);
            holder.btnagribaseline.setVisibility(View.VISIBLE);
            holder.btnUpload.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.GONE);
        }
        else {
            holder.btnUpload.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.GONE);

            holder.btnUpload.setEnabled(true);
            holder.btnUpload.setAlpha(1f);

            holder.btnEdit.setEnabled(true);
            holder.btnEdit.setAlpha(1f);

            holder.btnagribaseline.setVisibility(View.GONE);
            holder.btnagribaseline.setEnabled(false);
            holder.btnagribaseline.setAlpha(0.5f);

        }

        holder.btnEdit.setOnClickListener(v -> {
            if (!"True".equalsIgnoreCase(model.getOnlineuploadstatus())) {
                Intent intent = new Intent(v.getContext(), Viewofflinedata.class);
                intent.putExtra("mobile_number", model.getMobile());
                v.getContext().startActivity(intent);
            }
        });

        holder.btnUpload.setOnClickListener(v -> {


                try {
                    uploadBaselineFromSQLite(v.getContext(), model.getMobile());
                }
                catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Error!!", "Something went wrong: " + e.getMessage());
                }


        });

        holder.btnagribaseline.setOnClickListener( v ->{


                try {
                    uploadAgriBaselineFromSQLite(v.getContext(), model.getMobile());
                    // ✅ Upload everything

            } catch (Exception e) {
                showAlert("Error !!", e.getMessage());
            }



        });
    }

    private void showAlert(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }



    public void uploadBaselineFromSQLite(Context context, String mobile_number) {

    ProgressDialog progressDialog = new ProgressDialog(context);
    progressDialog.setMessage("Uploading, please wait...");
    progressDialog.setCancelable(false);
    progressDialog.show();

    SQLiteDatabase db = new DBHelper(context).getReadableDatabase();

    JsonArray baselineArray = new JsonArray();
    int finalBaselineId = -1;
        try {
            // your code here

    // ------------------ BASELINE ------------------
    Cursor cursor = db.rawQuery("SELECT * FROM baselines WHERE mobile_number = ?",
            new String[]{mobile_number});

    if (cursor != null && cursor.moveToFirst()) {
        do {
            int baselineId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            finalBaselineId = baselineId;

            JsonObject baselineObj = new JsonObject();
            baselineObj.addProperty("id", baselineId);
            baselineObj.addProperty("project_type_id", cursor.getInt(cursor.getColumnIndexOrThrow("project_type_id")));
            baselineObj.addProperty("application_code", userName);
            baselineObj.addProperty("unit_id", cursor.getInt(cursor.getColumnIndexOrThrow("unit_id")));
            baselineObj.addProperty("project_id", cursor.getInt(cursor.getColumnIndexOrThrow("project_id")));
            baselineObj.addProperty("financial_year_id", cursor.getInt(cursor.getColumnIndexOrThrow("financial_year_id")));

            // Format date
            String formattedDate = "";
            try {
                String rawDate = cursor.getString(cursor.getColumnIndexOrThrow("date_of_survey"));
                SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = inputFormat.parse(rawDate);
                formattedDate = outputFormat.format(date);
            } catch (Exception e) {
                e.printStackTrace();
            }
            baselineObj.addProperty("date_of_survey", formattedDate);
            baselineObj.addProperty("name_of_respondent", cursor.getString(cursor.getColumnIndexOrThrow("name_of_respondent")));
           baselineObj.addProperty("mobile_number", cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
           // baselineObj.addProperty("mobile_number", "7870950099");
            baselineObj.addProperty("alternet_mobile_number", cursor.getString(cursor.getColumnIndexOrThrow("alternet_mobile_number")));
            baselineObj.addProperty("state_id", cursor.getInt(cursor.getColumnIndexOrThrow("state_id")));
            baselineObj.addProperty("district_id", cursor.getInt(cursor.getColumnIndexOrThrow("district_id")));
            baselineObj.addProperty("block_id", cursor.getInt(cursor.getColumnIndexOrThrow("block_id")));
            baselineObj.addProperty("panchayat_id", cursor.getLong(cursor.getColumnIndexOrThrow("panchayat_id")));
            baselineObj.addProperty("village_id", cursor.getLong(cursor.getColumnIndexOrThrow("village_id")));
            baselineObj.addProperty("user_id", user_id);

            // Compress image
            byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow("upload_respondent_photo"));
            if (imageBytes != null && imageBytes.length > 0) {
                baselineObj.addProperty("upload_respondent_photo", compressImageTo1MB(imageBytes));
            } else {
                baselineObj.addProperty("upload_respondent_photo", "");
            }

            baselineArray.add(baselineObj);
        } while (cursor.moveToNext());
        cursor.close();
    }}
        catch (Exception e) {
            e.printStackTrace();
        }

    // ------------------ HOUSEHOLDS ------------------

    JsonArray householdArray = new JsonArray();
   try {
    Cursor cursorHousehold = db.rawQuery("SELECT * FROM households WHERE mobile_number = ?", new String[]{mobile_number});
    if (cursorHousehold != null && cursorHousehold.moveToFirst()) {
        do {
            JsonObject householdObj = new JsonObject();
            householdObj.addProperty("baseline_id", finalBaselineId);
            householdObj.addProperty("name", cursorHousehold.getString(cursorHousehold.getColumnIndexOrThrow("name")));
            householdObj.addProperty("age", cursorHousehold.getInt(cursorHousehold.getColumnIndexOrThrow("age")));
            householdObj.addProperty("gender", cursorHousehold.getString(cursorHousehold.getColumnIndexOrThrow("gender")).toLowerCase());
            householdObj.addProperty("category", cursorHousehold.getString(cursorHousehold.getColumnIndexOrThrow("category")));
            householdObj.addProperty("education_level", cursorHousehold.getString(cursorHousehold.getColumnIndexOrThrow("education_level")));
            householdArray.add(householdObj);
        } while (cursorHousehold.moveToNext());
        cursorHousehold.close();


    }
   } catch (Exception e) {
       e.printStackTrace();
   }


    // ------------------ LAND RECORD ------------------
    JsonArray landrecordArray = new JsonArray();
   try {
       Cursor cursorLand = db.rawQuery("SELECT * FROM lands WHERE mobile_number = ?", new String[]{mobile_number});
       if (cursorLand != null && cursorLand.moveToFirst()) {
           do {
               JsonObject landObj = new JsonObject();
               landObj.addProperty("baseline_id", finalBaselineId);
               landObj.addProperty("plot_khata", cursorLand.getString(cursorLand.getColumnIndexOrThrow("plot_khata")));
               landObj.addProperty("land_type", cursorLand.getString(cursorLand.getColumnIndexOrThrow("land_type")));
               landObj.addProperty("irrigated_area", cursorLand.getString(cursorLand.getColumnIndexOrThrow("irrigated_area")));
               landObj.addProperty("non_irrigated_area", cursorLand.getString(cursorLand.getColumnIndexOrThrow("non_irrigated_area")));
               landObj.addProperty("area", cursorLand.getString(cursorLand.getColumnIndexOrThrow("area")));
               landObj.addProperty("irrigation_sources", cursorLand.getString(cursorLand.getColumnIndexOrThrow("irrigation_sources")));
               landrecordArray.add(landObj);
           } while (cursorLand.moveToNext());
           cursorLand.close();
       }
   }catch (Exception e) {
       e.printStackTrace();
   }


    // ------------------ DOCUMENT UPLOADS (Streamed) ------------------
    JsonArray documentUploadsArray = new JsonArray();
   try {
       Cursor cursorDocuments = db.rawQuery("SELECT id FROM beneficiary_documents WHERE mobile_number = ?", new String[]{mobile_number});
       if (cursorDocuments != null && cursorDocuments.moveToFirst()) {
           do {
               int rowId = cursorDocuments.getInt(cursorDocuments.getColumnIndexOrThrow("id"));
               JsonObject docObj = new JsonObject();
               docObj.addProperty("baseline_id", finalBaselineId);

               docObj.addProperty("beneficiary_agreement",
                       getBlobAsBase64(db, "beneficiary_documents", "beneficiary_agreement", "id", rowId));
               docObj.addProperty("khata_document",
                       getBlobAsBase64(db, "beneficiary_documents", "khata_document", "id", rowId));
               docObj.addProperty("other_document",
                       getBlobAsBase64(db, "beneficiary_documents", "other_document", "id", rowId));
               documentUploadsArray.add(docObj);
           } while (cursorDocuments.moveToNext());
           cursorDocuments.close();
       }
   }
   catch (Exception e) {
       e.printStackTrace();
   }


    // ------------------ water_harvesting_structures  ------------------

    Cursor cursorwaterharvestingstructure = db.rawQuery("SELECT * FROM water_harvesting_structures WHERE mobile_number = ?",
            new String[]{mobile_number});

    JsonArray water_harvesting_structuresArray = new JsonArray();

    if (cursorwaterharvestingstructure != null && cursorwaterharvestingstructure.moveToFirst()) {
        do {
            JsonObject water_harvesting_structuresObj = new JsonObject();
            water_harvesting_structuresObj.addProperty("baseline_id", finalBaselineId);  // ✅ use stored id
            water_harvesting_structuresObj.addProperty(
                    "project_type_id",
                    cursorwaterharvestingstructure.getInt(cursorwaterharvestingstructure.getColumnIndexOrThrow("project_type_id"))
            );
            // water_harvesting_structuresObj.addProperty("project_type_id", cursorwaterharvestingstructure.getString(cursorwaterharvestingstructure.getColumnIndexOrThrow("project_type_id")));
            water_harvesting_structuresObj.addProperty("length", cursorwaterharvestingstructure.getString(cursorwaterharvestingstructure.getColumnIndexOrThrow("length")));
            water_harvesting_structuresObj.addProperty("width", cursorwaterharvestingstructure.getDouble(cursorwaterharvestingstructure.getColumnIndexOrThrow("width")));
            water_harvesting_structuresObj.addProperty("depth_or_height", cursorwaterharvestingstructure.getDouble(cursorwaterharvestingstructure.getColumnIndexOrThrow("depth")));
            water_harvesting_structuresObj.addProperty("latitude", cursorwaterharvestingstructure.getDouble(cursorwaterharvestingstructure.getColumnIndexOrThrow("latitude")));
            water_harvesting_structuresObj.addProperty("longitude", cursorwaterharvestingstructure.getDouble(cursorwaterharvestingstructure.getColumnIndexOrThrow("longitude")));
            byte[] imageBytes = cursorwaterharvestingstructure.getBlob(
                    cursorwaterharvestingstructure.getColumnIndexOrThrow("geotagged_file")
            );

            if (imageBytes != null && imageBytes.length > 0) {
                String base64Image = compressImageTo1MB(imageBytes);
                water_harvesting_structuresObj.addProperty("geotagged_file", base64Image);
            } else {
                water_harvesting_structuresObj.addProperty("geotagged_file", "");
            }
            water_harvesting_structuresObj.addProperty("status", "active");

            water_harvesting_structuresArray.add(water_harvesting_structuresObj);

        } while (cursorwaterharvestingstructure.moveToNext());
        cursorwaterharvestingstructure.close();
    }

    // ------------------ technical feasibilities ------------------
    Cursor cursorTechnicalFeasibilities = db.rawQuery(
            "SELECT * FROM technical_feasibilities WHERE mobile_number = ?",
            new String[]{mobile_number}
    );

    JsonArray technicalFeasibilitiesArray = new JsonArray();
    if (cursorTechnicalFeasibilities != null && cursorTechnicalFeasibilities.moveToFirst()) {
        do {
            JsonObject technicalFeasibilitiesObj = new JsonObject();
            technicalFeasibilitiesObj.addProperty("baseline_id", finalBaselineId);  // ✅ use stored id
            technicalFeasibilitiesObj.addProperty("catchment_area", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("catchment_area")));
            technicalFeasibilitiesObj.addProperty("land_slope", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("land_slope")));
            // ⚡ bed_slope is not in table → you may need to add this column in DB or compute separately
            technicalFeasibilitiesObj.addProperty("bed_slope", "0");  // placeholder

            technicalFeasibilitiesObj.addProperty("geological_location", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("geological_location")));
            technicalFeasibilitiesObj.addProperty("hydrological_location", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("hydrological_location")));
            technicalFeasibilitiesObj.addProperty("nature_of_stream", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("nature_of_stream")));
            technicalFeasibilitiesObj.addProperty("distance_from_drainage_line", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("distance_from_drainage_line")));
            technicalFeasibilitiesObj.addProperty("lulc", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("lulc")));
            technicalFeasibilitiesObj.addProperty("technical_feasibility_score", cursorTechnicalFeasibilities.getString(cursorTechnicalFeasibilities.getColumnIndexOrThrow("technical_feasibility_score")));
            // technicalFeasibilitiesObj.addProperty("technical_feasibility_score", "80.23");

            technicalFeasibilitiesArray.add(technicalFeasibilitiesObj);

        } while (cursorTechnicalFeasibilities.moveToNext());

        cursorTechnicalFeasibilities.close();
    }

//        // ------------------ WATER USER GROUPS ------------------
        Cursor cursorWaterUserGroups = db.rawQuery(
                "SELECT * FROM water_user_groups WHERE mobile_number = ?",
                new String[]{ mobile_number }
        );

        JsonArray waterUserGroupsArray = new JsonArray();

        if (cursorWaterUserGroups != null && cursorWaterUserGroups.moveToFirst()) {
            do {
                JsonObject waterUserGroupObj = new JsonObject();
                waterUserGroupObj.addProperty("baseline_id", String.valueOf(finalBaselineId));  // ✅ link with baseline

//                // group_id
//                waterUserGroupObj.addProperty("group_id",
//                        cursorWaterUserGroups.getInt(cursorWaterUserGroups.getColumnIndexOrThrow("group_id")));

                // name_of_beneficiary
                waterUserGroupObj.addProperty("name_of_beneficiary",
                        cursorWaterUserGroups.getString(cursorWaterUserGroups.getColumnIndexOrThrow("name_of_beneficiary")));

                // category
                waterUserGroupObj.addProperty("category",
                        cursorWaterUserGroups.getString(cursorWaterUserGroups.getColumnIndexOrThrow("category")));

                // plot_khata_no
                waterUserGroupObj.addProperty("plot_khata_no",
                        cursorWaterUserGroups.getString(cursorWaterUserGroups.getColumnIndexOrThrow("plot_khata_no")));

                // land_comment (REAL) → send as Double
                if (!cursorWaterUserGroups.isNull(cursorWaterUserGroups.getColumnIndexOrThrow("land_comment"))) {
                    waterUserGroupObj.addProperty("land_comment",
                            cursorWaterUserGroups.getString(cursorWaterUserGroups.getColumnIndexOrThrow("land_comment")));
                } else {
                    waterUserGroupObj.addProperty("land_comment", 0.0);
                }

                // potential_irrigation (REAL) → send as Double
                if (!cursorWaterUserGroups.isNull(cursorWaterUserGroups.getColumnIndexOrThrow("potential_irrigation"))) {
                    waterUserGroupObj.addProperty("potential_irrigation",
                            cursorWaterUserGroups.getString(cursorWaterUserGroups.getColumnIndexOrThrow("potential_irrigation")));
                } else {
                    waterUserGroupObj.addProperty("potential_irrigation", 0.0);
                }

                waterUserGroupsArray.add(waterUserGroupObj);

            } while (cursorWaterUserGroups.moveToNext());

            cursorWaterUserGroups.close();
        }

        // ------------------ Login USER ID ------------------

// ======================================================
// USER
// ======================================================

// Read data from SharedPreferences
        //SharedPreferences sharedPreferences = context.getSharedPreferences("LoginPrefs", MODE_PRIVATE);

// Get stored login details
       // int userId = sharedPreferences.getInt("userId", 0);
       // String mobile = sharedPreferences.getString("mobile", "");

// Create User Array
        JsonArray userArray = new JsonArray();

// Create User Object
        JsonObject userObject = new JsonObject();
        userObject.addProperty("id", user_id);          // Integer
        userObject.addProperty("mobile", mobilenumber);      // String

// Add object to array
        userArray.add(userObject);




        // ------------------ FINAL PAYLOAD ------------------
    JsonObject finalPayload = new JsonObject();
    finalPayload.add("user", userArray);
    finalPayload.add("baseline", baselineArray);
    finalPayload.add("household", householdArray);
    finalPayload.add("lands", landrecordArray);
    finalPayload.add("document_uploads", documentUploadsArray);
    finalPayload.add("water_harvesting_structures_plannings", water_harvesting_structuresArray);
    finalPayload.add("technical_feasibilities", technicalFeasibilitiesArray);
    finalPayload.add("water_user_groups", waterUserGroupsArray);
    // ------------------ UPLOAD ------------------
    OkHttpClient client = new OkHttpClient();
    MediaType mediaType = MediaType.parse("application/json");
    RequestBody body = RequestBody.create(mediaType, finalPayload.toString());
    Request request = new Request.Builder()
            .url("https://tsfwatershed.in/api/sync-all-details")
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build();

    client.newCall(request).enqueue(new okhttp3.Callback() {
        @Override
        public void onFailure(Call call, IOException e) {
            e.printStackTrace();
            new Handler(Looper.getMainLooper()).post(() -> {
                progressDialog.dismiss();
                new AlertDialog.Builder(context)
                        .setTitle("Upload Failed")
                        .setMessage("Error: " + e.getMessage())
                        .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                        .show();
            });
        }
        @Override
        public void onResponse(Call call, Response response) throws IOException {
            String responseBody = response.body() != null ? response.body().string() : "";

            new Handler(Looper.getMainLooper()).post(() -> {
                progressDialog.dismiss();

                if (response.isSuccessful()) {
                    // ✅ Update local SQLite database: set onlineuploadstatus = 'True'
                    try {
                        DBHelper dbHelper = new DBHelper(context);
                        SQLiteDatabase writableDb = dbHelper.getWritableDatabase();

                        ContentValues values = new ContentValues();
                        values.put("onlineuploadstatus", "True");

                        int rowsUpdated = writableDb.update(
                                "baselines",                      // Table name
                                values,                           // New values
                                "mobile_number = ?",               // WHERE clause
                                new String[]{mobile_number}        // WHERE args
                        );

                        writableDb.close();

                        Log.d("UPLOAD_STATUS", "Rows updated: " + rowsUpdated);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    // ✅ Show success message
                    new AlertDialog.Builder(context)
                            .setTitle("Upload Successful")
//                            .setMessage("Data uploaded successfully!\n\nServer Response:\n" + responseBody)
                            .setMessage("Data uploaded successfully!")
                            .setPositiveButton("OK", (dialog, which) -> {
                                dialog.dismiss();

                                if (context instanceof Activity) {
                                    Activity activity = (Activity) context;
                                    activity.recreate(); // reloads UI and restarts onCreate()
                                }

//                                ((Activity) context).recreate();


                                // 👈 Refreshes current screen
                            })
                            .show();
                } else {
                    // ❌ Server returned an error (e.g., 400, 500)
                    new AlertDialog.Builder(context)
                            .setTitle("Upload Failed")
                            .setMessage("Server returned an error.\n\nCode: " + response.code() + "\nMessage: " + responseBody)
                            .setPositiveButton("OK", (dialog, which) -> dialog.dismiss()


                            )
                            .show();
                }
            });
        }



    });
}



    // ------------------ Helper method ------------------
//    private String getBlobAsBase64(SQLiteDatabase db, String table, String column, String idColumn, int idValue) {
//        Cursor cursor = null;
//        try {
//            cursor = db.rawQuery("SELECT " + column + " FROM " + table + " WHERE " + idColumn + " = ?",
//                    new String[]{String.valueOf(idValue)});
//
//            if (cursor != null && cursor.moveToFirst()) {
//                byte[] blob = cursor.getBlob(0);
//                if (blob != null) {
//                    return compressPDFTo2MB(blob);
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            if (cursor != null) cursor.close();
//        }
//        return "";
//    }

    private String getBlobAsBase64(SQLiteDatabase db, String table, String column, String idColumn, int idValue) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT " + column + " FROM " + table + " WHERE " + idColumn + " = ?",
                    new String[]{String.valueOf(idValue)}
            );

            if (cursor != null && cursor.moveToFirst()) {
                byte[] blob = cursor.getBlob(0);
                if (blob != null) {
                    return Base64.encodeToString(blob, Base64.NO_WRAP);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return "";
    }



    private String compressPDFTo2MB(byte[] pdfBytes) {
        if (pdfBytes == null || pdfBytes.length == 0)
            return "";

        int maxSize = 1 * 1024 * 1024; // 2MB
        byte[] compressedBytes = pdfBytes;

        try {
            int compressionLevel = 9;

            while (compressedBytes.length > maxSize && compressionLevel > 1) {

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                Deflater deflater = new Deflater(compressionLevel);
                DeflaterOutputStream dos = new DeflaterOutputStream(baos, deflater);

                dos.write(compressedBytes); // ❗ FIXED
                dos.finish();
                dos.close();

                compressedBytes = baos.toByteArray(); // ❗ UPDATE LOOP INPUT
                compressionLevel--;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return Base64.encodeToString(compressedBytes, Base64.NO_WRAP);
    }

//    private String compressPDFTo2MB(byte[] pdfBytes) {
//        if (pdfBytes == null || pdfBytes.length == 0)
//            return "";
//
//        int maxSize =  500 * 1024; // 1MB
//        byte[] compressedBytes = pdfBytes;
//
//        try {
//            int compressionLevel = 9; // max compression
//
//            // Try compressing until below 1MB
//            while (compressedBytes.length > maxSize && compressionLevel > 1) {
//
//                ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                Deflater deflater = new Deflater(compressionLevel); // ZIP compression
//                DeflaterOutputStream dos = new DeflaterOutputStream(baos, deflater);
//
//                dos.write(pdfBytes);
//                dos.finish();
//                dos.close();
//
//                compressedBytes = baos.toByteArray();
//                compressionLevel -= 1; // reduce level gradually
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return Base64.encodeToString(compressedBytes, Base64.NO_WRAP);
//    }



    // ------------------ IMAGE COMPRESSION ------------------
    private String compressImageTo1MB(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) return "";

        final int TARGET_SIZE = 500 * 1024;  // 1 MB

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;

        Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, options);

        int quality = 100;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Step 1: Reduce quality gradually
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

        while (baos.toByteArray().length > TARGET_SIZE && quality > 10) {
            baos.reset();
            quality -= 10; // reduce quality
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        // Step 2: If still more than 1 MB → reduce resolution
        while (baos.toByteArray().length > TARGET_SIZE) {
            baos.reset();

            options.inSampleSize *= 2;  // reduce resolution by half
            bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, options);

            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

            // stop too much downsizing
            if (options.inSampleSize > 16) break;
        }

        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
    }


    // ------------------ DOCUMENT COMPRESSION ------------------
    private String compressDoc(byte[] docBytes) {
        if (docBytes == null || docBytes.length == 0) return "";
        if (docBytes.length > 1024 * 1024) { // >1MB
            // Optional: implement ZIP compression or store in internal storage
            return Base64.encodeToString(Arrays.copyOf(docBytes, 1024 * 1024), Base64.NO_WRAP);
        }
        return Base64.encodeToString(docBytes, Base64.NO_WRAP);
    }



//    public void uploadAgriBaselineFromSQLite(Context context, String mobile_number) {
//
//        SharedPreferences sharedPreferences =
//                context.getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
//        String token = sharedPreferences.getString("token", "");
//
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        progressDialog.setMessage("Uploading Agri Baseline, please wait...");
//        progressDialog.setCancelable(false);
//        progressDialog.show();
//
//        SQLiteDatabase db = new DBHelper(context).getReadableDatabase();
//
//        // ----------------------------------------
//        // 1️⃣ GET BENEFICIARY DETAILS FROM SQLITE
//        // ----------------------------------------
//
//
//        Cursor c = db.rawQuery(
//                "SELECT name_of_beneficiary, plot_khata_no FROM water_user_groups WHERE mobile_number = ? LIMIT 1",
//                new String[]{mobile_number}
//        );
//
//        if (c != null && c.moveToFirst()) {
//            beneficiaryName = c.getString(c.getColumnIndexOrThrow("name_of_beneficiary"));
//            plotKhataNo = c.getString(c.getColumnIndexOrThrow("plot_khata_no"));
//            c.close();
//        }
//
//        // Safety check
//        if (beneficiaryName == null || plotKhataNo == null) {
//            progressDialog.dismiss();
//            new AlertDialog.Builder(context)
//                    .setTitle("Data Missing")
//                    .setMessage("Beneficiary data not found in SQLite for this mobile number.")
//                    .setPositiveButton("OK", null)
//                    .show();
//            return;
//        }
//
//        // ----------------------------------------
//        // 2️⃣ FETCH WATER USER GROUP ID FROM API
//        // ----------------------------------------
//        String apiUrl = "https://tsfwatershed.in/api/get-water-user-group";
//
//        OkHttpClient client = new OkHttpClient();
//
//        JSONObject jsonBody = new JSONObject();
//        try {
//            jsonBody.put("mobile_number", mobile_number);
//        } catch (JSONException e) {
//            e.printStackTrace();
//            progressDialog.dismiss();
//            return;
//        }
//
//        RequestBody body = RequestBody.create(
//                jsonBody.toString(),
//                MediaType.parse("application/json; charset=utf-8")
//        );
//
//        Request request = new Request.Builder()
//                .url(apiUrl)
//                .post(body)
//                .addHeader("Content-Type", "application/json")
//                .addHeader("Authorization", "Bearer " + token)
//                .build();
//
//        client.newCall(request).enqueue(new okhttp3.Callback() {
//            @Override
//            public void onFailure(Call call, IOException e) {
//                new Handler(Looper.getMainLooper()).post(() -> {
//                    progressDialog.dismiss();
//                    new AlertDialog.Builder(context)
//                            .setTitle("API Error")
//                            .setMessage("Failed to fetch Water User Group ID.\n\n" + e.getMessage())
//                            .setPositiveButton("OK", null)
//                            .show();
//                });
//            }
//
//            @Override
//            public void onResponse(Call call, Response response) throws IOException {
//                if (!response.isSuccessful()) {
//                    new Handler(Looper.getMainLooper()).post(() -> {
//                        progressDialog.dismiss();
//                        new AlertDialog.Builder(context)
//                                .setTitle("Error")
//                                .setMessage("Failed to get Group ID! Server code: " + response.code())
//                                .setPositiveButton("OK", null)
//                                .show();
//                    });
//                    return;
//                }
//
//                String responseBody = response.body().string();
//
//                try {
//                    JSONObject json = new JSONObject(responseBody);
//                    int waterUserGroupId = -1;
//
//                    if (json.optBoolean("status", false) && json.has("water_user_groups")) {
//
//                        JSONArray groups = json.getJSONArray("water_user_groups");
//
//                        for (int i = 0; i < groups.length(); i++) {
//
//                            JSONObject group = groups.getJSONObject(i);
//
//                            String name = group.optString("name_of_beneficiary", "").trim();
//                            String plotNo = group.optString("plot_khata_no", "").trim();
//
//                            if (beneficiaryName.trim().equalsIgnoreCase(name)
//                                    && plotKhataNo.trim().equalsIgnoreCase(plotNo)) {
//
//                                waterUserGroupId =
//                                        group.optInt("water_user_group_id", -1);
//                                break;
//                            }
//                        }
//                    }
//
//                    int finalWaterUserGroupId = waterUserGroupId;
//
//                    new Handler(Looper.getMainLooper()).post(() -> {
//
//                        if (finalWaterUserGroupId == -1) {
//                            progressDialog.dismiss();
//                            new AlertDialog.Builder(context)
//                                    .setTitle("Not Found")
//                                    .setMessage("No matching Water User Group ID found for this beneficiary.")
//                                    .setPositiveButton("OK", null)
//                                    .show();
//                        } else {
//                            // -----------------------------------------------------
//                            // ✅ PASS CORRECT BENEFICIARY NAME TO NEXT FUNCTION
//                            // -----------------------------------------------------
//                            uploadAgriDataWithGroupId(
//                                    context,
//                                    db,
//                                    beneficiaryName,       // ✔ FIXED
//                                    mobile_number,
//                                    finalWaterUserGroupId,
//                                    progressDialog
//                            );
//                        }
//                    });
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                    new Handler(Looper.getMainLooper()).post(() -> {
//                        progressDialog.dismiss();
//                        new AlertDialog.Builder(context)
//                                .setTitle("JSON Error")
//                                .setMessage("Response parsing failed.\n\n" + e.getMessage())
//                                .setPositiveButton("OK", null)
//                                .show();
//                    });
//                }
//            }
//        });
//    }
//
//
//
//
//    private void uploadAgriDataWithGroupId(Context context, SQLiteDatabase db,
//                                           String name_of_beneficiary,
//                                           String mobile_number,
//                                           int waterUserGroupId,
//                                           ProgressDialog progressDialog) {
//        try {
//
//            // ------------------ INIT ------------------
//            JsonObject finalPayload = new JsonObject();
//            SharedPreferences sharedPreferences = context.getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
//            String token = sharedPreferences.getString("token", "");
//            String financial_year_id = "";
//
//            // ========== BASELINE ==============
//            JsonArray baselineArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM baselines WHERE mobile_number = ?",
//                    new String[]{mobile_number})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        financial_year_id = cursor.getString(cursor.getColumnIndexOrThrow("financial_year_id"));
//
//                        JsonObject baselineObj = new JsonObject();
//                        baselineObj.addProperty("mobile_number", mobile_number);
//                      //  baselineObj.addProperty("name_of_beneficiary", name_of_beneficiary);
//                      //  baselineObj.addProperty("financial_year_id", financial_year_id);
//                        baselineArray.add(baselineObj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("baseline", baselineArray);
//
//            // ==================================================================================
//            //      CROPPINGS
//            // ==================================================================================
//            JsonArray cropArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM crop_planning WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("season_id", cursor.getString(cursor.getColumnIndexOrThrow("season_id")));
//                        obj.addProperty("category_id", cursor.getString(cursor.getColumnIndexOrThrow("category_id")));
//                        obj.addProperty("crop_id", cursor.getString(cursor.getColumnIndexOrThrow("crop_id")));
//
//                        obj.addProperty("cultivation", cursor.getDouble(cursor.getColumnIndexOrThrow("area")));
//                        obj.addProperty("production", cursor.getDouble(cursor.getColumnIndexOrThrow("production")));
//                        obj.addProperty("productivity", cursor.getDouble(cursor.getColumnIndexOrThrow("productivity")));
//                        obj.addProperty("market_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("market_rate")));
//                        obj.addProperty("price", String.format(Locale.US, "%.2f", cursor.getDouble(cursor.getColumnIndexOrThrow("price"))));
//                        obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
//                        obj.addProperty("cost", cursor.getDouble(cursor.getColumnIndexOrThrow("input_cost")));
//                        obj.addProperty("profit", cursor.getDouble(cursor.getColumnIndexOrThrow("net_profit")));
//
//                        cropArray.add(obj);
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("croppings", cropArray);
//
//            // ==================================================================================
//            //      LIVESTOCK
//            // ==================================================================================
//            JsonArray livestockArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM livestock WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("name", cursor.getString(cursor.getColumnIndexOrThrow("name")));
//                        obj.addProperty("number", cursor.getString(cursor.getColumnIndexOrThrow("number")));
//                        obj.addProperty("purpose_rearing", cursor.getString(cursor.getColumnIndexOrThrow("purpose_rearing")));
//
//                        obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
//                        obj.addProperty("cost_rearing", cursor.getDouble(cursor.getColumnIndexOrThrow("cost_rearing")));
//                        obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
//                        obj.addProperty("total_livestock_income", String.format(Locale.US, "%.2f", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income"))));
//                        livestockArray.add(obj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("livestocks", livestockArray);
//
//            // ==================================================================================
//            //      ALLIED SECTOR
//            // ==================================================================================
//            JsonArray alliedArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM other_allied_sector WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("sector_name", cursor.getString(cursor.getColumnIndexOrThrow("sector_name")));
//                        obj.addProperty("annual_production", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_production")));
//                        obj.addProperty("unit_of_measurement", cursor.getString(cursor.getColumnIndexOrThrow("unit_of_measurement")));
//                        obj.addProperty("market_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("market_rate")));
//                        obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
//                        obj.addProperty("annual_expenditure", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_expenditure")));
//                        obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("netIncome")));
//
//                        alliedArray.add(obj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("allied_sectors", alliedArray);
//
//            // ==================================================================================
//            //      MICRO ENTERPRISES
//            // ==================================================================================
//            JsonArray microArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM micro_enterprises WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("business_name", cursor.getString(cursor.getColumnIndexOrThrow("business_name")));
//                        obj.addProperty("entrepreneur_name", cursor.getString(cursor.getColumnIndexOrThrow("entrepreneur_name")));
//                        obj.addProperty("persons_employed", cursor.getString(cursor.getColumnIndexOrThrow("persons_employed")));
//                        obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
//                        obj.addProperty("annual_expenditure", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_expenditure")));
//                        obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
//                        obj.addProperty("registration_status", cursor.getString(cursor.getColumnIndexOrThrow("registration_status")));
//
//                        microArray.add(obj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("micro_enterprises", microArray);
//
//            // ==================================================================================
//            //      DAILY WAGE LABOR
//            // ==================================================================================
//            JsonArray laborArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM daily_wage_labors WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("no_of_family_members", cursor.getString(cursor.getColumnIndexOrThrow("no_of_family_members")));
//                        obj.addProperty("working_days", cursor.getString(cursor.getColumnIndexOrThrow("working_days")));
//                        obj.addProperty("seasonal_or_year_round", cursor.getString(cursor.getColumnIndexOrThrow("seasonal_or_year_round")));
//                        obj.addProperty("distance_from_home_km", cursor.getDouble(cursor.getColumnIndexOrThrow("distance_from_home_km")));
//                        obj.addProperty("wage_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("wage_rate")));
//                        obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
//
//                        laborArray.add(obj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("daily_wage_labors", laborArray);
//
//            // ==================================================================================
//            //      SOURCE OF FAMILY INCOME
//            // ==================================================================================
//            JsonArray incomeArray = new JsonArray();
//            try (Cursor cursor = db.rawQuery(
//                    "SELECT * FROM sources_of_income WHERE mobile_number = ? AND name_of_beneficiary = ?",
//                    new String[]{mobile_number, name_of_beneficiary})) {
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        JsonObject obj = new JsonObject();
//                        obj.addProperty("water_user_group_id", waterUserGroupId);
//                        obj.addProperty("financial_year_id", financial_year_id);
//
//                        obj.addProperty("occupation", cursor.getString(cursor.getColumnIndexOrThrow("occupation")));
//                        obj.addProperty("source_type", cursor.getString(cursor.getColumnIndexOrThrow("source_type")));
//                        obj.addProperty("no_of_days_engagement", cursor.getString(cursor.getColumnIndexOrThrow("no_of_days_engagement")));
//                        obj.addProperty("member_involved", cursor.getString(cursor.getColumnIndexOrThrow("member_involved")));
//                        obj.addProperty("annual_income", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_income")));
//
//                        incomeArray.add(obj);
//
//                    } while (cursor.moveToNext());
//                }
//            }
//            finalPayload.add("source_of_family_incomes", incomeArray);
//
//            // ==================================================================================
//            //      API CALL
//            // ==================================================================================
//            OkHttpClient client = new OkHttpClient();
//
//            RequestBody body = RequestBody.create(
//                    finalPayload.toString(),
//                    MediaType.parse("application/json")
//            );
//
//            Request request = new Request.Builder()
//                    .url("https://tsfwatershed.in/api/sync-all-agri-details")
//                    .post(body)
//                    .addHeader("Authorization", "Bearer " + token)
//                    .addHeader("Content-Type", "application/json")
//                    .build();
//
//            client.newCall(request).enqueue(new okhttp3.Callback() {
//                @Override
//                public void onFailure(Call call, IOException e) {
//                    new Handler(Looper.getMainLooper()).post(() -> {
//                        progressDialog.dismiss();
//                        showAlert(context, "Upload Failed", "Error: " + e.getMessage());
//                    });
//                }
//
//                @Override
//                public void onResponse(Call call, Response response) throws IOException {
//                    new Handler(Looper.getMainLooper()).post(() -> {
//                        progressDialog.dismiss();
//                        if (response.isSuccessful()) {
//                            showAlert(context, "Success", "Agri Baseline Uploaded Successfully!");
//                        } else {
//                            showAlert(context, "Error",
//                                    "Upload failed! Server Code: " + response.code());
//                        }
//                    });
//                }
//            });
//
//        } catch (Exception e) {
//            progressDialog.dismiss();
//            e.printStackTrace();
//        }
//    }
//
//    // -----------------------------------------
//    private void showAlert(Context ctx, String title, String msg) {
//        new AlertDialog.Builder(ctx)
//                .setTitle(title)
//                .setMessage(msg)
//                .setPositiveButton("OK", (d, w) -> d.dismiss())
//                .show();
//    }


    public void uploadAgriBaselineFromSQLite(Context context, String mobile_number) {

        SharedPreferences sharedPreferences =
                context.getSharedPreferences("UserLoginData", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Uploading All Beneficiaries, please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        SQLiteDatabase db = new DBHelper(context).getReadableDatabase();

        // ------------------------------------------------------------
        // 🔥 1️⃣ FETCH ALL BENEFICIARIES FROM SQLITE (MULTIPLE)
        // ------------------------------------------------------------
        ArrayList<String> beneficiaryNames = new ArrayList<>();
        ArrayList<String> khataNumbers = new ArrayList<>();

        Cursor c = db.rawQuery(
                "SELECT name_of_beneficiary, plot_khata_no FROM water_user_groups WHERE mobile_number = ?",
                new String[]{mobile_number}
        );

        if (c.moveToFirst()) {
            do {
                beneficiaryNames.add(c.getString(c.getColumnIndexOrThrow("name_of_beneficiary")));
                khataNumbers.add(c.getString(c.getColumnIndexOrThrow("plot_khata_no")));
            } while (c.moveToNext());
        }
        c.close();

        if (beneficiaryNames.isEmpty()) {
            progressDialog.dismiss();
            showAlert(context, "No Data", "No beneficiary found for this mobile number.");
            return;
        }

        // ------------------------------------------------------------
        // 🔥 2️⃣ HIT API: GET ALL WATER USER GROUPS FOR MOBILE NUMBER
        // ------------------------------------------------------------
        String apiUrl = "https://tsfwatershed.in/api/get-water-user-group";

        OkHttpClient client = new OkHttpClient();

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("mobile_number", mobile_number);
        } catch (JSONException e) {
            e.printStackTrace();
            progressDialog.dismiss();
            return;
        }

        RequestBody body = RequestBody.create(
                jsonBody.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(apiUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();
                    showAlert(context, "API Error", e.getMessage());
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful()) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        progressDialog.dismiss();
                        showAlert(context, "Error", "Failed! Code: " + response.code());
                    });
                    return;
                }

                String responseBody = response.body().string();

                try {
                    JSONObject json = new JSONObject(responseBody);

                    JSONArray groups = json.optJSONArray("water_user_groups");
                    if (groups == null || groups.length() == 0) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            progressDialog.dismiss();
                            showAlert(context, "No Group", "No Water User Group found");
                        });
                        return;
                    }

                    // MAP → beneficiaryName + khataNo → groupId
                    HashMap<String, Integer> groupMap = new HashMap<>();

                    for (int i = 0; i < groups.length(); i++) {
                        JSONObject g = groups.getJSONObject(i);

                        String name = g.optString("name_of_beneficiary");
                        String khata = g.optString("plot_khata_no");
                        int groupId = g.optInt("water_user_group_id", -1);

                        String key = name.trim() + "_" + khata.trim();
                        groupMap.put(key, groupId);
                    }

                    new Handler(Looper.getMainLooper()).post(() -> {
                        uploadAllBeneficiariesData(
                                context,
                                db,
                                beneficiaryNames,
                                khataNumbers,
                                groupMap,
                                mobile_number,
                                progressDialog
                        );
                    });

                } catch (JSONException e) {
                    e.printStackTrace();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        progressDialog.dismiss();
                        showAlert(context, "JSON Error", e.getMessage());
                    });
                }

            }
        });
    }



// =====================================================================
// 🔥🔥🔥 3️⃣ FINAL FUNCTION → UPLOAD ALL BENEFICIARIES IN ONE API HIT
// =====================================================================

    private void uploadAllBeneficiariesData(Context context,
                                            SQLiteDatabase db,
                                            ArrayList<String> beneficiaryNames,
                                            ArrayList<String> khataNumbers,
                                            HashMap<String, Integer> groupMap,
                                            String mobile_number,
                                            ProgressDialog progressDialog) {

        try {
            JsonObject finalPayload = new JsonObject();
            JsonArray beneficiaryDataArray = new JsonArray();

            // -----------------------------------------
            // 1️⃣ BASELINE (add only once, outside loop)
            // -----------------------------------------
            JsonArray baselineArray = new JsonArray();
            baselineArray.add(fetchBaselineSingle(db, mobile_number));

            // add to final payload
            finalPayload.add("baseline", baselineArray);

            // -----------------------------------------
            // 2️⃣ BENEFICIARIES LOOP
            // -----------------------------------------
            for (int i = 0; i < beneficiaryNames.size(); i++) {

                String name = beneficiaryNames.get(i);
                String khata = khataNumbers.get(i);
                String key = name.trim() + "_" + khata.trim();

                int groupId = groupMap.containsKey(key) ? groupMap.get(key) : -1;

                if (groupId == -1) continue;

                JsonObject singleBeneficiary = new JsonObject();

                // add croppings per beneficiary
                singleBeneficiary.add("croppings",
                        fetchCroppings(db, name, mobile_number, groupId));

                singleBeneficiary.add("livestocks",
                        fetchlivestocks(db, name, mobile_number, groupId));

                singleBeneficiary.add("allied_sectors",
                        fetchallied_sectors(db, name, mobile_number, groupId));


                singleBeneficiary.add("micro_enterprises",
                        fetchallmicro_enterprises(db, name, mobile_number, groupId));

                singleBeneficiary.add("daily_wage_labors",
                        fetchalldaily_wage_labors(db, name, mobile_number, groupId));

                singleBeneficiary.add("source_of_family_incomes",
                        fetchallsources_of_income(db, name, mobile_number, groupId));

                beneficiaryDataArray.add(singleBeneficiary);
            }

            // add final beneficiary array
            finalPayload.add("beneficiary_data", beneficiaryDataArray);

            // -----------------------------------------
            // 3️⃣ UPLOAD FINAL PAYLOAD
            // -----------------------------------------

            JsonObject updatedPayload = transformPayload(finalPayload);


            uploadFinalPayload(context, updatedPayload, progressDialog);

        } catch (Exception e) {
            progressDialog.dismiss();
            e.printStackTrace();
        }
    }


// =====================================================================
// 🔥 4️⃣ STATIC FETCH METHODS FOR EACH TABLE
// =====================================================================

    private JsonObject fetchBaselineSingle(SQLiteDatabase db, String mobile) {

        JsonObject baselineObj = new JsonObject();

        Cursor cursor = db.rawQuery(
                "SELECT financial_year_id FROM baselines WHERE mobile_number = ? LIMIT 1",
                new String[]{mobile}
        );

        if (cursor.moveToFirst()) {

            financialYearId = cursor.getString(
                    cursor.getColumnIndexOrThrow("financial_year_id")
            );

            baselineObj.addProperty("mobile_number", mobile);
           // baselineObj.addProperty("financial_year_id", financialYearId);
        }

        cursor.close();
        return baselineObj;
    }


    private JsonArray fetchCroppings(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM crop_planning WHERE mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {
            JsonObject obj = new JsonObject();

            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId );
            obj.addProperty("season_id", cursor.getString(cursor.getColumnIndexOrThrow("season_id")));
            obj.addProperty("category_id", cursor.getString(cursor.getColumnIndexOrThrow("category_id")));
            obj.addProperty("crop_id", cursor.getString(cursor.getColumnIndexOrThrow("crop_id")));
            obj.addProperty("cultivation", cursor.getDouble(cursor.getColumnIndexOrThrow("area")));
            obj.addProperty("production", cursor.getDouble(cursor.getColumnIndexOrThrow("production")));
            obj.addProperty("productivity", cursor.getDouble(cursor.getColumnIndexOrThrow("productivity")));
            obj.addProperty("market_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("market_rate")));
            obj.addProperty("price", String.format(Locale.US, "%.2f", cursor.getDouble(cursor.getColumnIndexOrThrow("price"))));
            obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
            obj.addProperty("cost", cursor.getDouble(cursor.getColumnIndexOrThrow("input_cost")));                       obj.addProperty("profit", cursor.getDouble(cursor.getColumnIndexOrThrow("net_profit")));
            arr.add(obj);
        }
        cursor.close();
        return arr;
    }




    private JsonArray fetchlivestocks(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM livestock WHERE  mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId);
            obj.addProperty("name", cursor.getString(cursor.getColumnIndexOrThrow("name")));
            obj.addProperty("number", cursor.getString(cursor.getColumnIndexOrThrow("number")));
            obj.addProperty("purpose_rearing", cursor.getString(cursor.getColumnIndexOrThrow("purpose_rearing")));
            obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
            obj.addProperty("cost_rearing", cursor.getDouble(cursor.getColumnIndexOrThrow("cost_rearing")));
            obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
            obj.addProperty("total_livestock_income", String.format(Locale.US, "%.2f", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income"))));
            arr.add(obj);

        }
        cursor.close();
        return arr;
    }


    private JsonArray fetchallied_sectors(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM other_allied_sector WHERE  mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {

            JsonObject obj = new JsonObject();
            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId);
            obj.addProperty("sector_name", cursor.getString(cursor.getColumnIndexOrThrow("sector_name")));
            obj.addProperty("annual_production", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_production")));
            obj.addProperty("unit_of_measurement", cursor.getString(cursor.getColumnIndexOrThrow("unit_of_measurement")));
            obj.addProperty("market_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("market_rate")));
            obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
            obj.addProperty("annual_expenditure", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_expenditure")));
            obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("netIncome")));
            arr.add(obj);

        }
        cursor.close();
        return arr;
    }


    private JsonArray fetchallmicro_enterprises(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM micro_enterprises WHERE  mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {

            JsonObject obj = new JsonObject();
            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId);
            obj.addProperty("business_name", cursor.getString(cursor.getColumnIndexOrThrow("business_name")));
            obj.addProperty("entrepreneur_name", cursor.getString(cursor.getColumnIndexOrThrow("entrepreneur_name")));
            obj.addProperty("persons_employed", cursor.getString(cursor.getColumnIndexOrThrow("persons_employed")));
            obj.addProperty("total_income", cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
            obj.addProperty("annual_expenditure", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_expenditure")));
            obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
            obj.addProperty("registration_status", cursor.getString(cursor.getColumnIndexOrThrow("registration_status")));
            arr.add(obj);

        }
        cursor.close();
        return arr;
    }

    private JsonArray fetchalldaily_wage_labors(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM daily_wage_labors WHERE  mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {

            JsonObject obj = new JsonObject();
            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId);
            obj.addProperty("no_of_family_members", cursor.getString(cursor.getColumnIndexOrThrow("no_of_family_members")));
            obj.addProperty("working_days", cursor.getString(cursor.getColumnIndexOrThrow("working_days")));
            obj.addProperty("seasonal_or_year_round", cursor.getString(cursor.getColumnIndexOrThrow("seasonal_or_year_round")));
            obj.addProperty("distance_from_home_km", cursor.getDouble(cursor.getColumnIndexOrThrow("distance_from_home_km")));
            obj.addProperty("wage_rate", cursor.getDouble(cursor.getColumnIndexOrThrow("wage_rate")));
            obj.addProperty("net_income", cursor.getDouble(cursor.getColumnIndexOrThrow("net_income")));
            arr.add(obj);

        }
        cursor.close();
        return arr;
    }





    private JsonArray fetchallsources_of_income(SQLiteDatabase db, String name, String mobile, int waterUserGroupId) {
        JsonArray arr = new JsonArray();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM sources_of_income WHERE  mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobile, name}
        );
        while (cursor.moveToNext()) {

            JsonObject obj = new JsonObject();
            obj.addProperty("water_user_group_id", waterUserGroupId);
            obj.addProperty("financial_year_id", financialYearId);
            obj.addProperty("occupation", cursor.getString(cursor.getColumnIndexOrThrow("occupation")));
            obj.addProperty("source_type", cursor.getString(cursor.getColumnIndexOrThrow("source_type")));
            obj.addProperty("no_of_days_engagement", cursor.getString(cursor.getColumnIndexOrThrow("no_of_days_engagement")));
            obj.addProperty("member_involved", cursor.getString(cursor.getColumnIndexOrThrow("member_involved")));
            obj.addProperty("annual_income", cursor.getDouble(cursor.getColumnIndexOrThrow("annual_income")));
            arr.add(obj);

        }
        cursor.close();
        return arr;
    }



// (YOU CAN COPY SAME STYLE FOR OTHER FETCH FUNCTIONS)
// ... livestock, allied, micro, daily wage, etc.

// =====================================================================
// 🔥 5️⃣ FINAL API CALL
// =====================================================================

    private JsonObject transformPayload(JsonObject original) {

        JsonObject newPayload = new JsonObject();

        // baseline remains same
        newPayload.add("baseline", original.getAsJsonArray("baseline"));

        // final flattened arrays
        JsonArray croppingsArr = new JsonArray();
        JsonArray livestocksArr = new JsonArray();
        JsonArray alliedArr = new JsonArray();
        JsonArray microArr = new JsonArray();
        JsonArray dailyArr = new JsonArray();
        JsonArray incomeArr = new JsonArray();

        // Get all beneficiary_data rows
        JsonArray beneficiaries = original.getAsJsonArray("beneficiary_data");

        for (JsonElement benElement : beneficiaries) {
            JsonObject benObj = benElement.getAsJsonObject();

            if (benObj.has("croppings")) {
                JsonArray list = benObj.getAsJsonArray("croppings");
                for (JsonElement e : list) croppingsArr.add(e.getAsJsonObject());
            }

            if (benObj.has("livestocks")) {
                JsonArray list = benObj.getAsJsonArray("livestocks");
                for (JsonElement e : list) livestocksArr.add(e.getAsJsonObject());
            }

            if (benObj.has("allied_sectors")) {
                JsonArray list = benObj.getAsJsonArray("allied_sectors");
                for (JsonElement e : list) alliedArr.add(e.getAsJsonObject());
            }

            if (benObj.has("micro_enterprises")) {
                JsonArray list = benObj.getAsJsonArray("micro_enterprises");
                for (JsonElement e : list) microArr.add(e.getAsJsonObject());
            }

            if (benObj.has("daily_wage_labors")) {
                JsonArray list = benObj.getAsJsonArray("daily_wage_labors");
                for (JsonElement e : list) dailyArr.add(e.getAsJsonObject());
            }

            if (benObj.has("source_of_family_incomes")) {
                JsonArray list = benObj.getAsJsonArray("source_of_family_incomes");
                for (JsonElement e : list) incomeArr.add(e.getAsJsonObject());
            }
        }

        newPayload.add("croppings", croppingsArr);
        newPayload.add("livestocks", livestocksArr);
        newPayload.add("allied_sectors", alliedArr);
        newPayload.add("micro_enterprises", microArr);
        newPayload.add("daily_wage_labors", dailyArr);
        newPayload.add("source_of_family_incomes", incomeArr);

        return newPayload;
    }

    private void uploadFinalPayload(Context context, JsonObject finalPayload, ProgressDialog progressDialog) {

        SharedPreferences sharedPreferences = context.getSharedPreferences("UserLoginData", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        OkHttpClient client = new OkHttpClient();

        RequestBody body = RequestBody.create(
                finalPayload.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://tsfwatershed.in/api/sync-all-agri-details")
                .post(body)
                //.addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();
                    showAlert(context, "Upload Failed", e.getMessage());
                });
            }

            @Override
            public void onResponse(Call call, Response response) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();
                    if (response.isSuccessful()) {
                        showAlert(context, "Success", "All Beneficiaries Uploaded Successfully!");
                    } else {
                        showAlert(context, "Error", "Upload Failed! Code: " + response.code());
                    }
                });
            }
        });
    }


    // =====================================================================
// 🔥 ALERT FUNCTION
// =====================================================================
    private void showAlert(Context context, String title, String msg) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }



    @Override
    public int getItemCount() {
        return dataList.size();
    }
}
