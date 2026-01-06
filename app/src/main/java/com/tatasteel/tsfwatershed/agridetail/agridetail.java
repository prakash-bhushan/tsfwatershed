package com.tatasteel.tsfwatershed.agridetail;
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

public class agridetail extends AppCompatActivity {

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

   // long spCropId;
    private static final int KEY_CROP_ID = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agridetail);
        dbHelper = new DBHelper(this);
        //crop Session Layout
        String mobileNumber = getIntent().getStringExtra("mobile_number");
        String nameOfRespondent = getIntent().getStringExtra("name_of_respondent");
        Setaction = getIntent().getStringExtra("button_text");


        if (mobileNumber != null && nameOfRespondent !=null ) {
            fetchBaselineDetails(mobileNumber,nameOfRespondent);
        }
        layoutCropContainer = findViewById(R.id.layoutCropContainer);
        etTotalNetIncome = findViewById(R.id.etTotalNetIncome);
        layoutCropContainer = findViewById(R.id.layoutCropContainer);
        btnAddCrop = findViewById(R.id.btnAddCrop);
        etTotalNetIncome = findViewById(R.id.etTotalNetIncome);
        btnAddCrop.setOnClickListener(v -> addCropRow());
        //livestock Session Layout
        layoutLivestockContainer = findViewById(R.id.layoutLivestockContainer);
        btnAddLivestock = findViewById(R.id.btnAddLivestock);
        etTotalNetIncomeStock = findViewById(R.id.etTotalNetIncomeStock);
        btnAddLivestock.setOnClickListener(v -> addLivestockRow());

        //Allied Sector Session Layout

        layoutAlliedContainer = findViewById(R.id.layoutAlliedContainer);
        btnAddMoreallied = findViewById(R.id.btnAddMoreallied);
        etTotalNetIncomeallied = findViewById(R.id.etTotalNetIncomeallied);
        // Define the options
        String[] yesNoBothOptions = new String[]{"--Select--", "Yes", "No"};
        spAlliedSectorEnterpriseBusiness =findViewById(R.id.spAlliedSectorEnterpriseBusiness);

        //Business Sector Session Layout
        layoutBusinessContainer = findViewById(R.id.layoutBusinessContainer);
        layoutBusinessContainerviewalldata= findViewById(R.id.layoutBusinessContainerviewalldata);
        etTotalNetIncomeBusiness = findViewById(R.id.etTotalNetIncomeBusiness);
        microlabeltext= findViewById(R.id.microlabeltext);
        btnAddMoreBusiness = findViewById(R.id.btnAddMoreBusiness);
        btnAddMoreBusiness.setOnClickListener(v -> addBusinessRow());
        addBusinessRow(); //
        spAlliedDailyWageLabor =findViewById(R.id.spAlliedDailyWageLabor);
        ArrayAdapter<String> adapteralid = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, yesNoBothOptions);

        spAlliedSectorEnterpriseBusiness.setAdapter(adapteralid);
        spAlliedSectorEnterpriseBusiness.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = spAlliedSectorEnterpriseBusiness.getSelectedItem().toString();
                if (selected.equalsIgnoreCase("Yes")) {
                    layoutBusinessContainer.setVisibility(View.VISIBLE);
                    etTotalNetIncomeBusiness.setVisibility(View.VISIBLE);
                    btnAddMoreBusiness.setVisibility(View.VISIBLE);
                    layoutBusinessContainerviewalldata.setVisibility(View.VISIBLE);
                    microlabeltext.setVisibility(View.VISIBLE);
                    unFreezeMicroEnterprise();
                } else {
                    layoutBusinessContainer.setVisibility(View.GONE);
                    etTotalNetIncomeBusiness.setVisibility(View.GONE);
                    btnAddMoreBusiness.setVisibility(View.GONE);
                    layoutBusinessContainerviewalldata.setVisibility(View.GONE);
                    microlabeltext.setVisibility(View.GONE);
                    freezeMicroEnterprise();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                layoutBusinessContainer.setVisibility(View.GONE);
                etTotalNetIncomeBusiness.setVisibility(View.GONE);
                btnAddMoreBusiness.setVisibility(View.GONE);
                layoutBusinessContainerviewalldata.setVisibility(View.GONE);
                microlabeltext.setVisibility(View.GONE);
            }
        });
        spAlliedDailyWageLabor.setAdapter(adapteralid);
        layoutDailyWageContainer = findViewById(R.id.layoutDailyWageContainer);
        totanetincomewage = findViewById(R.id.totanetincomewage);
        btnAddMoreDailyWage = findViewById(R.id.btnAddMoreDailyWage);
        etTotalNetIncomeDailyWage = findViewById(R.id.etTotalNetIncomeDailyWage);
        dwglabel =findViewById(R.id.dwglabel);
        btnAddMoreDailyWage.setOnClickListener(v -> addDailyWageRow());
        addDailyWageRow();

        spAlliedDailyWageLabor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = spAlliedDailyWageLabor.getSelectedItem().toString();
                if (selected.equalsIgnoreCase("Yes")) {
                    layoutDailyWageContainer.setVisibility(View.VISIBLE);
                    totanetincomewage.setVisibility(View.VISIBLE);
                    btnAddMoreDailyWage.setVisibility(View.VISIBLE);
                    etTotalNetIncomeDailyWage.setVisibility(View.VISIBLE);
                    dwglabel.setVisibility(View.VISIBLE);
                    unFreezeMicroDailyWage();

                } else {

                    layoutDailyWageContainer.setVisibility(View.GONE);
                    totanetincomewage.setVisibility(View.GONE);
                    btnAddMoreDailyWage.setVisibility(View.GONE);
                    etTotalNetIncomeDailyWage.setVisibility(View.GONE);
                    dwglabel.setVisibility(View.GONE);
                    freezeMicroDailyWage();

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                layoutDailyWageContainer.setVisibility(View.GONE);
                totanetincomewage.setVisibility(View.GONE);
                btnAddMoreDailyWage.setVisibility(View.GONE);
                etTotalNetIncomeDailyWage.setVisibility(View.GONE);
                dwglabel.setVisibility(View.GONE);
            }
        });
        btnAddMoreallied.setOnClickListener(v -> addAlliedRow());
        addCropRow();
        addAlliedRow(); // Add one row initially
        addLivestockRow(); // Add one row initially
         // initial row

        etOccupationAg = findViewById(R.id.Occupationag);
        etDaysAg = findViewById(R.id.NoofDaysEngagementag);
        etMembersAg = findViewById(R.id.memberinvolvedag);
        etAnnualIncomeAg = findViewById(R.id.AnnualIncomeag);
        etOccupationMicro = findViewById(R.id.Occupationmicroenterprise);
        etDaysMicro = findViewById(R.id.NoofDaysEngagementmicroenterprise);
        etMembersMicro = findViewById(R.id.memberinvolvedmicroenterprise);
        etAnnualIncomeMicro = findViewById(R.id.AnnualIncomemicroenterprise);
        etOccupationWage = findViewById(R.id.Occupationwagelabor);
        etDaysWage = findViewById(R.id.NoofDaysEngagementwagelabor);
        etMembersWage = findViewById(R.id.memberinvolvedwagelabor);
        etAnnualIncomeWage = findViewById(R.id.AnnualIncomewagelabor);
        etTotalFinalIncome = findViewById(R.id.etTotalfinalincome);
        // Optional spinners if needed
        spAg = findViewById(R.id.spnencomesourcetype);
        spMicro = findViewById(R.id.spnencomesourcetypemicroenterprise);
        spWage = findViewById(R.id.spnencomesourcetypewagelabor);
        // Add TextWatchers
        AddtotaletAnnualIncomeAg(etTotalNetIncome,etTotalNetIncomeStock,etTotalNetIncomeallied,etAnnualIncomeAg);
        AddtotaletAnnualIncomeenterprice(etTotalNetIncomeBusiness);
        Totalicomewagelabor(etTotalNetIncomeDailyWage);
        Totalincomefinalfunction(etAnnualIncomeAg,etAnnualIncomeMicro,etAnnualIncomeWage);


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

                // Reset flags each time
                flg7 = flg8 = flg9 = flg10 = flg11 = flg12 = false;

                if (!validateCropPlanningRows()) return;
                flg7 = true;

                if (!validateLivestockRows()) return;
                flg8 = true;

                if (!validateAlliedSectorRows()) return;
                flg9 = true;

                if (!validateMicroEnterprisesRows()) return;
                flg10 = true;

                if (!validateDailyWageRows()) return;
                flg11 = true;

                if (!validateSourceOfIncomeRows()) return;
                flg12 = true;

                // Final check
                if (flg7 && flg8 && flg9 && flg10 && flg11 && flg12) {

                    Spinner spHasEnterprise = findViewById(R.id.spAlliedSectorEnterpriseBusiness);
                    String hasEnterprise = (spHasEnterprise.getSelectedItem() != null) ?
                            spHasEnterprise.getSelectedItem().toString().trim() : "No";

                    Spinner spHasDailyWage = findViewById(R.id.spAlliedDailyWageLabor);
                    String hasDailyWage = (spHasDailyWage.getSelectedItem() != null) ? spHasDailyWage.getSelectedItem().toString().trim() : "No";

                    // Save all data

                    saveCropPlanningRows(projectId, mobile_number, name_of_beneficiary);
                    saveLivestockData(projectId, mobile_number, name_of_beneficiary);
                    saveAlliedSectorData(projectId, mobile_number, name_of_beneficiary);

                    if ("Yes".equalsIgnoreCase(hasEnterprise)) {
                        saveMicroEnterprisesData(projectId, mobile_number, name_of_beneficiary);
                    }

                    if ("Yes".equalsIgnoreCase(hasDailyWage)) {
                        // THIS will now call correctly
                        saveDailyWageLaborsData(projectId, mobile_number, name_of_beneficiary);
                    }

                    saveSourceOfIncomeData(projectId, mobile_number, name_of_beneficiary);
                    showAlert("Success", "All data saved successfully!");
                    Intent intent = new Intent(getApplicationContext(), Viewaddmemberdetialwithagridetilas.class);
                    startActivity(intent);
                }
            }
        });




    }




    private void unFreezeMicroDailyWage() {
        etOccupationWage.setEnabled(true);
        etDaysWage.setEnabled(true);
        etMembersWage.setEnabled(true);
        spWage.setEnabled(true);
        // clear values if you want
        etOccupationWage.setText("");
        etDaysWage.setText("");
        etMembersWage.setText("");

    }

    private void freezeMicroDailyWage() {
        etOccupationWage.setText("0");
        etDaysWage.setText("0");
        etMembersWage.setText("0");

        etOccupationWage.setEnabled(false);
        etDaysWage.setEnabled(false);
        etMembersWage.setEnabled(false);
        // set spinner to None and disable
        ArrayAdapter adapter = (ArrayAdapter) spWage.getAdapter();
        int nonePos = adapter.getPosition("NONE");
        spWage.setSelection(nonePos);
        spWage.setEnabled(false);


    }

    private void unFreezeMicroEnterprise() {
        etDaysMicro.setEnabled(true);
        etMembersMicro.setEnabled(true);
        etAnnualIncomeMicro.setEnabled(true);
        spMicro.setEnabled(true);
        // clear values if you want
        etDaysMicro.setText("");
        etMembersMicro.setText("");
        etAnnualIncomeMicro.setText("");
    }

    private void freezeMicroEnterprise() {
        etDaysMicro.setText("0");
        etMembersMicro.setText("0");
        etAnnualIncomeMicro.setText("0");

        etDaysMicro.setEnabled(false);
        etMembersMicro.setEnabled(false);
        etAnnualIncomeMicro.setEnabled(false);

        // set spinner to None and disable
        ArrayAdapter adapter = (ArrayAdapter) spMicro.getAdapter();
        int nonePos = adapter.getPosition("NONE");
        spMicro.setSelection(nonePos);
        spMicro.setEnabled(false);

    }

    private boolean validateSourceOfIncomeRows() {
        // Agriculture Block
        Spinner spSourceTypeAgri = findViewById(R.id.spnencomesourcetype);
        EditText etNoOfDaysAgri = findViewById(R.id.NoofDaysEngagementag);
        EditText etMembersAgri = findViewById(R.id.memberinvolvedag);
        EditText etAnnualIncomeAgri = findViewById(R.id.AnnualIncomeag);

        // Micro Enterprise Block
        Spinner spSourceTypeMicro = findViewById(R.id.spnencomesourcetypemicroenterprise);
        EditText etNoOfDaysMicro = findViewById(R.id.NoofDaysEngagementmicroenterprise);
        EditText etMembersMicro = findViewById(R.id.memberinvolvedmicroenterprise);
        EditText etAnnualIncomeMicro = findViewById(R.id.AnnualIncomemicroenterprise);

        // Wage Labor Block
        Spinner spSourceTypeWage = findViewById(R.id.spnencomesourcetypewagelabor);
        EditText etNoOfDaysWage = findViewById(R.id.NoofDaysEngagementwagelabor);
        EditText etMembersWage = findViewById(R.id.memberinvolvedwagelabor);
        EditText etAnnualIncomeWage = findViewById(R.id.AnnualIncomewagelabor);

        // Validate Agriculture Block
       if(spSourceTypeAgri.getSelectedItemPosition()  != 0){
        if (spSourceTypeAgri.getSelectedItemPosition() == 0) {
            showAlert("Error !!", "Please select Agriculture Source Type");
            return false;
        }
        if (etNoOfDaysAgri.getText().toString().trim().isEmpty()) {
            showAlert("Error !!", "Please enter No of Days Engagement in Agriculture");
            return false;
        }
        if (etMembersAgri.getText().toString().trim().isEmpty()) {
            showAlert("Error !!", "Please enter Members involved in Agriculture");
            return false;
        }}
//        if (etAnnualIncomeAgri.getText().toString().trim().isEmpty()) {
//            showAlert("Error !!", "Please enter Annual Income from Agriculture");
//            return false;
//        }

        // Validate Micro Enterprise Block

        if(spSourceTypeMicro.getSelectedItemPosition() != 0) {
            if (spSourceTypeMicro.getSelectedItemPosition() == 0) {
                showAlert("Error !!", "Please select Micro Enterprise Source Type");
                return false;
            }
            if (etNoOfDaysMicro.getText().toString().trim().isEmpty()) {
                showAlert("Error !!", "Please enter No of Days Engagement in Micro Enterprise");
                return false;
            }
            if (etMembersMicro.getText().toString().trim().isEmpty()) {
                showAlert("Error !!", "Please enter Members involved in Micro Enterprise");
                return false;
            }
        }
//        if (etAnnualIncomeMicro.getText().toString().trim().isEmpty()) {
//            showAlert("Error !!", "Please enter Annual Income from Micro Enterprise");
//            return false;
//        }

        // Validate Wage Labor Block

        if(spSourceTypeWage.getSelectedItemPosition() != 0) {
            if (spSourceTypeWage.getSelectedItemPosition() == 0) {
                showAlert("Error !!", "Please select Wage Labor Source Type");
                return false;
            }
            if (etNoOfDaysWage.getText().toString().trim().isEmpty()) {
                showAlert("Error !!", "Please enter No of Days Engagement in Wage Labor");
                return false;
            }
            if (etMembersWage.getText().toString().trim().isEmpty()) {
                showAlert("Error !!", "Please enter Members involved in Wage Labor");
                return false;
            }
        }
//        if (etAnnualIncomeWage.getText().toString().trim().isEmpty()) {
//            showAlert("Error !!", "Please enter Annual Income from Wage Labor");
//            return false;
//        }

        return true; // ✅ All validations passed
    }


    private boolean validateDailyWageRows() {
        for (View row : dailyWageRows) {
            Spinner spHasDailyWage = findViewById(R.id.spAlliedDailyWageLabor);
            EditText etFamilyMembers = row.findViewById(R.id.etFamilyMembers);
            EditText etWorkingDays = row.findViewById(R.id.etWorkingDays);
            Spinner spSeasonal = row.findViewById(R.id.spSeason);
            EditText etDistance = row.findViewById(R.id.etDistance);
            EditText etWageRate = row.findViewById(R.id.etWageRate);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);

            // 1. Validate main spinner: Has Daily Wage Labor
            if (spHasDailyWage.getSelectedItemPosition() == 0) {
                showAlert("Error !!", "Please select if Household has Daily Wage Labour (Yes/No)");
               // spHasDailyWage.requestFocus();
                return false;
            }

            String hasDailyWage = spHasDailyWage.getSelectedItem().toString().trim();

            // 2. If "Yes", then validate all required fields
            if ("Yes".equalsIgnoreCase(hasDailyWage)) {
                // Family Members
                if (etFamilyMembers.getText().toString().trim().isEmpty()) {
                    etFamilyMembers.setError("Enter number of family members working");
                    etFamilyMembers.requestFocus();
                    return false;
                }

                // Working Days
                if (etWorkingDays.getText().toString().trim().isEmpty()) {
                    etWorkingDays.setError("Enter working days");
                    etWorkingDays.requestFocus();
                    return false;
                }

                // Seasonal/Year-round selection
                if (spSeasonal.getSelectedItemPosition() == 0) {
                    showAlert("Error !!", "Please select Seasonal / Year-round work");
                    return false;
                }

                // Distance
                if (etDistance.getText().toString().trim().isEmpty()) {
                    etDistance.setError("Enter distance from home");
                    etDistance.requestFocus();
                    return false;
                }

                // Wage Rate
                if (etWageRate.getText().toString().trim().isEmpty()) {
                    etWageRate.setError("Enter wage rate");
                    etWageRate.requestFocus();
                    return false;
                }

                // Net Income
                if (etNetIncome.getText().toString().trim().isEmpty()) {
                    etNetIncome.setError("Enter Net Income");
                    etNetIncome.requestFocus();
                    return false;
                }
            }
        }

        // ✅ If all rows are valid
        return true;
    }


    private boolean validateMicroEnterprisesRows() {
        for (View row : businessRows) {
            // 1. Get all UI references
            EditText etBusinessName = row.findViewById(R.id.etBusinessName);
            EditText etEntrepreneurName = row.findViewById(R.id.etEntrepreneurName);
            EditText etPersonsEmployed = row.findViewById(R.id.etPersonsEmployed);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etAnnualExpenditure = row.findViewById(R.id.etAnnualExpenditure);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            Spinner spRegistrationStatus = row.findViewById(R.id.spRegistrationStatus);
            Spinner spHasEnterprise = findViewById(R.id.spAlliedSectorEnterpriseBusiness);

            // 2. Validate "Has Enterprise" dropdown
            if (spHasEnterprise.getSelectedItemPosition() == 0) {
                showAlert("Error !!", "Please select if Household has an Enterprise (Yes/No)");
                spHasEnterprise.requestFocus();
                return false;
            }

            String hasEnterprise = spHasEnterprise.getSelectedItem().toString().trim();

            if ("Yes".equalsIgnoreCase(hasEnterprise)) {

            // 3. Validate Business Name
            if (etBusinessName.getText().toString().trim().isEmpty()) {
                etBusinessName.setError("Enter Business Name");
                etBusinessName.requestFocus();
                return false;
            }

            // 4. Validate Entrepreneur Name
            if (etEntrepreneurName.getText().toString().trim().isEmpty()) {
                etEntrepreneurName.setError("Enter Entrepreneur Name");
                etEntrepreneurName.requestFocus();
                return false;
            }

            // 5. Validate Registration Status
            if (spRegistrationStatus.getSelectedItemPosition() == 0) {
                showAlert("Error !!", "Please select Registration Status");
                spRegistrationStatus.requestFocus();
                return false;
            }

            // 6. Validate Persons Employed
            if (etPersonsEmployed.getText().toString().trim().isEmpty()) {
                etPersonsEmployed.setError("Enter number of persons employed");
                etPersonsEmployed.requestFocus();
                return false;
            }

            // 7. Validate Total Income
            if (etTotalIncome.getText().toString().trim().isEmpty()) {
                etTotalIncome.setError("Enter Total Income");
                etTotalIncome.requestFocus();
                return false;
            }

            // 8. Validate Annual Expenditure
            if (etAnnualExpenditure.getText().toString().trim().isEmpty()) {
                etAnnualExpenditure.setError("Enter Annual Expenditure");
                etAnnualExpenditure.requestFocus();
                return false;
            }

            // 9. Validate Net Income
            if (etNetIncome.getText().toString().trim().isEmpty()) {
                etNetIncome.setError("Enter Net Income");
                etNetIncome.requestFocus();
                return false;
            }
        }
    }

        // ✅ If all rows are valid
        return true;
    }

    private boolean validateAlliedSectorRows() {
        for (View row : alliedRows) {
            Spinner spAlliedSector = row.findViewById(R.id.spAlliedSector);
            EditText etAnnualProduction = row.findViewById(R.id.etAnnualProduction);
            EditText etUnit = row.findViewById(R.id.etUnit);
            EditText etMarketRate = row.findViewById(R.id.etMarketRate);
            EditText etExpenditure = row.findViewById(R.id.etExpenditure);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            if (spAlliedSector.getSelectedItemPosition() != 0) {
                // 🔹 Validate Spinner
                if (spAlliedSector.getSelectedItemPosition() == 0) {
                    showAlert("Error !!", "Please select Allied Sector");
                    return false;
                }

                // 🔹 Validate Annual Production
                if (etAnnualProduction.getText().toString().trim().isEmpty()) {
                    etAnnualProduction.setError("Enter Annual Production");
                    etAnnualProduction.requestFocus();
                    return false;
                }

                // 🔹 Validate Unit
                if (etUnit.getText().toString().trim().isEmpty()) {
                    etUnit.setError("Enter Unit");
                    etUnit.requestFocus();
                    return false;
                }

                // 🔹 Validate Market Rate
                if (etMarketRate.getText().toString().trim().isEmpty()) {
                    etMarketRate.setError("Enter Market Rate");
                    etMarketRate.requestFocus();
                    return false;
                }

                // 🔹 Validate Expenditure
                if (etExpenditure.getText().toString().trim().isEmpty()) {
                    etExpenditure.setError("Enter Expenditure");
                    etExpenditure.requestFocus();
                    return false;
                }

                // 🔹 Validate Total Income
                if (etTotalIncome.getText().toString().trim().isEmpty()) {
                    etTotalIncome.setError("Enter Total Income");
                    etTotalIncome.requestFocus();
                    return false;
                }

                // 🔹 Validate Net Income
                if (etNetIncome.getText().toString().trim().isEmpty()) {
                    etNetIncome.setError("Enter Net Income");
                    etNetIncome.requestFocus();
                    return false;
                }
            }
        }

        // ✅ If all rows are valid
        return true;
    }


    private boolean validateLivestockRows() {
        String createdAt = getCurrentTimestamp();
        String updatedAt = createdAt;

        for (View row : livestockRows) {  // assuming you have a List<View> livestockRows

            Spinner spLivestockName = row.findViewById(R.id.spLivestockName);
            EditText etNumber = row.findViewById(R.id.etNumber);
            EditText etPurpose = row.findViewById(R.id.etPurpose);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etCost = row.findViewById(R.id.etCost);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);

            // 🟢 Check Spinner selection
            String name = spLivestockName.getSelectedItem().toString();
            if(spLivestockName.getSelectedItemPosition()  != 0) {

            if (spLivestockName.getSelectedItemPosition()  == 0) {
                showAlert("Error !!", "Please select Livestock Name");
                return false;
            }


            // 🟢 Check Number
            String numberStr = etNumber.getText().toString().trim();
            if (numberStr.isEmpty()) {
                etNumber.setError("Enter number of livestock");
                etNumber.requestFocus();
                return false;
            }

            // 🟢 Check Purpose
            String purpose = etPurpose.getText().toString().trim();
            if (purpose.isEmpty()) {
                etPurpose.setError("Enter purpose");
                etPurpose.requestFocus();
                return false;
            }

            // 🟢 Check Total Income
            String totalIncomeStr = etTotalIncome.getText().toString().trim();
            if (totalIncomeStr.isEmpty()) {
                etTotalIncome.setError("Enter Total Income");
                etTotalIncome.requestFocus();
                return false;
            }

            // 🟢 Check Cost
            String costStr = etCost.getText().toString().trim();
            if (costStr.isEmpty()) {
                etCost.setError("Enter Cost");
                etCost.requestFocus();
                return false;
            }

            // 🟢 Check Net Income
            String netIncomeStr = etNetIncome.getText().toString().trim();
            if (netIncomeStr.isEmpty()) {
                etNetIncome.setError("Enter Net Income");
                etNetIncome.requestFocus();
                return false;
            }
        }}

        return true; // ✅ All rows are valid
    }


    private boolean validateCropPlanningRows() {
        for (View row : cropRowList) {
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

            if(spSeason.getSelectedItemPosition() != 0){
            try {
                // Validate spinner selection


                if (spSeason.getSelectedItemPosition() == 0 ||
                        spCategory.getSelectedItemPosition() == 0 ||
                        spCrop.getSelectedItemPosition() == 0) {
                    showAlert("Error !!", "Please select Season, Category, and Crop type values");
                    return false;
                }

                // Validate EditText fields
                if (etArea.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Area field cannot be empty");
                    return false;
                }
                if (etProduction.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Production field cannot be empty");
                    return false;
                }
                if (etProductivity.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Productivity field cannot be empty");
                    return false;
                }
                if (etMarketRate.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Market Rate field cannot be empty");
                    return false;
                }
                if (etTotalIncome.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Total Income field cannot be empty");
                    return false;
                }
                if (etCost.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Cost field cannot be empty");
                    return false;
                }
                if (etNetIncome.getText().toString().trim().isEmpty()) {
                    showAlert("Error !!", "Net Income field cannot be empty");
                    return false;
                }



            } catch (Exception e) {
                Log.e("CropSave", "Invalid data in row: " + e.getMessage());
                showAlert("Error !!", "Invalid input data");
                return false;
            }
        }}

        return true; // ✅ All rows are valid
    }

    // Reusable alert function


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
                            agridetail.this,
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
                            agridetail.this,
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
                            agridetail.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            cropList
                    );
                    spCrop.setAdapter(adapterCrop);
                } else {
                    // Reset if "--Select--"
                    List<SpinnerItem> emptyList = new ArrayList<>();
                    emptyList.add(new SpinnerItem(0, "--Select--"));
                    spCrop.setAdapter(new ArrayAdapter<>(agridetail.this,
                            android.R.layout.simple_spinner_dropdown_item, emptyList));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


//        spCrop.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//                    @Override
//                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                        SpinnerItem selectedCrop = (SpinnerItem) parent.getItemAtPosition(position);
//                         spCropId = selectedCrop.getId();
//
//
//                    }
//
//                    @Override
//                    public void onNothingSelected(AdapterView<?> parent) {}
//                });

        spCrop.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SpinnerItem selectedCrop = (SpinnerItem) parent.getItemAtPosition(position);

               // row.setTag(KEY_CROP_ID, selectedCrop.getId());   // ⭐ Correct — save individual crop ID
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

    private void Totalincomefinalfunction(EditText etAnnualIncomeAg, EditText etAnnualIncomeMicro, EditText etAnnualIncomeWage) {

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                Totalcalculation(etAnnualIncomeAg,etAnnualIncomeMicro,etAnnualIncomeWage);
            }
        };

        etAnnualIncomeAg.addTextChangedListener(watcher);
        etAnnualIncomeMicro.addTextChangedListener(watcher);
        etAnnualIncomeWage.addTextChangedListener(watcher);
    }

    private void Totalcalculation(EditText etAnnualIncomeAg, EditText etAnnualIncomeMicro, EditText etAnnualIncomeWage) {
        double Totalagincome = parseSafeDouble(etAnnualIncomeAg.getText().toString());
        double totallivestock = parseSafeDouble(etAnnualIncomeMicro.getText().toString());
        double totalwage = parseSafeDouble(etAnnualIncomeWage.getText().toString());
        double total = Totalagincome + totallivestock + totalwage;
        etTotalFinalIncome.setText(String.format(Locale.getDefault(), "%.2f", total));
    }

    private void addDailyWageRow() {
        View row = getLayoutInflater().inflate(R.layout.daily_wage_row, null);

        EditText etFamilyMembers = row.findViewById(R.id.etFamilyMembers);
        EditText etWorkingDays = row.findViewById(R.id.etWorkingDays);
        Spinner spSeason = row.findViewById(R.id.spSeason);
        EditText etDistance = row.findViewById(R.id.etDistance);
        EditText etWageRate = row.findViewById(R.id.etWageRate);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);

        // Spinner data
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"--Select--", "Seasonal", "Throughout Year"}
        );
        spSeason.setAdapter(adapter);

        // Watchers to calculate Net Income when inputs change
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calculateNetIncomeDailyWage(row);
                updateTotalNetIncomeDailyWage();
            }
        };

        etFamilyMembers.addTextChangedListener(watcher);
        etWorkingDays.addTextChangedListener(watcher);
        etWageRate.addTextChangedListener(watcher);

        btnRemove.setOnClickListener(v -> {
            layoutDailyWageContainer.removeView(row);
            dailyWageRows.remove(row);
            updateTotalNetIncomeDailyWage();
        });

        layoutDailyWageContainer.addView(row);
        dailyWageRows.add(row);
    }

    private void calculateNetIncomeDailyWage(View row) {
        EditText etFamilyMembers = row.findViewById(R.id.etFamilyMembers);
        EditText etWorkingDays = row.findViewById(R.id.etWorkingDays);
        EditText etWageRate = row.findViewById(R.id.etWageRate);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);

        try {
            int family = Integer.parseInt(etFamilyMembers.getText().toString());
            int days = Integer.parseInt(etWorkingDays.getText().toString());
            double rate = parseSafeDouble(etWageRate.getText().toString());

            double net = family * days * rate;
            etNetIncome.setText(String.format(Locale.getDefault(), "%.2f", net));
        } catch (Exception e) {
            etNetIncome.setText("0.00");
        }
    }

    private void updateTotalNetIncomeDailyWage() {
        double totalIncome = 0.0;
        int totalMembers = 0;
        int totalWorkingDays = 0;

        for (View row : dailyWageRows) {
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            EditText etFamilyMembers = row.findViewById(R.id.etFamilyMembers);
            EditText etWorkingDays = row.findViewById(R.id.etWorkingDays);

            // Sum net income
            try {
                totalIncome += parseSafeDouble(etNetIncome.getText().toString());
            } catch (Exception ignored) {}

            // Sum members involved
            try {
                totalMembers += Integer.parseInt(etFamilyMembers.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            // Sum working days
            try {
                totalWorkingDays += Integer.parseInt(etWorkingDays.getText().toString().trim());
            } catch (NumberFormatException ignored) {}
        }

        // Set to respective EditTexts
        if (etTotalNetIncomeDailyWage != null)
            etTotalNetIncomeDailyWage.setText(String.format(Locale.getDefault(), "%.2f", totalIncome));


        if (etMembersWage != null)
            etMembersWage.setText(String.valueOf(totalMembers));


        if (etDaysWage != null)
            etDaysWage.setText(String.valueOf(totalWorkingDays));
    }


    private void Totalicomewagelabor(EditText etTotalNetIncomeDailyWage) {

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                Annualincomepricecalculation(etTotalNetIncomeDailyWage);
            }

            private void Annualincomepricecalculation(EditText etTotalNetIncomeDailyWage) {
                EditText etTotanetwage = findViewById(R.id.etTotalNetIncomeDailyWage); // ID from your layout

                if (etTotanetwage == null) return;
                double WageIncome = parseSafeDouble(etTotalNetIncomeDailyWage.getText().toString().trim());

                etAnnualIncomeWage.setText(String.format(Locale.getDefault(), "%.2f", WageIncome));
            }
        };

        etTotalNetIncomeDailyWage.addTextChangedListener(watcher);
    }


    private void AddtotaletAnnualIncomeenterprice(EditText etTotalNetIncomeBusiness) {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                AnnualIncomeenterpricecalculation(etTotalNetIncomeBusiness);
            }

            private void AnnualIncomeenterpricecalculation(EditText etTotalNetIncomeBusiness) {
                EditText etAnnualIncomeMicro = findViewById(R.id.AnnualIncomemicroenterprise); // ID from your layout

                if (etAnnualIncomeMicro == null) return;
                double businessIncome = parseSafeDouble(etTotalNetIncomeBusiness.getText().toString().trim());

                etAnnualIncomeMicro.setText(String.format(Locale.getDefault(), "%.2f", businessIncome));
            }
        };

        etTotalNetIncomeBusiness.addTextChangedListener(watcher);
        // etAnnualIncomeMicro.addTextChangedListener(watcher);
    }


    private void addAlliedRow() {
        View row = getLayoutInflater().inflate(R.layout.allied_sector_row, null);

        Spinner spAlliedSector = row.findViewById(R.id.spAlliedSector);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etExpenditure = row.findViewById(R.id.etExpenditure);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);
        EditText etAnnualProduction = row.findViewById(R.id.etAnnualProduction);
        EditText etMarketRate = row.findViewById(R.id.etMarketRate);

        // Populate Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"--Select--",
                        "Horticulture",
                        "Dairy",
                        "Fishery",
                        "Mushroom",
                        "Sericulture",
                        "NTFP",
                        "Floriculture",
                        "Apiculture"
                });

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAlliedSector.setAdapter(adapter);

        // Auto-calculate net income
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                calculateAlliedIncome(row);
                updateTotalNetIncomeAllie();
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        };

        etAnnualProduction.addTextChangedListener(watcher);
        etMarketRate.addTextChangedListener(watcher);
        etExpenditure.addTextChangedListener(watcher);
        // Remove row logic
        btnRemove.setOnClickListener(v -> {
//            layoutAlliedContainer.removeView(row);
//            alliedRows.remove(row);
//            updateTotalNetIncomeAllie();
            layoutAlliedContainer.removeView(row);
            alliedRows.remove(row);
            updateTotalNetIncomeAllie();
        });

        layoutAlliedContainer.addView(row);
        alliedRows.add(row);
    }

    private void calculateAlliedIncome(View row) {
        EditText etAnnualProduction = row.findViewById(R.id.etAnnualProduction);
        EditText etMarketRate = row.findViewById(R.id.etMarketRate);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etExpenditure = row.findViewById(R.id.etExpenditure);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);

        try {
            double production = parseSafeDouble(etAnnualProduction.getText().toString().trim());
            double rate = parseSafeDouble(etMarketRate.getText().toString().trim());
            double totalIncome = production * rate;
            etTotalIncome.setText(String.format(Locale.getDefault(), "%.2f", totalIncome));

            double expenditure = parseSafeDouble(etExpenditure.getText().toString().trim());
            double netIncome = totalIncome - expenditure;
            etNetIncome.setText(String.format(Locale.getDefault(), "%.2f", netIncome));
        } catch (Exception e) {
            etTotalIncome.setText("0.00");
            etNetIncome.setText("0.00");
        }
    }


    private void updateTotalNetIncomeAllie() {
        double totalNet = 0;
        for (View row : alliedRows) {
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            try {
                totalNet += parseSafeDouble(etNetIncome.getText().toString());
            } catch (Exception ignored) {}
        }
        EditText etTotalNetIncomeAllied = findViewById(R.id.etTotalNetIncomeallied);
        etTotalNetIncomeAllied.setText(String.format(Locale.getDefault(), "%.2f", totalNet));
    }
    private void addBusinessRow() {
        View row = getLayoutInflater().inflate(R.layout.micro_enterprise_row, null);
        EditText etPersonsEmployed = row.findViewById(R.id.etPersonsEmployed);
        EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
        EditText etAnnualExpenditure = row.findViewById(R.id.etAnnualExpenditure);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);
        Spinner spRegistrationStatus = row.findViewById(R.id.spRegistrationStatus);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);
        // Spinner Adapter
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"--Select--", "Yes", "No"});
        spRegistrationStatus.setAdapter(statusAdapter);


        TextWatcher watcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                calculateNetIncometotal(row);
                updateTotalEmployees();
            }

            private void calculateNetIncometotal(View row) {
                EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
                EditText etAnnualExpenditure = row.findViewById(R.id.etAnnualExpenditure);
                EditText etNetIncome = row.findViewById(R.id.etNetIncome);

                try {
                    double income = parseSafeDouble(etTotalIncome.getText().toString().trim());
                    double expenditure = parseSafeDouble(etAnnualExpenditure.getText().toString().trim());
                    double net = income - expenditure;
                    etNetIncome.setText(String.format(Locale.getDefault(), "%.2f", net));
                } catch (Exception e) {
                    etNetIncome.setText("0.00");
                }
            }
            private void updateTotalNetIncomeBusiness() {
                double total = 0.0;
                for (View row : businessRows) {
                    EditText etNetIncome = row.findViewById(R.id.etNetIncome);
                    if (etNetIncome != null) {
                        total += parseSafeDouble(etNetIncome.getText().toString().trim());
                    }
                }

                if (etTotalNetIncomeBusiness != null) {
                    etTotalNetIncomeBusiness.setText(String.format(Locale.getDefault(), "%.2f", total));

                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        };

        etTotalIncome.addTextChangedListener(watcher);
        etAnnualExpenditure.addTextChangedListener(watcher);
        etPersonsEmployed.addTextChangedListener(watcher); // Include for employee count

        // Remove row button
        btnRemove.setOnClickListener(v -> {
            layoutBusinessContainer.removeView(row);
            businessRows.remove(row);
            updateTotalNetIncomeBusiness();
            updateTotalEmployees();
        });

        layoutBusinessContainer.addView(row);
        businessRows.add(row);
    }

    private void updateTotalEmployees() {
        int totalEmployees = 0;
        for (View row : businessRows) {
            EditText etPersonsEmployed = row.findViewById(R.id.etPersonsEmployed);
            if (etPersonsEmployed != null) {
                String val = etPersonsEmployed.getText().toString().trim();
                if (!val.isEmpty()) {
                    try {
                        totalEmployees += Integer.parseInt(val);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        if (etMembersMicro != null) {
            etMembersMicro.setText(String.valueOf(totalEmployees));
        }

        updateTotalNetIncomeBusiness();

    }


    private void updateTotalNetIncomeBusiness() {
        double total = 0.0;
        for (View row : businessRows) {
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            if (etNetIncome != null) {
                total += parseSafeDouble(etNetIncome.getText().toString().trim());
            }
        }

        if (etTotalNetIncomeBusiness != null) {
            etTotalNetIncomeBusiness.setText(String.format(Locale.getDefault(), "%.2f", total));

        }
    }


    private void addLivestockRow() {
        View row = getLayoutInflater().inflate(R.layout.livestock_row, null);
        Spinner spName = row.findViewById(R.id.spLivestockName);
        EditText etIncome = row.findViewById(R.id.etTotalIncome);
        EditText etCost = row.findViewById(R.id.etCost);
        EditText etNetIncome = row.findViewById(R.id.etNetIncome);
        ImageButton btnRemove = row.findViewById(R.id.btnRemove);

        // Populate livestock names
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"--Select--", "Cow", "Buffalo", "Goat","Poultry","Pig", "Sheep", });
        spName.setAdapter(adapter);

        TextWatcher calcWatcher = new TextWatcher() {
            public void afterTextChanged(Editable s) {
                calculateNetIncomestock(row);
                updateTotalNetIncomestock();
            }

            private void calculateNetIncomestock(View row) {
                EditText etIncome = row.findViewById(R.id.etTotalIncome);
                EditText etCost = row.findViewById(R.id.etCost);
                EditText etNetIncome = row.findViewById(R.id.etNetIncome);

                try {
                    double income = parseSafeDouble(etIncome.getText().toString());
                    double cost = parseSafeDouble(etCost.getText().toString());
                    double net = income - cost;
                    etNetIncome.setText(String.format(Locale.getDefault(), "%.2f", net));
                } catch (Exception e) {
                    etNetIncome.setText("0.00");
                }
            }

            private void updateTotalNetIncomestock() {
                double totalNet = 0;
                for (View row : livestockRows) {
                    EditText etNetIncome = row.findViewById(R.id.etNetIncome); // use NetIncome field in row
                    String val = etNetIncome.getText().toString().trim();
                    if (!val.isEmpty()) {
                        try {
                            totalNet += parseSafeDouble(val);
                        } catch (NumberFormatException ignored) {}
                    }
                }

                // Display the final total in your summary EditText or TextView (not inside row!)
                EditText etTotalNetIncomeStock = findViewById(R.id.etTotalNetIncomeStock);
                etTotalNetIncomeStock.setText(String.format(Locale.getDefault(), "%.2f", totalNet));
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        };

        etIncome.addTextChangedListener(calcWatcher);
        etCost.addTextChangedListener(calcWatcher);

        btnRemove.setOnClickListener(v -> {
            layoutLivestockContainer.removeView(row);
            livestockRows.remove(row);
            updateTotalNetIncome();
        });

        layoutLivestockContainer.addView(row);
        livestockRows.add(row);
    }


    private double parseSafeDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }




    //save value

    private void saveSourceOfIncomeData(int projectId,String mobile_number,String name_of_beneficiary) {
        // Agriculture Block
        Spinner spSourceTypeAgri = findViewById(R.id.spnencomesourcetype);
        EditText etNoOfDaysAgri = findViewById(R.id.NoofDaysEngagementag);
        EditText etMembersAgri = findViewById(R.id.memberinvolvedag);
        EditText etAnnualIncomeAgri = findViewById(R.id.AnnualIncomeag);
        // Micro Enterprise Block
        Spinner spSourceTypeMicro = findViewById(R.id.spnencomesourcetypemicroenterprise);
        EditText etNoOfDaysMicro = findViewById(R.id.NoofDaysEngagementmicroenterprise);
        EditText etMembersMicro = findViewById(R.id.memberinvolvedmicroenterprise);
        EditText etAnnualIncomeMicro = findViewById(R.id.AnnualIncomemicroenterprise);

        // Wage Labor Block
        Spinner spSourceTypeWage = findViewById(R.id.spnencomesourcetypewagelabor);
        EditText etNoOfDaysWage = findViewById(R.id.NoofDaysEngagementwagelabor);
        EditText etMembersWage = findViewById(R.id.memberinvolvedwagelabor);
        EditText etAnnualIncomeWage = findViewById(R.id.AnnualIncomewagelabor);

        double totalIncome = 0.0;

        // ---- Save Agriculture ----
        try {
            String sourceType = spSourceTypeAgri.getSelectedItem().toString();
            int days = Integer.parseInt(etNoOfDaysAgri.getText().toString().trim());
            int members = Integer.parseInt(etMembersAgri.getText().toString().trim());
            double income = parseSafeDouble(etAnnualIncomeAgri.getText().toString().trim());
if(sourceType != "--Select--") {
    dbHelper.insertSourceOfIncome("Agriculture and Allied", sourceType, days, members, income, projectId, mobile_number, name_of_beneficiary);
}
            totalIncome += income;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ---- Save Micro Enterprise ----
        try {
            String sourceType = spSourceTypeMicro.getSelectedItem().toString();
            int days = Integer.parseInt(etNoOfDaysMicro.getText().toString().trim());
            int members = Integer.parseInt(etMembersMicro.getText().toString().trim());
            double income = parseSafeDouble(etAnnualIncomeMicro.getText().toString().trim());

            if(sourceType != "--Select--") {
                dbHelper.insertSourceOfIncome("Micro Enterprise", sourceType, days, members, income, projectId, mobile_number, name_of_beneficiary);
            }
            totalIncome += income;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ---- Save Wage Labor ----
        try {
            String sourceType = spSourceTypeWage.getSelectedItem().toString();
            int days = Integer.parseInt(etNoOfDaysWage.getText().toString().trim());
            int members = Integer.parseInt(etMembersWage.getText().toString().trim());
            double income = parseSafeDouble(etAnnualIncomeWage.getText().toString().trim());
            if(sourceType != "--Select--") {
                dbHelper.insertSourceOfIncome("Wage Labor", sourceType, days, members, income, projectId, mobile_number, name_of_beneficiary);
            }
            totalIncome += income;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ---- Update Total Income Field ----
        EditText etTotalFinalIncome = findViewById(R.id.etTotalfinalincome);
        etTotalFinalIncome.setText(String.format(Locale.getDefault(), "%.2f", totalIncome));

       // Toast.makeText(this, "Source of Income saved successfully", Toast.LENGTH_SHORT).show();
    }
    private void saveDailyWageLaborsData(int projectId, String mobile_number, String name_of_beneficiary) {
        for (View row : dailyWageRows) {
            String spHasDailyWage = "Yes";
            EditText etFamilyMembers = row.findViewById(R.id.etFamilyMembers);
            EditText etWorkingDays = row.findViewById(R.id.etWorkingDays);
            Spinner etSeasonal = row.findViewById(R.id.spSeason);
            EditText etDistance = row.findViewById(R.id.etDistance);
            EditText etWageRate = row.findViewById(R.id.etWageRate);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);

            if (spHasDailyWage == null) {
                Log.e("saveDailyWage", "Missing spinner in row, skipping...");
                continue;
            }

            // ✅ get the actual selected string


            // Parse family members only if "Yes"
            Integer familyMembers = null;
            if ("Yes".equalsIgnoreCase(spHasDailyWage)) {
                try {
                    String famStr = etFamilyMembers.getText().toString().trim();
                    if (!famStr.isEmpty()) familyMembers = Integer.parseInt(famStr);
                } catch (NumberFormatException ignored) {}
            }

            // Optional fields
            Integer workingDays = null;
            try {
                String workStr = etWorkingDays.getText().toString().trim();
                if (!workStr.isEmpty()) workingDays = Integer.parseInt(workStr);
            } catch (NumberFormatException ignored) {}

            String seasonalOrYearRound = etSeasonal.getSelectedItem() != null ?
                    etSeasonal.getSelectedItem().toString().trim() : null;
            if (seasonalOrYearRound != null && seasonalOrYearRound.isEmpty()) seasonalOrYearRound = null;

            Double distanceFromHomeKm = null, wageRate = null, netIncome = null;
            try {
                String distStr = etDistance.getText().toString().trim();
                if (!distStr.isEmpty()) distanceFromHomeKm = parseSafeDouble(distStr);
            } catch (NumberFormatException ignored) {}

            try {
                String wageStr = etWageRate.getText().toString().trim();
                if (!wageStr.isEmpty()) wageRate = parseSafeDouble(wageStr);
            } catch (NumberFormatException ignored) {}

            try {
                String netStr = etNetIncome.getText().toString().trim();
                if (!netStr.isEmpty()) netIncome = parseSafeDouble(netStr);
            } catch (NumberFormatException ignored) {}

            // ✅ Insert into database with the correct hasDailyWages
            long id = dbHelper.insertDailyWageLabor(
                    spHasDailyWage,
                    familyMembers,
                    workingDays,
                    seasonalOrYearRound,
                    distanceFromHomeKm,
                    wageRate,
                    netIncome,
                    projectId,
                    mobile_number,
                    name_of_beneficiary
            );
            Log.d("saveDailyWage", "Inserted row id: " + id);
        }

        //Toast.makeText(this, "Daily Wage Labor data saved successfully", Toast.LENGTH_SHORT).show();
    }


    private void saveMicroEnterprisesData(int projectId, String mobile_number,String name_of_beneficiary) {
        for (View row : businessRows) {
            // 1. Get all UI references
            EditText etBusinessName = row.findViewById(R.id.etBusinessName);
            EditText etEntrepreneurName = row.findViewById(R.id.etEntrepreneurName);
            EditText etPersonsEmployed = row.findViewById(R.id.etPersonsEmployed);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etAnnualExpenditure = row.findViewById(R.id.etAnnualExpenditure);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            Spinner spRegistrationStatus = row.findViewById(R.id.spRegistrationStatus);
            Spinner spHasEnterprise = findViewById(R.id.spAlliedSectorEnterpriseBusiness);

            // 2. Get values
            String hasEnterprise = spHasEnterprise.getSelectedItem().toString().trim();
            String businessName = etBusinessName.getText().toString().trim();
            String entrepreneurName = etEntrepreneurName.getText().toString().trim();

            // ✅ Map Yes/No to Registered/Not Registered
            String registrationStatus = null;
            if (spRegistrationStatus.getSelectedItem() != null) {
                String selected = spRegistrationStatus.getSelectedItem().toString().trim();
                if (selected.equalsIgnoreCase("Yes")) {
                    registrationStatus = "Yes";
                } else if (selected.equalsIgnoreCase("No")) {
                    registrationStatus = "No";
                }
            }

            // 3. Validation checks before saving
            if (businessName.isEmpty()) {
                //Toast.makeText(this, "Business Name is required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (entrepreneurName.isEmpty()) {
                //Toast.makeText(this, "Entrepreneur Name is required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (registrationStatus == null) {
                //Toast.makeText(this, "Please select Yes or No for Registration Status", Toast.LENGTH_SHORT).show();
                return;
            }

            // 4. Parse numbers safely
            Integer personsEmployed = null;
            try {
                String empStr = etPersonsEmployed.getText().toString().trim();
                if (!empStr.isEmpty()) personsEmployed = Integer.parseInt(empStr);
            } catch (NumberFormatException ignored) {}

            Double totalIncome = null, annualExpenditure = null, netIncome = null;

            try {
                String str = etTotalIncome.getText().toString().trim();
                if (!str.isEmpty()) totalIncome = Double.parseDouble(str);
            } catch (NumberFormatException ignored) {}

            try {
                String str = etAnnualExpenditure.getText().toString().trim();
                if (!str.isEmpty()) annualExpenditure = Double.parseDouble(str);
            } catch (NumberFormatException ignored) {}

            try {
                String str = etNetIncome.getText().toString().trim();
                if (!str.isEmpty()) netIncome = Double.parseDouble(str);
            } catch (NumberFormatException ignored) {}

            // 5. Save to database
            dbHelper.insertMicroEnterprise(
                    hasEnterprise,
                    businessName,
                    entrepreneurName,
                    personsEmployed,
                    totalIncome,
                    annualExpenditure,
                    netIncome,
                    registrationStatus,  // ✅ Always Registered / Not Registered
                    projectId,
                    mobile_number,
                    name_of_beneficiary
            );
        }
    }



    private void saveAlliedSectorData(int projectId,String mobile_number,String name_of_beneficiary) {

        for (View row : alliedRows) {
            Spinner spAlliedSector = row.findViewById(R.id.spAlliedSector);
            EditText etAnnualProduction = row.findViewById(R.id.etAnnualProduction);
            EditText etUnit = row.findViewById(R.id.etUnit);
            EditText etMarketRate = row.findViewById(R.id.etMarketRate);
            EditText etExpenditure = row.findViewById(R.id.etExpenditure);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);
            // Get values from inputs
            String sectorName = spAlliedSector.getSelectedItem().toString().trim();

            double annualProduction = 0.0;
            double marketRate = 0.0;
            double annualExpenditure = 0.0;
            double TotalIncome = 0.0;
            double NetIncome = 0.0;

            try {
                TotalIncome = parseSafeDouble(etTotalIncome.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            try {
                NetIncome = parseSafeDouble(etNetIncome.getText().toString().trim());
            } catch (NumberFormatException ignored) {}




            try {
                annualProduction = parseSafeDouble(etAnnualProduction.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            String unit = etUnit.getText().toString().trim();

            try {
                marketRate = parseSafeDouble(etMarketRate.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            try {
                annualExpenditure = parseSafeDouble(etExpenditure.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            // Insert into DB

            if(spAlliedSector.getSelectedItemPosition() !=0){
            long result = dbHelper.insertOtherAlliedSector(
                    sectorName,
                    annualProduction,
                    unit,
                    marketRate,
                    TotalIncome,
                    annualExpenditure,
                    NetIncome,
                    projectId,
                    mobile_number,
                    name_of_beneficiary
            );

            if (result == -1) {
                Log.e("DB_INSERT", "Insert failed for: " + sectorName);
            } else {
                Log.d("DB_INSERT", "Insert successful, ID: " + result);
            }
        }}

       // Toast.makeText(this, "Allied Sector data saved successfully", Toast.LENGTH_SHORT).show();
    }
    private void saveLivestockData(int projectId,String mobile_number,String name_of_beneficiary) {

        String createdAt = getCurrentTimestamp();
        String updatedAt = createdAt;
        for (View row : livestockRows) {  // assuming you have a List<View> livestockRows

            Spinner spLivestockName = row.findViewById(R.id.spLivestockName);
            EditText etNumber = row.findViewById(R.id.etNumber);
            EditText etPurpose = row.findViewById(R.id.etPurpose);
            EditText etTotalIncome = row.findViewById(R.id.etTotalIncome);
            EditText etCost = row.findViewById(R.id.etCost);
            EditText etNetIncome = row.findViewById(R.id.etNetIncome);

            String name = spLivestockName.getSelectedItem().toString();
            int number = 0;
            try {
                number = Integer.parseInt(etNumber.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            String purpose = etPurpose.getText().toString().trim();

            Double totalIncome = null;
            try {
                totalIncome = parseSafeDouble(etTotalIncome.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            Double cost = null;
            try {
                cost = parseSafeDouble(etCost.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            Double netIncome = null;
            try {
                netIncome = parseSafeDouble(etNetIncome.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

           if(name != "--Select--") {
               dbHelper.insertLivestock(
                       name,
                       number,
                       purpose.isEmpty() ? null : purpose,
                       totalIncome,
                       cost,
                       netIncome,
                       projectId,
                       mobile_number,
                       name_of_beneficiary
               );
           }

        }

        //Toast.makeText(this, "Livestock data saved successfully", Toast.LENGTH_SHORT).show();
    }
    private String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    private void saveCropPlanningRows(int projectId, String mobile_number,String name_of_beneficiary) {
        for (View row : cropRowList) {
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


            try {

                // ✅ Get real IDs from SpinnerItem
                SpinnerItem seasonItem = (SpinnerItem) spSeason.getSelectedItem();
                SpinnerItem categoryItem = (SpinnerItem) spCategory.getSelectedItem();
                SpinnerItem cropItem = (SpinnerItem) spCrop.getSelectedItem();

                int seasonId = (int) seasonItem.getId();
                int categoryId = (int) categoryItem.getId();
                int cropId = (int) cropItem.getId();

                // ❌ If any ID is 0 = "--Select--"
                if (seasonId == 0 || categoryId == 0 || cropId == 0) {
                    Toast.makeText(this, "Please select Season, Category and Crop", Toast.LENGTH_SHORT).show();
                    continue;
                }

                // Numeric values
                double area = parseSafeDouble(etArea.getText().toString());
                double production = parseSafeDouble(etProduction.getText().toString());
                double productivity = parseSafeDouble(etProductivity.getText().toString());
                double marketRate = parseSafeDouble(etMarketRate.getText().toString());
                double totalIncome = parseSafeDouble(etTotalIncome.getText().toString());
                double inputCost = parseSafeDouble(etCost.getText().toString());
                double netProfit = parseSafeDouble(etNetIncome.getText().toString());

                long result = dbHelper.insertCropPlanning(
                        seasonId,
                        categoryId,
                        cropId,
                        area,
                        production,
                        productivity,
                        marketRate,
                        totalIncome,
                        inputCost,
                        netProfit,
                        projectId,
                        mobile_number,name_of_beneficiary
                );

                if (result == -1) {
                    Log.e("CropSave", "Row insert failed");
                }

            } catch (Exception e) {
                Log.e("CropSave", "Invalid data in row: " + e.getMessage());
            }
        }

        //Toast.makeText(this, "Crop planning data saved successfully.", Toast.LENGTH_SHORT).show();
    }
    private void AddtotaletAnnualIncomeAg(EditText etTotalNetIncome, EditText etTotalNetIncomeStock,
                                          EditText etTotalNetIncomeallied, EditText etGrandTotalAgIncome) {
        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            public void afterTextChanged(Editable s) {
                calculatetotalAGincome(etTotalNetIncome, etTotalNetIncomeStock, etTotalNetIncomeallied, etGrandTotalAgIncome);
            }
        };

        etTotalNetIncome.addTextChangedListener(watcher);
        etTotalNetIncomeStock.addTextChangedListener(watcher);
        etTotalNetIncomeallied.addTextChangedListener(watcher);
    }

    private void calculatetotalAGincome(EditText etTotalNetIncome, EditText etTotalNetIncomeStock, EditText etTotalNetIncomeallied, EditText etGrandTotalAgIncome) {


        double crop = parseSafeDouble(etTotalNetIncome.getText().toString());
        double livestock = parseSafeDouble(etTotalNetIncomeStock.getText().toString());
        double allied = parseSafeDouble(etTotalNetIncomeallied.getText().toString());

        double total = crop + livestock + allied;

        etGrandTotalAgIncome.setText(String.format(Locale.getDefault(), "%.2f", total));
    }

    @Override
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




