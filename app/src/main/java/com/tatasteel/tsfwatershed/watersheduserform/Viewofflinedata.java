package com.tatasteel.tsfwatershed.watersheduserform;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Viewofflinedata extends AppCompatActivity {
    EditText etDateSurvey, etNameRespondent, etMobile, etAltMobile;
    Spinner spProject, spUnit, spState, spYearBaseline, spDistrict, spBlock, spPanchayat, spVillage, spProjectType;
    ImageView ivRespondentPhoto;
    DBHelper dbHelper;

    Button btnChooseFile;

    LinearLayout familyContainer, landContainer;
    Button btnAddFamily, btnAddLand;
    EditText txtlandContainertotal;
    private boolean isFirstFamilyMemberAdded = false;
    private EditText firstFamilyMemberNameEditText;
    private boolean isFirstFamilyMembergroup = false;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viewofflinedata);
        dbHelper = new DBHelper(this);
        // Bind views
        // Bind views
        etDateSurvey = findViewById(R.id.edittext_date);
        etNameRespondent = findViewById(R.id.edittextnameofrespondent);
        etMobile = findViewById(R.id.edittextmobilenumber);
        etAltMobile = findViewById(R.id.edittextmobilenumberalertmobileno);
        ivRespondentPhoto = findViewById(R.id.respondentphoto);

        spProject = findViewById(R.id.spinner_project);
        spUnit = findViewById(R.id.spinner_unit);
        spState = findViewById(R.id.spinner_state);
        spYearBaseline = findViewById(R.id.year_baseline);
        spDistrict = findViewById(R.id.dstrict);
        spBlock = findViewById(R.id.block);
        spPanchayat = findViewById(R.id.punchayat);
        spVillage = findViewById(R.id.village);
        spProjectType = findViewById(R.id.projecttype);

        // Disable editing
        etDateSurvey.setEnabled(false);
        etNameRespondent.setEnabled(false);
        etMobile.setEnabled(false);
        etAltMobile.setEnabled(false);

        // Disable spinners (view-only)
        disableSpinner(spProject);
        disableSpinner(spUnit);
        disableSpinner(spState);
        disableSpinner(spYearBaseline);
        disableSpinner(spDistrict);
        disableSpinner(spBlock);
        disableSpinner(spPanchayat);
        disableSpinner(spVillage);
        disableSpinner(spProjectType);


        familyContainer = findViewById(R.id.familyContainer);
        btnAddFamily = findViewById(R.id.btnAddFamily);
        btnAddFamily.setOnClickListener(v -> addFamilyRow()


        );
        addFamilyRow(); // initial row
        //land container

        landContainer = findViewById(R.id.landContainer);
        btnAddLand = findViewById(R.id.btnAddLand);
        txtlandContainertotal = findViewById(R.id.txtlandContainertotal);
        btnAddLand.setOnClickListener(v -> addLandRow());
        addLandRow();



        // Load baseline data
        String mobileNumber = getIntent().getStringExtra("mobile_number");
        loadBaselineData(mobileNumber);
    }



    private void disableSpinner(Spinner spinner) {
        spinner.setEnabled(false);
        spinner.setClickable(false);
    }

    public static class SpinnerItem {
        private int id;
        private String name;

        public SpinnerItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() {
            return name; // show name in spinner
        }
    }


    private void loadBaselineData(String mobileNumber) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM baselines WHERE mobile_number = ?", new String[]{mobileNumber});

        if (cursor.moveToFirst()) {
            // Fill EditTexts
            etDateSurvey.setText(cursor.getString(cursor.getColumnIndexOrThrow("date_of_survey")));
            etNameRespondent.setText(cursor.getString(cursor.getColumnIndexOrThrow("name_of_respondent")));
            etMobile.setText(cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
            etAltMobile.setText(cursor.getString(cursor.getColumnIndexOrThrow("alternet_mobile_number")));

            // Load image
            byte[] photoBytes = cursor.getBlob(cursor.getColumnIndexOrThrow("upload_respondent_photo"));
            if (photoBytes != null && photoBytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.length);
                ivRespondentPhoto.setImageBitmap(bitmap);
            }

            // Load spinner data and set selection
            loadSpinnerData(spProject, "projects", cursor.getInt(cursor.getColumnIndexOrThrow("project_id")));
            loadSpinnerData(spUnit, "units", cursor.getInt(cursor.getColumnIndexOrThrow("unit_id")));
            loadSpinnerData(spState, "states", cursor.getInt(cursor.getColumnIndexOrThrow("state_id")));
            loadSpinnerData(spDistrict, "districts", cursor.getInt(cursor.getColumnIndexOrThrow("district_id")));
            loadSpinnerData(spBlock, "blocks", cursor.getInt(cursor.getColumnIndexOrThrow("block_id")));
            loadSpinnerData(spPanchayat, "panchayats", cursor.getInt(cursor.getColumnIndexOrThrow("panchayat_id")));
            loadSpinnerData(spVillage, "villages", cursor.getInt(cursor.getColumnIndexOrThrow("village_id")));
            loadSpinnerData(spProjectType, "project_types", cursor.getInt(cursor.getColumnIndexOrThrow("project_type_id")));
            loadSpinnerData(spYearBaseline, "financial_years", cursor.getInt(cursor.getColumnIndexOrThrow("financial_year_id")));
        }
        cursor.close();
        db.close();
    }

    private void loadSpinnerData(Spinner spinner, String tableName, int selectedId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<SpinnerItem> items = new ArrayList<>();
        Cursor cursor;

        // Handle tables with different column names
        switch (tableName) {
            case "states":
                cursor = db.rawQuery("SELECT stateid, statesname FROM states", null);
                break;
            case "districts":
                cursor = db.rawQuery("SELECT districtsid, districtname FROM districts", null);
                break;
            case "blocks":
                cursor = db.rawQuery("SELECT blockid, blockname FROM blocks", null);
                break;
            case "panchayats":
                cursor = db.rawQuery("SELECT panchayatsid, panchayatsname FROM panchayats", null);
                break;
            case "villages":
                cursor = db.rawQuery("SELECT villageid, villagename FROM villages", null);
                break;
            default:
                // tables with standard "id, name"
                cursor = db.rawQuery("SELECT id, name FROM " + tableName, null);
        }

        int selectedIndex = -1;
        if (cursor.moveToFirst()) {
            int i = 0;
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                items.add(new SpinnerItem(id, name));
                if (id == selectedId) {
                    selectedIndex = i;
                }
                i++;
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<SpinnerItem> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        if (selectedIndex >= 0) {
            spinner.setSelection(selectedIndex);
        }
    }



    private void addFamilyRow() {
        View row = getLayoutInflater().inflate(R.layout.family_row, null);
        EditText nameEdit = row.findViewById(R.id.editTextName); // You should give an id like this
        EditText ageEdit = row.findViewById(R.id.editTextAge);   // Add android:id to EditTexts
        Spinner gender = row.findViewById(R.id.spinnerGender);
        Spinner cat = row.findViewById(R.id.spinnerCategory);
        Spinner edu = row.findViewById(R.id.spinnerEducation);
        ImageButton deleteBtnaddmember = row.findViewById(R.id.btnDelete);
        // Setup spinners
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"--Select--", "Male", "Female"});
        gender.setAdapter(genderAdapter);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"--Select Category--", "SC", "ST", "OBC", "General"});
        cat.setAdapter(catAdapter);

        ArrayAdapter<String> eduAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"--Select Education--", "Illiterate","Primary", "Matric","Intermediate", "Graduate", "Post Graduate","Technical Degree"});
        edu.setAdapter(eduAdapter);

        if (!isFirstFamilyMemberAdded) {
            firstFamilyMemberNameEditText = nameEdit; // ✅ Save reference
            isFirstFamilyMemberAdded = true;
        }

        deleteBtnaddmember.setOnClickListener(v -> familyContainer.removeView(row));


        // Add row to the container
        familyContainer.addView(row);


    }

    private void addLandRow() {
        View row = getLayoutInflater().inflate(R.layout.land_row, null);
        // View references
        EditText editTextKhataNumber = row.findViewById(R.id.editTextKhataNumber);
        EditText totalAreaEditText = row.findViewById(R.id.editTextTotalArea);
        EditText irrigatedAreaEditText = row.findViewById(R.id.editTextIrrigatedArea);
        EditText nonIrrigatedAreaEditText = row.findViewById(R.id.editTextNonIrrigatedArea);
        Spinner spinnerWaterSources = row.findViewById(R.id.spinnerWaterSources);
        Spinner spinnerLandType = row.findViewById(R.id.spinnerlandtype);
        ImageButton deleteBtn = row.findViewById(R.id.btnDeleteLand);

        // ✳️ LAND TYPE - SINGLE SELECTION
        String[] landTypes = {
                "--Select Land Type--",
                "Agricultural Land",
                "Cultivable",
                "Wasteland",
                "Non-cultivable"
        };
        ArrayAdapter<String> landTypeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, landTypes
        );
        landTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLandType.setAdapter(landTypeAdapter);

        spinnerLandType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = landTypes[position];
                // Handle selected land type if needed
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ✳️ WATER SOURCE - MULTI-SELECTION
        String[] waterSources = {
                "Pond", "Canal", "Well", "Tub well", "River", "Borewell", "Lift irrigation", "None"
        };
        boolean[] selectedItems = new boolean[waterSources.length];
        ArrayList<String> selectedList = new ArrayList<>();

        ArrayAdapter<String> waterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, new String[]{"--Select Water Sources--"}
        );
        spinnerWaterSources.setAdapter(waterAdapter);

        spinnerWaterSources.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("--Select Water Sources--");

                builder.setMultiChoiceItems(waterSources, selectedItems, (dialog, which, isChecked) -> {
                    if (isChecked && !selectedList.contains(waterSources[which])) {
                        selectedList.add(waterSources[which]);
                    } else if (!isChecked) {
                        selectedList.remove(waterSources[which]);
                    }
                });

                builder.setPositiveButton("OK", (dialog, which) -> {
                    String selectedText = selectedList.isEmpty() ? "--Select Water Sources--"
                            : TextUtils.join(", ", selectedList);
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_spinner_item, new String[]{selectedText});
                    spinnerWaterSources.setAdapter(adapter);
                });

                builder.setNegativeButton("Cancel", null);
                builder.show();
            }
            return true; // Prevent default spinner
        });

        // ✳️ REAL-TIME CALCULATION: Non-Irrigated = Total - Irrigated
        TextWatcher areaWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double total = parseDouble(totalAreaEditText.getText().toString().trim());
                    double irrigated = parseDouble(irrigatedAreaEditText.getText().toString().trim());
                    double nonIrrigated = total - irrigated;
                    nonIrrigatedAreaEditText.setText(String.valueOf(Math.max(nonIrrigated, 0)));
                } catch (NumberFormatException e) {
                    nonIrrigatedAreaEditText.setText("");
                }

                // 👉 Update total land area every time this row's total area changes
                updateTotalLandArea();
            }
        };
        totalAreaEditText.addTextChangedListener(areaWatcher);
        irrigatedAreaEditText.addTextChangedListener(areaWatcher);

        // Delete button with recalc
        deleteBtn.setOnClickListener(v -> {
            landContainer.removeView(row);
            updateTotalLandArea(); // Recalculate total after deletion
        });

        landContainer.addView(row);
    }

    private void updateTotalLandArea() {
        double totalArea = 0.0;

        for (int i = 0; i < landContainer.getChildCount(); i++) {
            View row = landContainer.getChildAt(i);
            EditText totalAreaEditText = row.findViewById(R.id.editTextTotalArea);

            String val = totalAreaEditText.getText().toString().trim();
            if (!val.isEmpty()) {
                try {
                    totalArea += parseDouble(val);
                } catch (NumberFormatException ignored) {}
            }
        }

        String formattedTotal = String.format(Locale.US, "%.2f", totalArea);
        txtlandContainertotal.setText(formattedTotal);
    }

    private double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }


}
