package com.tatasteel.tsfwatershed.agridetail;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.tatasteel.tsfwatershed.Model.CropDetail;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Viewaddmemberdetialwithagridetilas;
import com.tatasteel.tsfwatershed.watersheduserform.SpinnerItem;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class Viewandupdateagridetail extends AppCompatActivity {
    private final List<View> rowViews = new ArrayList<>();
    LinearLayout layoutCropContainer;
    Button btnAddCrop;
    EditText etTotalNetIncome;
    List<View> cropRowList = new ArrayList<>();
    LinearLayout layoutLivestockContainer;
    Button btnAddLivestock;
    EditText etTotalNetIncomeStock;
    List<View> livestockRows = new ArrayList<>();
    private LinearLayout layoutAlliedContainer;
    private Button btnAddMoreallied;
    private EditText etTotalNetIncomeallied;
    private final List<View> alliedRows = new ArrayList<>();
    Spinner spAlliedSectorEnterpriseBusiness,spAlliedDailyWageLabor;
    private LinearLayout layoutBusinessContainer,layoutBusinessContainerviewalldata;
    private EditText etTotalNetIncomeBusiness;
    private List<View> businessRows = new ArrayList<>();
    private Button btnAddMoreBusiness;
    private LinearLayout layoutDailyWageContainer,totanetincomewage;
    private Button btnAddMoreDailyWage;
    private EditText etTotalNetIncomeDailyWage;
    private List<View> dailyWageRows = new ArrayList<>();
    EditText etOccupationAg, etDaysAg, etMembersAg, etAnnualIncomeAg;
    EditText etOccupationMicro, etDaysMicro, etMembersMicro, etAnnualIncomeMicro;
    EditText etOccupationWage, etDaysWage, etMembersWage, etAnnualIncomeWage;
    EditText etTotalFinalIncome;

    Spinner spAg, spMicro, spWage;
    TextView microlabeltext,dwglabel;

    Button btnclose,btnsubmit;
    DBHelper dbHelper;
    long panchayatId ;
    int projectId;
    String mobile_number;
    String name_of_beneficiary;
    Boolean flg7 = false, flg8 = false, flg9 = false, flg10 = false, flg11 = false, flg12 = false;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    String Setaction ;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viewandupdateagridetail);
        dbHelper = new DBHelper(this);
        //crop Session Layout
        String mobileNumber = getIntent().getStringExtra("mobile_number");
        String nameOfRespondent = getIntent().getStringExtra("name_of_respondent");
        Setaction = getIntent().getStringExtra("button_text");
            layoutCropContainer = findViewById(R.id.layoutCropContainer);
            btnAddCrop = findViewById(R.id.btnAddCrop);
            etTotalNetIncome = findViewById(R.id.etTotalNetIncome);
            btnAddCrop.setOnClickListener(v -> addCropRow());

        if (mobileNumber != null && nameOfRespondent !=null ) {
            fetchBaselineDetails(mobileNumber,nameOfRespondent);
            loadCrops(mobileNumber, name_of_beneficiary);
        }
        btnclose =findViewById(R.id.btnclose);
        btnclose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your logic here
                // Example: close dialog, finish activity, or show a Toast
                Intent intent =new Intent(getApplicationContext(), Viewaddmemberdetialwithagridetilas.class);
                startActivity(intent);
            }
        });
        btnsubmit = (Button)findViewById(R.id.btnsubmit);


        btnsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                saveCropPlanningRows(projectId, mobile_number, name_of_beneficiary);
            }
        });




    }

    private void loadCrops(String mobileNumber, String beneficiaryName) {
        List<CropDetail> crops = dbHelper.getCropsByProject(mobileNumber, beneficiaryName);
        // Clear old rows first if needed
        layoutCropContainer.removeAllViews();
        cropRowList.clear();

        if (crops != null && !crops.isEmpty()) {
            for (CropDetail crop : crops) {
                addCropRowUpdate(crop); // this inflates and fills row
            }

            updateTotalNetIncome();
        } else {
            Toast.makeText(this, "No crop records found", Toast.LENGTH_SHORT).show();
        }
    }





    private void showAlert(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this); // 'this' = Activity context
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setCancelable(false); // user must press OK
        builder.setPositiveButton("OK", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog alert = builder.create();
        alert.show();
    }


    private void fetchBaselineDetails(String mobileNumber,String name_of_beneficiarymember) {
        DBHelper dbHelper = new DBHelper(this);
        Cursor cursor = dbHelper.getBaselineByMobile(mobileNumber,name_of_beneficiarymember);
        if (cursor != null && cursor.moveToFirst()) {
            projectId = cursor.getInt(cursor.getColumnIndexOrThrow("projectId"));
            mobile_number = cursor.getString(cursor.getColumnIndexOrThrow("mobile_number"));
            name_of_beneficiary = cursor.getString(cursor.getColumnIndexOrThrow("name_of_beneficiary"));
        }
        if (cursor != null) {
            cursor.close();
        }
    }



    private void addCropRow() {
        View row = getLayoutInflater().inflate(R.layout.crop_row, null);
        // Find all required views
        EditText etArea = row.findViewById(R.id.etArea);
        EditText etProduction = row.findViewById(R.id.etProduction);
        EditText etProductivity = row.findViewById(R.id.etProductivity);
        EditText etMarketRate = row.findViewById(R.id.etMarketRate);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etCost = row.findViewById(R.id.etCost);
        EditText netincome = row.findViewById(R.id.netincome);
        Spinner spSeason = row.findViewById(R.id.spSeason);
        Spinner spCategory = row.findViewById(R.id.spCategory);
        Spinner spCrop = row.findViewById(R.id.spCrop);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);

        dbHelper = new DBHelper(this);
        // Fetch seasons from DB
        List<SpinnerItem> seasonList = dbHelper.getAllSeasons();
        // Set adapter
        ArrayAdapter<SpinnerItem> adapterSeason = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                seasonList
        );
        spSeason.setAdapter(adapterSeason);
        spSeason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SpinnerItem selectedSeason = (SpinnerItem) parent.getItemAtPosition(position);
                long spSeasonId = selectedSeason.getId();

                if (selectedSeason.getId() != 0) { // skip "--Select--"
                    List<SpinnerItem> categoryList = dbHelper.getCategoriesBySeason(spSeasonId);

                    // ✅ Always add default "--Select--"
                    categoryList.add(0, new SpinnerItem(0, "--Select--"));

                    ArrayAdapter<SpinnerItem> adapterCategory = new ArrayAdapter<>(
                            Viewandupdateagridetail.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            categoryList
                    );
                    spCategory.setAdapter(adapterCategory);
                    spCategory.setSelection(0); // default selected "--Select--"

                } else {
                    // Reset with only "--Select--"
                    List<SpinnerItem> defaultList = new ArrayList<>();
                    defaultList.add(new SpinnerItem(0, "--Select--"));

                    spCategory.setAdapter(new ArrayAdapter<>(
                            Viewandupdateagridetail.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            defaultList
                    ));
                    spCategory.setSelection(0);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SpinnerItem selectedCategory = (SpinnerItem) parent.getItemAtPosition(position);
                long spCategoryId = selectedCategory.getId();

                if (spCategoryId != 0) { // not "--Select--"
                    List<SpinnerItem> cropList = dbHelper.getCropsByCategory(spCategoryId);

                    // Add default "--Select--"
                    cropList.add(0, new SpinnerItem(0, "--Select--"));

                    ArrayAdapter<SpinnerItem> adapterCrop = new ArrayAdapter<>(
                            Viewandupdateagridetail.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            cropList
                    );
                    spCrop.setAdapter(adapterCrop);
                } else {
                    // Reset if "--Select--"
                    List<SpinnerItem> emptyList = new ArrayList<>();
                    emptyList.add(new SpinnerItem(0, "--Select--"));
                    spCrop.setAdapter(new ArrayAdapter<>(Viewandupdateagridetail.this,
                            android.R.layout.simple_spinner_dropdown_item, emptyList));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });



        // Define TextWatcher
        TextWatcher recalculateWatcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                calculateNetIncome(row);
                updateTotalNetIncome();
            }



            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        };

        // Attach listeners
        etArea.addTextChangedListener(recalculateWatcher);
        etProduction.addTextChangedListener(recalculateWatcher);
        etMarketRate.addTextChangedListener(recalculateWatcher);
        etCost.addTextChangedListener(recalculateWatcher);

        // Remove button
        btnRemove.setOnClickListener(v -> {
            layoutCropContainer.removeView(row);
            cropRowList.remove(row);
            updateTotalNetIncome();
        });

        // Finally, add row
        layoutCropContainer.addView(row);
        cropRowList.add(row);
    }

    private void addCropRowUpdate(CropDetail crop) {
        View row = getLayoutInflater().inflate(R.layout.crop_row, null);
        EditText etArea = row.findViewById(R.id.etArea);
        EditText etProduction = row.findViewById(R.id.etProduction);
        EditText etProductivity = row.findViewById(R.id.etProductivity);
        EditText etMarketRate = row.findViewById(R.id.etMarketRate);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etCost = row.findViewById(R.id.etCost);
        EditText netIncome = row.findViewById(R.id.netincome);
        Spinner spSeason = row.findViewById(R.id.spSeason);
        Spinner spCategory = row.findViewById(R.id.spCategory);
        Spinner spCrop = row.findViewById(R.id.spCrop);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);

        dbHelper = new DBHelper(this);

        /** 1️⃣ Season spinner */
        List<SpinnerItem> seasonList = dbHelper.getAllSeasons();
        ArrayAdapter<SpinnerItem> adapterSeason = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, seasonList);
        spSeason.setAdapter(adapterSeason);

        for (int i = 0; i < seasonList.size(); i++) {
            if (seasonList.get(i).getId() == crop.getSeasonId()) {
                spSeason.setSelection(i);
                break;
            }
        }

        /** 2️⃣ Category spinner – no dummy for update */
        List<SpinnerItem> categoryList = dbHelper.getCategoriesBySeason(crop.getSeasonId());
        ArrayAdapter<SpinnerItem> adapterCategory = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categoryList);
        spCategory.setAdapter(adapterCategory);

        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getId() == crop.getCategoryId()) {
                spCategory.setSelection(i);
                break;
            }
        }

        /** 3️⃣ Crop spinner – no dummy for update */
        List<SpinnerItem> cropList = dbHelper.getCropsByCategory(crop.getCategoryId());
        ArrayAdapter<SpinnerItem> adapterCrop = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cropList);
        spCrop.setAdapter(adapterCrop);

        for (int i = 0; i < cropList.size(); i++) {
            if (cropList.get(i).getId() == crop.getCropId()) {
                spCrop.setSelection(i);
                break;
            }
        }

        /** 4️⃣ Fill EditTexts */
        etArea.setText(String.valueOf(crop.getArea()));
        etProduction.setText(String.valueOf(crop.getProduction()));
        etProductivity.setText(String.valueOf(crop.getProductivity()));
        etMarketRate.setText(String.valueOf(crop.getMarketRate()));
        etTotalIncome.setText(String.valueOf(crop.getTotalIncome()));
        etCost.setText(String.valueOf(crop.getCost()));
        netIncome.setText(String.valueOf(crop.getNetIncome()));

        /** 5️⃣ TextWatcher for recalculation */
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                calculateNetIncome(row);
                updateTotalNetIncome();
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        };

        etArea.addTextChangedListener(watcher);
        etProduction.addTextChangedListener(watcher);
        etMarketRate.addTextChangedListener(watcher);
        etCost.addTextChangedListener(watcher);

        /** 6️⃣ Remove row button */
        btnRemove.setOnClickListener(v -> {
            layoutCropContainer.removeView(row);
            cropRowList.remove(row);
            updateTotalNetIncome();
        });

        layoutCropContainer.addView(row);
        cropRowList.add(row);
    }


    private void updateTotalNetIncome() {
        double totalNet = 0;
        for (View row : cropRowList) {
            EditText netincome = row.findViewById(R.id.netincome);
            try {
                totalNet += parseSafeDouble(netincome.getText().toString());
            } catch (Exception ignored) {}
        }

        etTotalNetIncome.setText(String.format(Locale.getDefault(), "%.2f", totalNet));
    }


    private void calculateNetIncome(View row) {
        // ❌ Don't inflate again -> use the existing row
        EditText etArea = row.findViewById(R.id.etArea);
        EditText etProduction = row.findViewById(R.id.etProduction);
        EditText etProductivity = row.findViewById(R.id.etProductivity);
        EditText etMarketRate = row.findViewById(R.id.etMarketRate);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etCost = row.findViewById(R.id.etCost);
        EditText etNetIncome = row.findViewById(R.id.netincome);

        // Get values safely
        double area = parseSafeDouble(etArea.getText().toString().trim());
        double production = parseSafeDouble(etProduction.getText().toString().trim());
        double rate = parseSafeDouble(etMarketRate.getText().toString().trim());
        double cost = parseSafeDouble(etCost.getText().toString().trim());

        // 1. Productivity = Production / Area
        if (area > 0 && production > 0) {
            double productivity = production / area;
            etProductivity.setText(String.format(Locale.getDefault(), "%.2f", productivity));
        } else {
            etProductivity.setText("0.00");
        }

        // 2. Total Income = Production * Market Rate
        double totalIncome = production * rate;
        etTotalIncome.setText(String.format(Locale.getDefault(), "%.2f", totalIncome));

        // 3. Net Income = Total Income - Cost
        double netIncome = totalIncome - cost;
        etNetIncome.setText(String.format(Locale.getDefault(), "%.2f", netIncome));
    }

    private double parseSafeDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }

    //save value
    private String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    private void saveCropPlanningRows(int projectId,
                                      String mobile_number,
                                      String name_of_beneficiary) {

        for (View row : cropRowList) {

            // 1️⃣ get id of existing row if any
            long existingId = row.getTag() != null ? (long) row.getTag() : -1;

            // 2️⃣ get all controls from this row
            EditText etArea = row.findViewById(R.id.etArea);
            EditText etProduction = row.findViewById(R.id.etProduction);
            EditText etProductivity = row.findViewById(R.id.etProductivity);
            EditText etMarketRate = row.findViewById(R.id.etMarketRate);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etCost = row.findViewById(R.id.etCost);
            EditText etNetIncome = row.findViewById(R.id.netincome);

            Spinner spSeason = row.findViewById(R.id.spSeason);
            Spinner spCategory = row.findViewById(R.id.spCategory);
            Spinner spCrop = row.findViewById(R.id.spCrop);

            // 3️⃣ get SpinnerItem values safely
            SpinnerItem seasonItem = (SpinnerItem) spSeason.getSelectedItem();
            SpinnerItem categoryItem = (SpinnerItem) spCategory.getSelectedItem();
            SpinnerItem cropItem = (SpinnerItem) spCrop.getSelectedItem();

            long seasonId = seasonItem.getId();
            long categoryId = categoryItem.getId();
            long cropId = cropItem.getId();

            // 4️⃣ get numeric values safely
            double area = parseSafeDouble(etArea.getText().toString());
            double production = parseSafeDouble(etProduction.getText().toString());
            double productivity = parseSafeDouble(etProductivity.getText().toString());
            double marketRate = parseSafeDouble(etMarketRate.getText().toString());
            double totalIncome = parseSafeDouble(etTotalIncome.getText().toString());
            double inputCost = parseSafeDouble(etCost.getText().toString());
            double netProfit = parseSafeDouble(etNetIncome.getText().toString());

            // 5️⃣ insert or update
            if (existingId > 0) {
                // update
                dbHelper.insertCropPlanning( seasonId, categoryId, cropId,
                        area, production, productivity, marketRate,
                        totalIncome, inputCost, netProfit,
                        projectId, mobile_number, name_of_beneficiary);
            } else {
                // insert new
                long newId = dbHelper.insertCropPlanning(
                        seasonId, categoryId, cropId,
                        area, production, productivity, marketRate,
                        totalIncome, inputCost, netProfit,
                        projectId, mobile_number, name_of_beneficiary);
                // store new id in row for next time
                row.setTag(newId);
            }
        }

        Toast.makeText(this, "Data saved", Toast.LENGTH_SHORT).show();
    }


}




