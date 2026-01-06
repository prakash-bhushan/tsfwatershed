package com.tatasteel.tsfwatershed.Prelabeltsf;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import java.util.Calendar;

public class Addbenfdetails extends AppCompatActivity {

    TextView tvBeneficiaryName, tvDimensions, tvVillage, tvPanchayat, tvBlock, tvDistrict, tvProjectType;
    EditText PlotNo;
    EditText etMeasurementDate, etLatitude, etLongitude;
    LinearLayout layoutRows;
    EditText txtautocalculateav;

    String benfmobilenumber;
    Button btnsave,btnclose;
    String  actiontype;
    Button   btnAddlayer;

    private EditText editChangeTxt, editBSTxt, editLSTxt, editFSTxt, editHITxt, editRLTxt, editRemarksTxt,editChangeStation;
    private double defaultHI = 200.0; // ✅ Default HI value
  // private EditText edittextbs,edittexthi,editremarks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addbenfdetails);
       // btnAddlayer = findViewById(R.id.btnAddlayer);
        // 🔹 Bind views
        PlotNo= findViewById(R.id.PlotNo);
        tvDimensions = findViewById(R.id.tvDimensions);
        tvBeneficiaryName = findViewById(R.id.tvBeneficiaryName);
        tvDimensions = findViewById(R.id.tvDimensions);
        tvVillage = findViewById(R.id.tvVillage);
        tvPanchayat = findViewById(R.id.tvPanchayat);
        tvBlock = findViewById(R.id.tvBlock);
        tvDistrict = findViewById(R.id.tvDistrict);
        tvProjectType = findViewById(R.id.tvProjectType);
        etMeasurementDate = findViewById(R.id.etMeasurementDate);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        txtautocalculateav = findViewById(R.id.txtautocalculateav);
        editChangeTxt = findViewById(R.id.editChange);
        editChangeStation =findViewById(R.id.editChangeStation);

        editBSTxt = findViewById(R.id.edittextbs);
        editLSTxt = findViewById(R.id.editls);
        editFSTxt = findViewById(R.id.editfs); // FS = IS
        editHITxt = findViewById(R.id.edittexthi);
        editRLTxt = findViewById(R.id.edittextrl);
        editRemarksTxt = findViewById(R.id.editremarks);

        // 🔹 Set initial HI value
        editHITxt.setText(String.valueOf(defaultHI));

        // 🔹 BS change listener → update HI
        editBSTxt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateHIandRL();
            }
        });

        // 🔹 FS change listener → update RL
        editFSTxt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateHIandRL();
            }
        });



        // 🔹 Receive data from Intent
        String action = getIntent().getStringExtra("action");

        String beneficiaryName = getIntent().getStringExtra("beneficiary_name");
        String village = getIntent().getStringExtra("village");
        String panchayat = getIntent().getStringExtra("panchayat");
        String block = getIntent().getStringExtra("block");
        String district = getIntent().getStringExtra("district");
        String projectType = getIntent().getStringExtra("project_type");
        double length = getIntent().getDoubleExtra("length", 0);
        double width = getIntent().getDoubleExtra("width", 0);
        double depth = getIntent().getDoubleExtra("depth", 0);
        double latitude = getIntent().getDoubleExtra("latitude", 0);
        double longitude = getIntent().getDoubleExtra("longitude", 0);

        String plotNo = getIntent().getStringExtra("plot_no");
        PlotNo.setText(plotNo);
        String measurementDate = getIntent().getStringExtra("measurement_date");
        String mobile = getIntent().getStringExtra("mobile");

        benfmobilenumber =mobile;
        actiontype = action;
        if ("update".equals(actiontype)){
            tvBeneficiaryName.setText("Beneficiary Name: " + beneficiaryName);
            tvVillage.setText("Village: " + village);
            tvPanchayat.setText("Panchayat: " + panchayat);
            tvBlock.setText("Block: " + block);
            tvDistrict.setText("District: " + district);
            tvProjectType.setText("Project Type: " + projectType);
            tvDimensions.setText("Dimensions (L×W×D): " + length + " × " + width + " × " + depth);
            etLatitude.setText(String.valueOf(latitude));
            etLongitude.setText(String.valueOf(longitude));

            // 🔹 Make all fields non-editable except Measurement Date
            tvBeneficiaryName.setEnabled(false);
            tvDimensions.setEnabled(false);
            tvVillage.setEnabled(false);
            tvPanchayat.setEnabled(false);
            tvBlock.setEnabled(false);
            tvDistrict.setEnabled(false);
            tvProjectType.setEnabled(false);
            etLatitude.setEnabled(false);
            etLongitude.setEnabled(false);
            PlotNo.setEnabled(false);
            // 🔹 Measurement Date: open DatePicker when clicked
            etMeasurementDate.setFocusable(false);
            etMeasurementDate.setClickable(true);
            etMeasurementDate.setText(measurementDate); // pre-fill if available

            etMeasurementDate.setOnClickListener(v -> {
                final Calendar calendar = Calendar.getInstance();

                // If already set, parse existing date
                if (etMeasurementDate.getText().toString().length() == 10) {
                    String[] parts = etMeasurementDate.getText().toString().split("-");
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);
                    calendar.set(year, month, day);
                }

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        Addbenfdetails.this,
                        (view, year, month, dayOfMonth) -> {
                            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
                            etMeasurementDate.setText(selectedDate);
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            });


            layoutRows = findViewById(R.id.layoutRows);
            Button btnAddlayer = findViewById(R.id.btnAddlayer);

// Click listener to add new row
            btnAddlayer.setOnClickListener(v -> addDynamicRow());
         //   addDynamicRow();
            loadPrelabelData(mobile);

        }
else {
            // 🔹 Set values into UI
            tvBeneficiaryName.setText("Beneficiary Name: " + beneficiaryName);
            tvVillage.setText("Village: " + village);
            tvPanchayat.setText("Panchayat: " + panchayat);
            tvBlock.setText("Block: " + block);
            tvDistrict.setText("District: " + district);
            tvProjectType.setText("Project Type: " + projectType);
            tvDimensions.setText("Dimensions (L×W×D): " + length + " × " + width + " × " + depth);
            etLatitude.setText(String.valueOf(latitude));
            etLongitude.setText(String.valueOf(longitude));
             plotNo = getIntent().getStringExtra("plot_no");
             PlotNo.setText(plotNo);


            // 🔹 Make all fields non-editable except Measurement Date
            tvBeneficiaryName.setEnabled(false);
            tvDimensions.setEnabled(false);
            tvVillage.setEnabled(false);
            tvPanchayat.setEnabled(false);
            tvBlock.setEnabled(false);
            tvDistrict.setEnabled(false);
            tvProjectType.setEnabled(false);
            etLatitude.setEnabled(false);
            etLongitude.setEnabled(false);
            PlotNo.setEnabled(false);
            // 🔹 Measurement Date: open DatePicker when clicked
            etMeasurementDate.setFocusable(false);
            etMeasurementDate.setClickable(true);
            etMeasurementDate.setText(measurementDate); // pre-fill if available
            etMeasurementDate.setOnClickListener(v -> {
                final Calendar calendar = Calendar.getInstance();

                // If already set, parse existing date
                if (etMeasurementDate.getText().toString().length() == 10) {
                    String[] parts = etMeasurementDate.getText().toString().split("-");
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);
                    calendar.set(year, month, day);
                }

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        Addbenfdetails.this,
                        (view, year, month, dayOfMonth) -> {
                            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
                            etMeasurementDate.setText(selectedDate);
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            });


            layoutRows = findViewById(R.id.layoutRows);
            Button btnAddlayer = findViewById(R.id.btnAddlayer);

// Click listener to add new row
            btnAddlayer.setOnClickListener(v -> addDynamicRow());
            addDynamicRow();
           // loadPrelabelData(mobile);
        }

        btnsave = (Button)findViewById(R.id.btnsave);
        btnclose = (Button)findViewById(R.id.btnclose);

        btnclose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your logic here
                // Example: close dialog, finish activity, or show a Toast
                Intent intent =new Intent(getApplicationContext(), Homedashbord.class);
                startActivity(intent);
            }
        });


        btnsave.setOnClickListener(v -> savePreWorkLevel());


    }

    private void calculateHIandRL() {
        double bs = parseDouble(editBSTxt.getText().toString());
        double fs = parseDouble(editFSTxt.getText().toString());

        // ✅ HI = 200 + BS
        double hi = defaultHI + bs;
        editHITxt.setText(String.format("%.3f", hi));

        // ✅ RL = HI - FS
        //double rl = hi - bs;
       // editRLTxt.setText(String.format("%.3f", rl));
    }


    private void savePreWorkLevel() {
        // Collect values from screen
        String plotNo = PlotNo.getText().toString().trim();
      //  String measurementDate = etMeasurementDate.getText().toString().trim();
        double latitude = parseDouble(etLatitude.getText().toString().trim());
        double longitude = parseDouble(etLongitude.getText().toString().trim());

        // Average RL
        double avgRL = parseDouble(
                txtautocalculateav.getText().toString().replace("Average RL:", "").trim()
        );

        // Get baselineId & projectTypeId by mobile_number from 'baselines' table
        String mobile = benfmobilenumber;
        DBHelper dbHelper = new DBHelper(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int projectId = 0;
        int projectTypeId = 0;

        Cursor cursor = db.rawQuery(
                "SELECT project_id, project_type_id FROM baselines WHERE mobile_number = ?",
                new String[]{mobile}
        );
        if (cursor != null && cursor.moveToFirst()) {
            projectId = cursor.getInt(cursor.getColumnIndexOrThrow("project_id"));
            projectTypeId = cursor.getInt(cursor.getColumnIndexOrThrow("project_type_id"));
        }
        if (cursor != null) cursor.close();

        // Concatenate station rows
        StringBuilder stationsBuilder = new StringBuilder();

        double bsValue = 0.0;
        double hiValue = 0.0;
        double FSValue =0.0;
        String lastRemarks = "";

        for (int i = 0; i < layoutRows.getChildCount(); i++) {
            View row = layoutRows.getChildAt(i);
            EditText editChangeStation =row.findViewById(R.id.editChangeStation);
            EditText editChange = row.findViewById(R.id.editChange);
            EditText editBS = row.findViewById(R.id.edittextbs);
            EditText editLS = row.findViewById(R.id.editls);
            EditText editFS = row.findViewById(R.id.editfs);
            EditText editHI = row.findViewById(R.id.edittexthi);
            EditText editRL = row.findViewById(R.id.edittextrl);
            EditText editRemarks = row.findViewById(R.id.editremarks);

            // parse BS and HI
            String bsStr = editBS.getText().toString().trim();
            String hiStr = editHI.getText().toString().trim();
            String remarksStr = editRemarks.getText().toString().trim();

            if (!bsStr.isEmpty()) bsValue = parseDouble(bsStr);
            if (!hiStr.isEmpty()) hiValue = parseDouble(hiStr);
            if (!remarksStr.isEmpty()) lastRemarks = remarksStr;  // save latest remarks
            stationsBuilder.append("station: ").append(editChangeStation.getText().toString());
            stationsBuilder.append(", Change: ").append(editChange.getText().toString())
                    .append(", BS: ").append(bsStr)
                    .append(", LS: ").append(editLS.getText().toString())
                    .append(", FS: ").append(FSValue)
                    .append(", HI: ").append(hiStr)
                    .append(", RL: ").append(editRL.getText().toString())
                    .append(", Remarks: ").append(remarksStr)
                    .append("\n");
        }

        String stations = stationsBuilder.toString();

        // ✅ Insert/Update DB with remarks
        dbHelper.insertPreWorkLevel(
                db,
                projectId,
                "APP001",        // application code
                plotNo,
                etMeasurementDate.getText().toString(),
                latitude,
                longitude,
                projectTypeId,
                editRemarksTxt.getText().toString(),     // ✅ tbm_remarks (saving last remarks or general one)
                stations,
                parseDoubleSafe(editBSTxt.getText().toString()), // BS as double
                parseDoubleSafe(editHITxt.getText().toString()), // HI as double
                avgRL, // Auto Avg as double
                mobile
        );

        db.close();

        // Show AlertDialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Pre Work Level saved successfully!")
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                    Intent intent = new Intent(getApplicationContext(), Homedashbord.class);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    private Double parseDoubleSafe(String string) {
        try {
            return Double.parseDouble(string.trim());
        } catch (Exception e) {
            return 0.0;  // default if empty or invalid
        }

    }


    private void loadPrelabelData(String mobile) {
        DBHelper dbHelper = new DBHelper(this);
        Cursor cursor = dbHelper.getPrelabelDetailsviewdetial(mobile);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String remarkstbm = cursor.getString(cursor.getColumnIndexOrThrow("tbm_remarks"));
                String bstbm= cursor.getString(cursor.getColumnIndexOrThrow("bs"));
                String hitbm = cursor.getString(cursor.getColumnIndexOrThrow("hi"));
                String average_leveltbm = cursor.getString(cursor.getColumnIndexOrThrow("average_level"));
                String etMeasurementDatetbm = cursor.getString(cursor.getColumnIndexOrThrow("measurement_date"));
                editBSTxt.setText(bstbm);
                editHITxt.setText(hitbm);
                editRemarksTxt.setText(remarkstbm);
                txtautocalculateav.setText(average_leveltbm);
                etMeasurementDate.setText(etMeasurementDatetbm);

                // Parse stations

                String stationsData = cursor.getString(cursor.getColumnIndexOrThrow("stations"));

                // Each station separated by newline
                String[] stationRows = stationsData.split("\n");

                for (String station : stationRows) {
                    if (!station.trim().isEmpty()) {
                        // Parse each field from "Change: 0, BS: 1, LS: 3, FS: 5, HI: 201.00, RL: 196.00, Remarks: "
                        String stationid = getValueFromStation(station, "station");
                        String change = getValueFromStation(station, "Change");
                        String bs = getValueFromStation(station, "BS");
                        String ls = getValueFromStation(station, "LS");
                        String fs = getValueFromStation(station, "FS");
                        String hi = getValueFromStation(station, "HI");
                        String rl = getValueFromStation(station, "RL");
                        String remarks = getValueFromStation(station, "Remarks");

                        addDynamicRowWithData(id,stationid, change, bs, ls, fs, hi, rl, remarks);
                    }
                }

            } while (cursor.moveToNext());

            cursor.close();
        } else {
            addDynamicRow(); // no saved data, create empty row
        }

    }

    // Helper to parse value from station string
    private String getValueFromStation(String station, String key) {
        try {
            int start = station.indexOf(key + ": ");
            if (start == -1) return "";
            start += key.length() + 1;

            int end = station.indexOf(",", start);
            if (end == -1) end = station.length();

            return station.substring(start, end).trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void addDynamicRowWithData(int id, String stationid,String change, String bs, String ls, String fs, String hi, String rl, String remarks) {
        // Inflate row layout
        View row = getLayoutInflater().inflate(R.layout.layoutpreelblenty, null);

        // References to EditTexts
        EditText editChangeStation = row.findViewById(R.id.editChangeStation);
        EditText editChange = row.findViewById(R.id.editChange);
        EditText editBS = row.findViewById(R.id.edittextbs);
        EditText editLS = row.findViewById(R.id.editls);
        EditText editFS = row.findViewById(R.id.editfs);  // FS = IS
        EditText editHI = row.findViewById(R.id.edittexthi);
        EditText editRL = row.findViewById(R.id.edittextrl);
        EditText editRemarks = row.findViewById(R.id.editremarks);

        // Set saved values into the EditTexts
        editChangeStation.setText(stationid);
        editChange.setText(change);
        editBS.setText(bs);
        editLS.setText(ls);
        editFS.setText(fs);
        editHI.setText(hi);
        editRL.setText(rl);
        editRemarks.setText(remarks);

        // Store the row's DB id in the tag (useful for update/delete later)
        row.setTag(id);

        // Make HI and RL read-only
        editHI.setEnabled(false);
        editRL.setEnabled(false);

        // Delete button
        ImageButton btnDelete = row.findViewById(R.id.btnDeleteLand);
        btnDelete.setOnClickListener(v -> {
            layoutRows.removeView(row);
            updateAverageRL();
        });

        // Add watcher for recalculation if user changes BS or FS
        TextWatcher calculationWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                double bsVal = parseDouble(editBS.getText().toString());
                double fsVal = parseDouble(editHITxt.getText().toString());

                double hiVal = 200 + bsVal;
                double rlVal = hiVal - fsVal;

                editHI.setText(String.format("%.2f", hiVal));
                editRL.setText(String.format("%.2f", rlVal));

                updateAverageRL();
            }
        };
        editBS.addTextChangedListener(calculationWatcher);
        editFS.addTextChangedListener(calculationWatcher);

        // Finally add this row to parent container
        layoutRows.addView(row);
    }



    private void addDynamicRow() {
        // Inflate the row layout
        View row = getLayoutInflater().inflate(R.layout.layoutpreelblenty, null);
        EditText editChangeStation = row.findViewById(R.id.editChangeStation);

        EditText editChange = row.findViewById(R.id.editChange);
        EditText editBS = row.findViewById(R.id.edittextbs);
        EditText editls = row.findViewById(R.id.editls);
        EditText editFS = row.findViewById(R.id.editfs); // IS
        EditText editHI = row.findViewById(R.id.edittexthi);
        EditText editRL = row.findViewById(R.id.edittextrl);
        EditText editRemarks = row.findViewById(R.id.editremarks);
        ImageButton btnDelete = row.findViewById(R.id.btnDeleteLand);

        editHI.setEnabled(false);
        editRL.setEnabled(false);

        // 🔹 Auto station numbering
        int stationNo = layoutRows.getChildCount() + 1;
        editChangeStation.setText(String.valueOf(stationNo));

        // 🔹 Delete row
        btnDelete.setOnClickListener(v -> {
            layoutRows.removeView(row);
            updateStationNumbers();
            updateAverageRL();
        });

        // 🔹 Watcher for BS / FS -> HI / RL calculation
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                double ls = parseDouble(editls.getText().toString());
                double hi = parseDouble(editHITxt.getText().toString());

                //double hi = 200 + bs;       // Default base HI = 200
                double rl = hi - ls;

               // editHI.setText(String.format("%.2f", hi));
                editRL.setText(String.format("%.2f", rl));

                updateAverageRL();
            }
        };

        editHITxt.addTextChangedListener(watcher);
        editls.addTextChangedListener(watcher);

        layoutRows.addView(row);
    }

    private void updateStationNumbers() {
        int count = layoutRows.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = layoutRows.getChildAt(i);
            EditText editChangeStation = row.findViewById(R.id.editChangeStation);
            editChangeStation.setText(String.valueOf(i + 1));
        }
    }

    // Safe double parsing
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    // Calculate and display Average RL
    // ✅ Calculate average RL dynamically
    private void updateAverageRL() {
        int count = layoutRows.getChildCount();
        if (count == 0) return;

        double totalRL = 0;
        int validCount = 0;

        for (int i = 0; i < count; i++) {
            View row = layoutRows.getChildAt(i);
            EditText editRL = row.findViewById(R.id.edittextrl);
            double rl = parseDouble(editRL.getText().toString());
            if (rl > 0) {
                totalRL += rl;
                validCount++;
            }
        }

        double avgRL = validCount > 0 ? totalRL / validCount : 0;
        txtautocalculateav.setText(String.format("Average RL: %.2f", avgRL));
    }





    public void onBackPressed() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Exit App")
                .setMessage("Are you sure you want to exit?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    super.onBackPressed();  // allow exit
                })
                .setNegativeButton("No", null)
                .show();
    }

}
