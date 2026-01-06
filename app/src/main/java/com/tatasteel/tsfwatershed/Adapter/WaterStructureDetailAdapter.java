package com.tatasteel.tsfwatershed.Adapter;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetail;
import com.tatasteel.tsfwatershed.Prelabeltsf.Addbenfdetails;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class WaterStructureDetailAdapter extends RecyclerView.Adapter<WaterStructureDetailAdapter.ViewHolder> {

    private Context context;
    private List<WaterHarvestingStructureDetail> list;
    private List<WaterHarvestingStructureDetail> filteredList;

    public WaterStructureDetailAdapter(Context context, List<WaterHarvestingStructureDetail> list) {
        this.context = context;
        this.list = list;
        this.filteredList = new ArrayList<>(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_water_structure_detail, parent, false);
        return new ViewHolder(view);
    }

    // 🔹 Helper method for formatting label + value
    private SpannableStringBuilder formatLabelValue(String label, String value) {
        SpannableStringBuilder builder = new SpannableStringBuilder();

        // Label (Bold + Blue)
        SpannableString labelSpan = new SpannableString(label);
        labelSpan.setSpan(new StyleSpan(Typeface.BOLD), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        labelSpan.setSpan(new ForegroundColorSpan(Color.BLACK), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        builder.append(labelSpan);

        // Value (Normal)
        builder.append(value != null ? value : "");

        return builder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaterHarvestingStructureDetail item = filteredList.get(position);

        // Beneficiary Name
        holder.tvBeneficiaryName.setText(
                formatLabelValue("Beneficiary Name: ", item.getBeneficiaryName())
        );

        // Village, Panchayat, Block, District
        SpannableStringBuilder villageBlockBuilder = new SpannableStringBuilder();
        villageBlockBuilder.append(formatLabelValue("Village: ", item.getVillage()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("Panchayat: ", item.getPanchayat()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("Block: ", item.getBlock()));
        villageBlockBuilder.append(" | ");
        villageBlockBuilder.append(formatLabelValue("District: ", item.getDistrict()));

        holder.tvVillagePanchayatBlockDistrict.setText(villageBlockBuilder);

        // Project Type
        holder.tvProjectType.setText(
                formatLabelValue("Project Type: ", item.getProjectType())
        );

        // Dimensions
        holder.tvDimensions.setText(
                formatLabelValue("Dimensions (L×W×D): ",
                        item.getLength() + " × " + item.getWidth() + " × " + item.getDepth())
        );

        DBHelper dbHelper = new DBHelper(context);
        boolean exists = dbHelper.isPreWorkLevelExists(
                item.getMobile()


        );

        if (exists && "True".equalsIgnoreCase(item.getOnlineuploadstatus())) {
            holder.btnUpdate.setVisibility(View.VISIBLE);
            holder.btnUpload.setVisibility(View.VISIBLE);
            holder.btnNext.setVisibility(View.GONE);
        } else {
            holder.btnUpdate.setVisibility(View.GONE);
            holder.btnUpload.setVisibility(View.GONE);
            holder.btnNext.setVisibility(View.VISIBLE);
        }

        holder.btnUpdate.setOnClickListener(v -> {
            Intent intent = new Intent(context, Addbenfdetails.class);
            intent.putExtra("action", "update");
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
            // ✅ Add Plot No and Measurement Date
            intent.putExtra("measurementDate", item.getMeasurementDate());
            intent.putExtra("plot_no", item.getPlotNo());
            intent.putExtra("mobile", item.getMobile());


            context.startActivity(intent);
        });

        holder.btnUpload.setOnClickListener(v -> {

            uploadWaterStructurelineFromSQLite(v.getContext(), item.getMobile());

        });


        holder.btnNext.setOnClickListener(v -> {
            // Open new activity
            Intent intent = new Intent(context, Addbenfdetails.class);
            intent.putExtra("action", "Save");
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
            // ✅ Add Plot No and Measurement Date
            intent.putExtra("plot_no", item.getPlotNo());
            intent.putExtra("measurement_date", item.getMeasurementDate());
            intent.putExtra("mobile", item.getMobile());


            context.startActivity(intent);
        });

    }

private void uploadWaterStructurelineFromSQLite(Context context, String mobileNumber) {
    SharedPreferences sharedPreferences = context.getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
    String token = sharedPreferences.getString("token", null);
    int userId = sharedPreferences.getInt("user_id", -1);

    if (token == null) {
        showAlert(context, "Unauthorized", "Please login again.");
        return;
    }

    ProgressDialog progressDialog = new ProgressDialog(context);
    progressDialog.setMessage("Fetching baseline data...");
    progressDialog.setCancelable(false);
    progressDialog.show();

    OkHttpClient client = new OkHttpClient();

    // ✅ Prepare payload to fetch baseline
    JSONObject payload = new JSONObject();
    try {
        payload.put("mobile_number", mobileNumber);
    } catch (JSONException e) {
        e.printStackTrace();
    }

    RequestBody body = RequestBody.create(
            payload.toString(),
            MediaType.parse("application/json; charset=utf-8")
    );

    Request request = new Request.Builder()
            .url("https://tsfwatershed.in/api/get-water-user-group")
            .post(body)
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer " + token)
            .build();

    client.newCall(request).enqueue(new okhttp3.Callback() {
        @Override
        public void onFailure(Call call, IOException e) {
            e.printStackTrace();
            new Handler(Looper.getMainLooper()).post(() -> {
                progressDialog.dismiss();
                showAlert(context, "API Request Failed", e.getMessage());
            });
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            String responseBody = response.body() != null ? response.body().string() : "";

            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    JSONObject json = new JSONObject(responseBody);
                    if (!json.optBoolean("status", false)) {
                        progressDialog.dismiss();
                        showAlert(context, "No Baseline Data", "No baseline found for this mobile number.");
                        return;
                    }

                    JSONObject baseline = json.getJSONObject("baseline");
                    int baselineId = baseline.getInt("baseline_id");
                    String applicationCode = baseline.getString("application_code");

                    SQLiteDatabase db = new DBHelper(context).getWritableDatabase();
                    Cursor cursor = db.rawQuery(
                            "SELECT * FROM pre_work_level WHERE mobile_number = ?",
                            new String[]{mobileNumber}
                    );

                    if (cursor == null || cursor.getCount() == 0) {
                        progressDialog.dismiss();
                        showAlert(context, "", "Data not found.");
                        if (cursor != null) cursor.close();
                        db.close();
                        return;
                    }

                    ExecutorService executor = Executors.newFixedThreadPool(3);
                    final int[] remainingUploads = {cursor.getCount()};

                    while (cursor.moveToNext()) {
                        JSONObject jsonBody = new JSONObject();
                        try {
                            String plotKhata = cursor.getString(cursor.getColumnIndexOrThrow("plot_khata"));
                            String measurementDate = cursor.getString(cursor.getColumnIndexOrThrow("measurement_date"));

                            String formattedDate = measurementDate;
                            try {
                                SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                                SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                Date date = inputFormat.parse(measurementDate);
                                formattedDate = outputFormat.format(date);
                            } catch (Exception e) {
                                Log.w("DateParse", "Invalid date format: " + measurementDate);
                            }

                            jsonBody.put("baseline_id", baselineId);
                            jsonBody.put("application_code", applicationCode);
                            jsonBody.put("plot_khata", plotKhata);
                            jsonBody.put("measurement_date", formattedDate);
                            jsonBody.put("lat", cursor.getDouble(cursor.getColumnIndexOrThrow("lat")));
                            jsonBody.put("long", cursor.getDouble(cursor.getColumnIndexOrThrow("long")));
                            jsonBody.put("project_type_id", cursor.getInt(cursor.getColumnIndexOrThrow("project_type_id")));
                            jsonBody.put("tbm_remarks", cursor.getString(cursor.getColumnIndexOrThrow("tbm_remarks")));
                            jsonBody.put("bs", cursor.getDouble(cursor.getColumnIndexOrThrow("bs")));
                            jsonBody.put("hi", cursor.getDouble(cursor.getColumnIndexOrThrow("hi")));
                            jsonBody.put("average_level", cursor.getDouble(cursor.getColumnIndexOrThrow("average_level")));
                            jsonBody.put("user_id", userId);
                            jsonBody.put("picture", "test_image.jpg");

                            // ✅ Convert stations → JSONObject with numbered keys
                            JSONObject stationsObject = new JSONObject();
                            int colIndex = cursor.getColumnIndex("stations");
                            if (colIndex != -1) {
                                String stationsData = cursor.getString(colIndex);
                                if (stationsData != null && !stationsData.trim().isEmpty()) {

                                    String[] stationEntries = stationsData.split("(?=station:)");

                                    int stationCount = 1;
                                    for (String entry : stationEntries) {
                                        entry = entry.trim();
                                        if (entry.isEmpty()) continue;

                                        JSONObject stationObj = new JSONObject();

                                        String[] parts = entry.split(",");
                                        for (String part : parts) {
                                            String[] keyValue = part.split(":", 2);
                                            if (keyValue.length == 2) {
                                                String key = keyValue[0].trim();
                                                String value = keyValue[1].trim();

                                                switch (key) {
                                                    case "station":
                                                        stationObj.put("station", value);
                                                        break;
                                                    case "Change":
                                                        stationObj.put("chainage", value);
                                                        break;
                                                    case "LS":
                                                    case "is":
                                                        stationObj.put("is", value);
                                                        break;
                                                    case "RL":
                                                        stationObj.put("rl", value);
                                                        break;
                                                    case "Remarks":
                                                        stationObj.put("remarks", value);
                                                        break;
                                                }
                                            }
                                        }

                                        if (stationObj.length() > 0) {
                                            stationsObject.put(String.valueOf(stationCount++), stationObj);
                                        }
                                    }
                                }
                            }

                            jsonBody.put("stations", stationsObject);

                            executor.execute(() -> {
                                try {
                                    RequestBody uploadBody = RequestBody.create(
                                            jsonBody.toString(),
                                            MediaType.parse("application/json; charset=utf-8")
                                    );

                                    Request uploadRequest = new Request.Builder()
                                            .url("https://tsfwatershed.in/api/pre-work-levels")
                                            .post(uploadBody)
                                            .addHeader("Content-Type", "application/json")
                                            .addHeader("Authorization", "Bearer " + token)
                                            .build();

                                    try (Response uploadResponse = client.newCall(uploadRequest).execute()) {
                                        String uploadRes = uploadResponse.body() != null ? uploadResponse.body().string() : "";
                                        JSONObject resJson = new JSONObject(uploadRes);

                                        boolean success = resJson.optBoolean("success", false);
                                        String message = resJson.optString("message", "No message from server");

                                        if (uploadResponse.isSuccessful() && success) {
                                            db.execSQL("UPDATE pre_work_level SET onlineuploadstatus = 1 WHERE mobile_number = ?", new Object[]{mobileNumber});
                                            new Handler(Looper.getMainLooper()).post(() -> showAlert(context, "✅ Upload Successful", message));
                                        } else {
                                            new Handler(Looper.getMainLooper()).post(() ->
                                                    showAlert(context, "❌ Upload Failed", "Server Code: " + uploadResponse.code() + "\nMessage: " + message)
                                            );
                                        }

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                        new Handler(Looper.getMainLooper()).post(() -> showAlert(context, "⚠️ Error", e.getMessage()));
                                    }

                                } catch (Exception e) {
                                    e.printStackTrace();
                                    new Handler(Looper.getMainLooper()).post(() -> showAlert(context, "Network Error", e.getMessage()));
                                } finally {
                                    synchronized (remainingUploads) {
                                        remainingUploads[0]--;
                                        if (remainingUploads[0] == 0) {
                                            executor.shutdown();
                                            new Handler(Looper.getMainLooper()).post(progressDialog::dismiss);
                                            db.close();
                                        }
                                    }
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            showAlert(context, "Error", e.getMessage());
                        }
                    }
                    cursor.close();

                } catch (JSONException e) {
                    e.printStackTrace();
                    progressDialog.dismiss();
                    showAlert(context, "Invalid JSON", e.getMessage());
                }
            });
        }
    });
}


    /**
     * ✅ Helper method to show alert dialog
     */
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

    // Search function
    public void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(list);
        } else {
            text = text.toLowerCase();
            for (WaterHarvestingStructureDetail item : list) {
                if (item.getBeneficiaryName().toLowerCase().contains(text) ||
                        item.getVillage().toLowerCase().contains(text) ||
                        item.getProjectType().toLowerCase().contains(text)) {
                    filteredList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBeneficiaryName, tvVillagePanchayatBlockDistrict, tvProjectType,
                tvDimensions, tvPlotMeasurement, tvLatLong;
        Button btnNext,btnUpdate, btnUpload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBeneficiaryName = itemView.findViewById(R.id.tvBeneficiaryName);
            tvVillagePanchayatBlockDistrict = itemView.findViewById(R.id.tvVillagePanchayatBlockDistrict);
            tvProjectType = itemView.findViewById(R.id.tvProjectType);
            tvDimensions = itemView.findViewById(R.id.tvDimensions);
//            tvPlotMeasurement = itemView.findViewById(R.id.tvPlotMeasurement);
//            tvLatLong = itemView.findViewById(R.id.tvLatLong);
            btnNext = itemView.findViewById(R.id.btnNext);
            btnUpdate = itemView.findViewById(R.id.btnupdate);
            btnUpload = itemView.findViewById(R.id.btnupload);
        }
    }
}
