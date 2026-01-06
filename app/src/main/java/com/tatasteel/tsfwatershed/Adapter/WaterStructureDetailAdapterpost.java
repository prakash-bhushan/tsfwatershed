package com.tatasteel.tsfwatershed.Adapter;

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
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetailpost;
import com.tatasteel.tsfwatershed.Postlabel.Addpostlabelbenf;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jspecify.annotations.NonNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class WaterStructureDetailAdapterpost extends RecyclerView.Adapter<WaterStructureDetailAdapterpost.ViewHolder> {

    private Context context;
    private List<WaterHarvestingStructureDetailpost> list;
    private List<WaterHarvestingStructureDetailpost> filteredList;

    // ✅ FIXED Constructor: Use the correct type
    public WaterStructureDetailAdapterpost(Context context, List<WaterHarvestingStructureDetailpost> list) {
        this.context = context;
        this.list = list;
        this.filteredList = new ArrayList<WaterHarvestingStructureDetailpost>(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_water_structure_detail, parent, false);
        return new ViewHolder(view);
    }

    private SpannableStringBuilder formatLabelValue(String label, String value) {
        SpannableStringBuilder builder = new SpannableStringBuilder();
        SpannableString labelSpan = new SpannableString(label);
        labelSpan.setSpan(new StyleSpan(Typeface.BOLD), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        labelSpan.setSpan(new ForegroundColorSpan(Color.BLACK), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        builder.append(labelSpan);
        builder.append(value != null ? value : "");
        return builder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaterHarvestingStructureDetailpost item = filteredList.get(position);

        holder.tvBeneficiaryName.setText(formatLabelValue("Beneficiary Name: ", item.getBeneficiaryName()));

        SpannableStringBuilder villageBlockBuilder = new SpannableStringBuilder();
        villageBlockBuilder.append(formatLabelValue("Village: ", item.getVillage()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("Panchayat: ", item.getPanchayat()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("Block: ", item.getBlock()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("District: ", item.getDistrict()));
        holder.tvVillagePanchayatBlockDistrict.setText(villageBlockBuilder);

        holder.tvProjectType.setText(formatLabelValue("Project Type: ", item.getProjectType()));
        holder.tvDimensions.setText(formatLabelValue("Dimensions (L×W×D): ",
                item.getLength() + " × " + item.getWidth() + " × " + item.getDepth()));

        // ✅ Step 1: Get upload status
        DBHelper dbHelper = new DBHelper(context);
        Boolean status = dbHelper.isMobileNumberAvailable(item.getMobile());

        // ✅ Step 2: Set button visibility according to status
        if (status == true) {
            // No data found yet → show Add (Next) only
            holder.btnUpdate.setVisibility(View.GONE);
            holder.btnUpload.setVisibility(View.VISIBLE);
            holder.btnNext.setVisibility(View.GONE);
        }

       else {
            holder.btnUpdate.setVisibility(View.GONE);
            holder.btnUpload.setVisibility(View.GONE);
            holder.btnNext.setVisibility(View.VISIBLE);

            // Data found & uploaded → show only Next

        }

        // ✅ Step 3: Button actions
        holder.btnUpdate.setOnClickListener(v -> {
            Intent intent = new Intent(context, Addpostlabelbenf.class);
            intent.putExtra("action", "update");
            putCommonExtras(intent, item);
            context.startActivity(intent);
        });

        holder.btnUpload.setOnClickListener(v ->
                uploadPostWorkMeasurementFromSQLite(v.getContext(), item.getMobile()));

        holder.btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(context, Addpostlabelbenf.class);
            intent.putExtra("action", "Save");
            putCommonExtras(intent, item);
            context.startActivity(intent);
        });
    }

    // ✅ Reusable method to pass all extras
    private void putCommonExtras(Intent intent, WaterHarvestingStructureDetailpost item) {
        intent.putExtra("beneficiary_name", item.getBeneficiaryName());
        intent.putExtra("village", item.getVillage());
        intent.putExtra("panchayat", item.getPanchayat());
        intent.putExtra("block", item.getBlock());
        intent.putExtra("district", item.getDistrict());
        intent.putExtra("project_type", item.getProjectType());
        intent.putExtra("length", item.getLength());
        intent.putExtra("width", item.getWidth());
        intent.putExtra("depth", item.getDepth());
        intent.putExtra("latitude", item.getLatitude());
        intent.putExtra("longitude", item.getLongitude());
        intent.putExtra("plot_no", item.getPlotNo());
        intent.putExtra("measurement_date", item.getMeasurementDate());
        intent.putExtra("mobile", item.getMobile());
    }


//    private void uploadPostWorkMeasurementFromSQLite(Context context, String mobileNumber) {
//    SharedPreferences sharedPreferences = context.getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
//    String token = sharedPreferences.getString("token", null);
//    int userId = sharedPreferences.getInt("user_id", -1);
//
//    if (token == null) {
//        showAlert(context, "Unauthorized", "Please login again.");
//        return;
//    }
//
//    ProgressDialog progressDialog = new ProgressDialog(context);
//    progressDialog.setMessage("Uploading Post Work Measurements...");
//    progressDialog.setCancelable(false);
//    progressDialog.show();
//
//    OkHttpClient client = new OkHttpClient();
//
//    // Step 1️⃣: Fetch Baseline ID
//    JSONObject requestPayload = new JSONObject();
//    try {
//        requestPayload.put("mobile_number", mobileNumber);
//    } catch (JSONException e) {
//        e.printStackTrace();
//    }
//
//    RequestBody baselineBody = RequestBody.create(
//            requestPayload.toString(),
//            MediaType.parse("application/json; charset=utf-8")
//    );
//
//    Request baselineRequest = new Request.Builder()
//            .url("https://tsfwatershed.in/api/get-water-user-group")
//            .post(baselineBody)
//            .addHeader("Authorization", "Bearer " + token)
//            .addHeader("Content-Type", "application/json")
//            .build();
//
//    client.newCall(baselineRequest).enqueue(new okhttp3.Callback() {
//        @Override
//        public void onFailure(Call call, IOException e) {
//            e.printStackTrace();
//            new Handler(Looper.getMainLooper()).post(() -> {
//                progressDialog.dismiss();
//                showAlert(context, "API Error", e.getMessage());
//            });
//        }
//
//        @Override
//        public void onResponse(Call call, Response response) throws IOException {
//            String responseBody = response.body() != null ? response.body().string() : "";
//
//            new Handler(Looper.getMainLooper()).post(() -> {
//                try {
//                    JSONObject json = new JSONObject(responseBody);
//                    if (!json.optBoolean("status", false)) {
//                        progressDialog.dismiss();
//                        showAlert(context, "No Baseline Found", "No baseline data available for this mobile number.");
//                        return;
//                    }
//
//                    JSONObject baseline = json.getJSONObject("baseline");
//                    int baselineId = baseline.getInt("baseline_id");
//                    String  tempm= mobileNumber;
//                    SQLiteDatabase db = new DBHelper(context).getReadableDatabase();
//                    // 🧱 Fetch only one unuploaded measurement
//                    Cursor cursor = db.rawQuery(
//                            "SELECT * FROM PostWorkMeasurement WHERE mobile_number = ? AND (uploaded IS NULL OR uploaded = 0) LIMIT 1",
//                            new String[]{mobileNumber}
//                    );
//
//                    if (cursor.getCount() == 0) {
//                        progressDialog.dismiss();
//                        showAlert(context, "No Data", "No Post Work data found for upload.");
//                        cursor.close();
//                        db.close();
//                        return;
//                    }
//
//                    while (cursor.moveToNext()) {
//                        try {
//                            JSONObject uploadPayload = new JSONObject();
//
//                            // 📅 Format date correctly
//                            String measurementDate = cursor.getString(cursor.getColumnIndexOrThrow("measurement_date"));
//                            String formattedDate = measurementDate;
//                            try {
//                                SimpleDateFormat input = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
//                                SimpleDateFormat output = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
//                                Date date = input.parse(measurementDate);
//                                formattedDate = output.format(date);
//                            } catch (Exception ignored) {}
//
//                            // 🧱 Main payload
//                            uploadPayload.put("baseline_id", baselineId);
//                            uploadPayload.put("measurement_date", formattedDate);
//                            uploadPayload.put("bs", cursor.getDouble(cursor.getColumnIndexOrThrow("bs")));
//                            uploadPayload.put("hi", cursor.getDouble(cursor.getColumnIndexOrThrow("hi")));
//                            uploadPayload.put("rl", cursor.getDouble(cursor.getColumnIndexOrThrow("rl")));
//                            uploadPayload.put("lat", cursor.getDouble(cursor.getColumnIndexOrThrow("lat")));
//                            uploadPayload.put("long", cursor.getDouble(cursor.getColumnIndexOrThrow("long")));
//                            uploadPayload.put("length", cursor.getDouble(cursor.getColumnIndexOrThrow("length")));
//                            uploadPayload.put("width", cursor.getDouble(cursor.getColumnIndexOrThrow("width")));
//                            uploadPayload.put("height", cursor.getDouble(cursor.getColumnIndexOrThrow("height")));
//                            uploadPayload.put("remarks", cursor.getString(cursor.getColumnIndexOrThrow("remarks")));
//                            uploadPayload.put("user_id", userId);
//                            uploadPayload.put("post_label", cursor.getString(cursor.getColumnIndexOrThrow("post_label")));
//                            uploadPayload.put("mobile_number", tempm);
//
//                            // 🖼️ Encode all images
//                            String[] imageCols = {
//                                    "inlet_base64",
//                                    "masonry_outlet_base64",
//                                    "masonry_outlet_outer_base64",
//                                    "earthwork_photograph_base64",
//                                    "display_board_base64"
//                            };
//                            for (String col : imageCols) {
//                                int idx = cursor.getColumnIndex(col);
//                                if (idx != -1) {
//                                    byte[] blob = cursor.getBlob(idx);
//                                    if (blob != null) {
//                                        String base64 = Base64.encodeToString(blob, Base64.NO_WRAP);
//                                        uploadPayload.put(col, "data:image/png;base64," + base64);
//                                    }
//                                }
//                            }
//
//                            // 🧩 Layers + Stations by mobile_number
//                            JSONArray layersArray = new JSONArray();
//
//                            Cursor layerCursor = db.rawQuery(
//                                    "SELECT * FROM PostWorkLayer WHERE mobile_number = ?",
//                                    new String[]{mobileNumber}
//                            );
//
//                            while (layerCursor.moveToNext()) {
//                                JSONObject layerObj = new JSONObject();
//                                int layerId = layerCursor.getInt(layerCursor.getColumnIndexOrThrow("id"));
//                                layerObj.put("layer_id", layerId);
//                                layerObj.put("layer_number", layerCursor.getInt(layerCursor.getColumnIndexOrThrow("layer_number")));
//                                layerObj.put("post_label", layerCursor.getString(layerCursor.getColumnIndexOrThrow("post_label")));
//                                layerObj.put("mobile_number", mobileNumber);
//
//                                // 🧱 Fetch stations under this layer
//                                JSONArray stationsArray = new JSONArray();
//                                Cursor stationCursor = db.rawQuery(
//                                        "SELECT * FROM PostWorkStation WHERE layer_id = ? AND mobile_number = ?",
//                                        new String[]{String.valueOf(layerId), mobileNumber}
//                                );
//
//                                while (stationCursor.moveToNext()) {
//                                    JSONObject stationObj = new JSONObject();
//                                    stationObj.put("chainage", stationCursor.getDouble(stationCursor.getColumnIndexOrThrow("chainage")));
//                                    stationObj.put("is", stationCursor.getDouble(stationCursor.getColumnIndexOrThrow("is_value")));
//                                    stationObj.put("rl", stationCursor.getDouble(stationCursor.getColumnIndexOrThrow("rl")));
//                                    stationObj.put("remarks", stationCursor.getString(stationCursor.getColumnIndexOrThrow("remarks")));
//                                    stationObj.put("post_label", stationCursor.getString(stationCursor.getColumnIndexOrThrow("post_label")));
//                                    stationObj.put("mobile_number", mobileNumber);
//                                    stationsArray.put(stationObj);
//                                }
//                                stationCursor.close();
//
//                                layerObj.put("stations", stationsArray);
//                                layersArray.put(layerObj);
//                            }
//
//                            layerCursor.close();
//                            uploadPayload.put("layers", layersArray);
//
//                            // ✅ Log the final payload for verification
//                            Log.d("UPLOAD_PAYLOAD", uploadPayload.toString());
//
//                            // 🌐 Upload to API
//                            RequestBody uploadBody = RequestBody.create(
//                                    uploadPayload.toString(),
//                                    MediaType.parse("application/json; charset=utf-8")
//                            );
//
//                            Request uploadRequest = new Request.Builder()
//                                    .url("https://tsfwatershed.in/api/post-levels")
//                                    .post(uploadBody)
//                                    .addHeader("Authorization", "Bearer " + token)
//                                    .addHeader("Content-Type", "application/json")
//                                    .build();
//
//                            client.newCall(uploadRequest).enqueue(new okhttp3.Callback() {
//                                @Override
//                                public void onFailure(Call call, IOException e) {
//                                    e.printStackTrace();
//                                    new Handler(Looper.getMainLooper()).post(() ->
//                                            showAlert(context, "Upload Failed", e.getMessage())
//                                    );
//                                }
//
//                                @Override
//                                public void onResponse(Call call, Response response) throws IOException {
//                                    String res = response.body() != null ? response.body().string() : "";
//                                    new Handler(Looper.getMainLooper()).post(() -> {
//                                        try {
//                                            if (response.isSuccessful()) {
//                                                JSONObject resJson = new JSONObject(res);
//                                                boolean success = resJson.optBoolean("success", false);
//                                                if (success) {
//                                                    int postLevelId = resJson.optInt("post_level_id", -1);
//
//                                                    SQLiteDatabase writableDb = new DBHelper(context).getWritableDatabase();
//                                                    ContentValues values = new ContentValues();
//                                                    values.put("uploaded", 1);
//                                                    values.put("remarks", "Uploaded, PostLevelID: " + postLevelId);
//
//                                                  //  String mobileNumber = cursor.getString(cursor.getColumnIndexOrThrow("mobile_number"));
//
//                                                    writableDb.update(
//                                                            "PostWorkMeasurement",
//                                                            values,
//                                                            "mobile_number = ?",
//                                                            new String[]{mobileNumber}
//                                                    );
//
//                                                    writableDb.close();
//                                                    showAlert(context, "Success", "Uploaded successfully!\nPostLevel ID: " + postLevelId);
//                                                } else {
//                                                    showAlert(context, "Server Error", res);
//                                                }
//                                            } else {
//                                                showAlert(context, "Server Error", res);
//                                            }
//
//                                        } catch (Exception ex) {
//                                            showAlert(context, "Response Parse ","Error");
//                                        }
//                                    });
//                                }
//                            });
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            showAlert(context, "Data Error", e.getMessage());
//                        }
//                    }
//
//                    cursor.close();
//                    db.close();
//                    progressDialog.dismiss();
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                    progressDialog.dismiss();
//                    showAlert(context, "Invalid Response", e.getMessage());
//                }
//            });
//        }
//    });
//}




    private void uploadPostWorkMeasurementFromSQLite(Context context, String mobileNumber) {

        SharedPreferences sharedPreferences = context.getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
        String token = sharedPreferences.getString("token", null);
        int userId = sharedPreferences.getInt("user_id", -1);

        if (token == null) {
            showAlert(context, "Unauthorized", "Please login again.");
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Uploading Post Work Measurements...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        OkHttpClient client = new OkHttpClient();

        // ============================
        // STEP–1 : FETCH BASELINE ID
        // ============================
        JSONObject req = new JSONObject();
        try { req.put("mobile_number", mobileNumber); } catch (Exception ignored) {}

        RequestBody baseBody = RequestBody.create(
                req.toString(),
                MediaType.parse("application/json; charset=utf-8")
        );

        Request baseReq = new Request.Builder()
                .url("https://tsfwatershed.in/api/get-water-user-group")
                .post(baseBody)
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(baseReq).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();
                    showAlert(context, "API Error", e.getMessage());
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "";

                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        JSONObject js = new JSONObject(body);

                        if (!js.optBoolean("status", false)) {
                            progressDialog.dismiss();
                            showAlert(context, "Not Found", "No baseline associated with this mobile number.");
                            return;
                        }

                        int baselineId = js.getJSONObject("baseline").getInt("baseline_id");

                        // ===================================================
                        // STEP–2 : FETCH MEASUREMENT (only un-uploaded data)
                        // ===================================================
                        DBHelper helper = new DBHelper(context);
                        SQLiteDatabase db = helper.getReadableDatabase();

                        Cursor cur = db.rawQuery(
                                "SELECT * FROM PostWorkMeasurement WHERE mobile_number=? AND (uploaded IS NULL OR uploaded=0) LIMIT 1",
                                new String[]{mobileNumber}
                        );

                        if (cur.getCount() == 0) {
                            cur.close();
                            db.close();
                            progressDialog.dismiss();
                            showAlert(context, "No Data", "Data Already uploaded.");
                            return;
                        }

                        while (cur.moveToNext()) {

                            try {
                                JSONObject payload = new JSONObject();

                                // ----------------------------------
                                // DATE FORMAT FIX
                                // ----------------------------------
                                String mDate = cur.getString(cur.getColumnIndexOrThrow("measurement_date"));
                                String finalDate = mDate;
                                try {
                                    SimpleDateFormat i = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                                    SimpleDateFormat o = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                    finalDate = o.format(i.parse(mDate));
                                } catch (Exception ignored) {}

                                payload.put("baseline_id", baselineId);
                                payload.put("measurement_date", finalDate);
                                payload.put("bs", cur.getDouble(cur.getColumnIndexOrThrow("bs")));
                                payload.put("hi", cur.getDouble(cur.getColumnIndexOrThrow("hi")));
                                payload.put("rl", cur.getDouble(cur.getColumnIndexOrThrow("rl")));
                                payload.put("lat", cur.getDouble(cur.getColumnIndexOrThrow("lat")));
                                payload.put("long", cur.getDouble(cur.getColumnIndexOrThrow("long")));
                                payload.put("length", cur.getDouble(cur.getColumnIndexOrThrow("length")));
                                payload.put("width", cur.getDouble(cur.getColumnIndexOrThrow("width")));
                                payload.put("height", cur.getDouble(cur.getColumnIndexOrThrow("height")));
                                payload.put("remarks", cur.getString(cur.getColumnIndexOrThrow("remarks")));
                                payload.put("post_label", cur.getString(cur.getColumnIndexOrThrow("post_label")));
                                payload.put("mobile_number", mobileNumber);
                                payload.put("user_id", userId);

                                // ----------------------------------
                                // IMAGES
                                // ----------------------------------
                                String[] imgCols = {
                                        "inlet_base64",
                                        "masonry_outlet_base64",
                                        "masonry_outlet_outer_base64",
                                        "earthwork_photograph_base64",
                                        "display_board_base64"
                                };

                                for (String col : imgCols) {
                                    int idx = cur.getColumnIndex(col);

                                    if (idx != -1) {
                                        byte[] blob = cur.getBlob(idx);

                                        if (blob != null && blob.length > 0) {
                                            String compressedBase64 = compressImageToUnder1MB(blob);
                                            payload.put(col, "data:image/jpeg;base64," + compressedBase64);
                                        } else {
                                            payload.put(col, "");
                                        }
                                    }
                                }

                                // ==================================================
                                // STEP–3 : LAYERS + STATIONS (correct query)
                                // ==================================================
                                JSONArray layersArr = new JSONArray();

                                Cursor lc = db.rawQuery(
                                        "SELECT id, layer_number, post_label FROM PostWorkLayer WHERE mobile_number=?",
                                        new String[]{mobileNumber}
                                );

                                while (lc.moveToNext()) {
                                    JSONObject layerObj = new JSONObject();

                                    int layerId = lc.getInt(0);
                                    layerObj.put("layer_id", layerId);
                                    layerObj.put("layer_number", lc.getInt(1));
                                    layerObj.put("post_label", lc.getString(2));
                                    layerObj.put("mobile_number", mobileNumber);

                                    // ---- Stations ----
                                    JSONArray stationArr = new JSONArray();
                                    Cursor sc = db.rawQuery(
                                            "SELECT chainage, is_value, rl, remarks, post_label FROM PostWorkStation WHERE layer_id=? AND mobile_number=?",
                                            new String[]{String.valueOf(layerId), mobileNumber}
                                    );

                                    while (sc.moveToNext()) {
                                        JSONObject st = new JSONObject();
                                        st.put("chainage", sc.getDouble(0));
                                        st.put("is", sc.getDouble(1));
                                        st.put("rl", sc.getDouble(2));
                                        st.put("remarks", sc.getString(3));
                                        st.put("post_label", sc.getString(4));
                                        st.put("mobile_number", mobileNumber);
                                        stationArr.put(st);
                                    }
                                    sc.close();

                                    layerObj.put("stations", stationArr);
                                    layersArr.put(layerObj);
                                }
                                lc.close();

                                payload.put("layers", layersArr);

                                Log.d("UPLOAD_PAYLOAD", payload.toString());

                                // ==================================================
                                // STEP–4 : Upload to API
                                // ==================================================
                                RequestBody uBody = RequestBody.create(
                                        payload.toString(),
                                        MediaType.parse("application/json; charset=utf-8")
                                );

                                Request uReq = new Request.Builder()
                                        .url("https://tsfwatershed.in/api/post-levels")
                                        .post(uBody)
                                        .addHeader("Authorization", "Bearer " + token)
                                        .addHeader("Content-Type", "application/json")
                                        .build();

                                client.newCall(uReq).enqueue(new Callback() {
                                    @Override
                                    public void onFailure(Call call, IOException e) {
                                        new Handler(Looper.getMainLooper()).post(() ->
                                                showAlert(context, "Upload Failed", e.getMessage())
                                        );
                                    }

                                    @Override
                                    public void onResponse(Call call, Response res) throws IOException {
                                        String resp = res.body() != null ? res.body().string() : "";

                                        new Handler(Looper.getMainLooper()).post(() -> {
                                            try {
                                                JSONObject r = new JSONObject(resp);
                                                if (res.isSuccessful() && r.optBoolean("success", false)) {

                                                    int postLevelId = r.optInt("post_level_id");

                                                    // Update flag
                                                    SQLiteDatabase wdb = new DBHelper(context).getWritableDatabase();
                                                    ContentValues v = new ContentValues();
                                                    v.put("uploaded", 1);
                                                    v.put("remarks", "Uploaded, PostLevelID: " + postLevelId);

                                                    wdb.update("PostWorkMeasurement", v, "mobile_number=?", new String[]{mobileNumber});
                                                    wdb.close();

                                                    showAlert(context, "Success", "Uploaded successfully.\nPostLevel ID: " + postLevelId);

                                                } else {
                                                   // showAlert(context, "Server Error", resp);
                                                }
                                            } catch (Exception ex) {
                                                //showAlert(context, "Response Error", ex.getMessage());
                                            }
                                        });
                                    }
                                });

                            } catch (Exception e) {
                                showAlert(context, "Error", e.getMessage());
                            }
                        }

                        cur.close();
                        db.close();
                        progressDialog.dismiss();

                    } catch (Exception ex) {
                        progressDialog.dismiss();
                        showAlert(context, "Error", ex.getMessage());
                    }
                });
            }
        });
    }

    private String compressImageToUnder1MB(byte[] blob) {
        if (blob == null || blob.length == 0) return "";

        final int MAX_SIZE = 1 * 1024 * 1024; // 1 MB

        // Decode BLOB to bitmap
        Bitmap bitmap = BitmapFactory.decodeByteArray(blob, 0, blob.length);
        if (bitmap == null) return "";

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int quality = 100;

        // Step 1: Compress by reducing quality
        do {
            baos.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            quality -= 5;

            if (quality <= 5) break; // Stop infinite quality dropping

        } while (baos.size() > MAX_SIZE);

        // Step 2: If still bigger than 1MB → reduce resolution
        while (baos.size() > MAX_SIZE) {

            int newWidth = (int) (bitmap.getWidth() * 0.8);
            int newHeight = (int) (bitmap.getHeight() * 0.8);

            if (newWidth < 300 || newHeight < 300) break; // safety stop

            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);

            baos.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
        }

        // Return Base64
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
    }


    private void showAlert(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(list);
        } else {
            text = text.toLowerCase();
            for (WaterHarvestingStructureDetailpost item : list) {
                if (item.getBeneficiaryName().toLowerCase().contains(text) ||
                        item.getVillage().toLowerCase().contains(text) ||
                        item.getProjectType().toLowerCase().contains(text)) {
                    filteredList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBeneficiaryName, tvVillagePanchayatBlockDistrict, tvProjectType, tvDimensions;
        Button btnNext, btnUpdate, btnUpload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBeneficiaryName = itemView.findViewById(R.id.tvBeneficiaryName);
            tvVillagePanchayatBlockDistrict = itemView.findViewById(R.id.tvVillagePanchayatBlockDistrict);
            tvProjectType = itemView.findViewById(R.id.tvProjectType);
            tvDimensions = itemView.findViewById(R.id.tvDimensions);
            btnNext = itemView.findViewById(R.id.btnNext);
            btnUpdate = itemView.findViewById(R.id.btnupdate);
            btnUpload = itemView.findViewById(R.id.btnupload);
        }
    }
}
