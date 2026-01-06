package com.tatasteel.tsfwatershed.watersheduserform;

//import static java.lang.Double.parseDouble;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.location.Location;
import android.location.LocationManager;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.karumi.dexter.BuildConfig;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.DexterError;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.PermissionRequestErrorListener;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;
import com.tatasteel.tsfwatershed.Adapter.FormPagerAdapter;
import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.ConnectionDetector;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.Utility.GetLocation;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;


public class Addfielddatacollectionbyemployee extends AppCompatActivity
        implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {
    Spinner spinnerProject, spinner_unit, spinner_state, year_baseline;
    Spinner spDistrict, spBlock, spPanchayat, spVillage, spProjectType;
    ArrayAdapter<String> adapter, projectunit, adpstate, adpfnar;
    TextView text_upload_label, textFileName;
    EditText edittextnameofrespondent, edittextmobilenumber, edittextmobilenumberalertmobileno;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_CAMERA_PERMISSION = 100;

    Button buttonChooseFile;
    ImageView respondentphoto;
    Uri photoUri;
    LinearLayout familyContainer, landContainer;
    Button btnAddFamily, btnAddLand;

    LinearLayout mainContainergeotag;
    Button btnAddStructure;
    private static final int PICK_IMAGE = 1;
    View selectedFileRow = null; // for tracking file selection
    private static final int PICK_FILE_AGREEMENT = 1;
    private static final int PICK_FILE_KHATA = 2;
    private static final int PICK_FILE_OTHER = 3;

    private TextView tvAgreementFileName, tvKhataFileName, tvOtherFileName;
    private EditText etCatchmentArea, etDrainageDistance;
    private Spinner spLandSlope, spGeoLocation, spStreamNature, spHydroLocation, spLULC;
    private EditText  tvScore;

    private LinearLayout layoutRows;
    private EditText etTotalLand;
    private Button btnAddMore;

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
    private boolean isFirstFamilyMemberAdded = false;
    private EditText firstFamilyMemberNameEditText;
    private boolean isFirstFamilyMembergroup = false;
    private EditText addusergroup;
    EditText txtlandContainertotal;
    private static final int REQUEST_CAMERA = 1;
    private Uri photoUrigeotag;
    private File photoFilegeotag;
    private ImageView imageView;
    private TextView geoInfo;

    private static final int REQUEST_CODE_AGREEMENT = 102;
    private static final int REQUEST_CODE_KHATA = 103;
    private static final int REQUEST_CODE_OTHER = 104;

    EditText typeOfStructure, length, width, depth, latitude, longitude;
    Button chooseFilegeotag;
    ImageView waterbodygeotagphoto;
    EditText edittext_catchment_area, edittext_land_slope, edittext_bed_slope, edittext_geographical, edittext_stream_nature, edittext_hydro_location,
            edittext_drainage_distance, edittext_lulc;

    Button btnAddMorebenf;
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
  String totalemployee = "";
  //  EditText etNoOfDaysEngagement,NoofDaysEngagementwagelabor;
    TextView microlabeltext,dwglabel;
    private static final int REQUEST_IMAGE_CAPTUREGEO = 102;
    private static final int REQUEST_PERMISSIONS = 100;
    Button btnclose,btnsubmit;
    DBHelper dbHelper;

    private List<HouseholdMember> householdList = new ArrayList<>();

    EditText editTextDate;
    Boolean isRespondentphoto = false;
    Boolean isRespondentphotogeotag = false;
    byte[] photoBytesrepoindent;
    byte [] photoBytegeotag;
    byte[] beneficiaryAgreement;
    byte[] khataDocument;
    byte[] otherDocument;

    boolean flg1 = false; // baseline survey validation
    boolean flg2 = false; // household validation
    boolean flg3 = false; // land validation
    boolean flg4 = false; // WUG validation
    boolean flg5 = false; // document upload validation
    boolean flg6 = false; // WHS technical facility validation
    boolean flg7 = false; // other validations
    int project_type_id ;

    LocationManager locManager;
    android.location.LocationListener locListener;
    Location mobileLocation;

    String lon, lat;
    LocationManager locationManager;
    boolean GpsStatus;

    GetLocation gps;
    private GoogleApiClient googleApiClient;
    private final static int REQUEST_CHECK_SETTINGS_GPS = 0x1;
    private final static int REQUEST_ID_MULTIPLE_PERMISSIONS = 0x2;
    private static final int PERMISSION_REQUEST_ID = 100;
    private static final int REQUEST_WRITE_PERMISSION = 200;
    private Location mylocation;

    //private MyLocation myLocation = null;
    int unitid,stateid,roleid;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addfielddatacollectionbyemployee);


        // Ensure status bar is visible
        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
//        ViewPager2 viewPager = findViewById(R.id.viewPager);
//        FormPagerAdapter adapter = new FormPagerAdapter(this);
//        viewPager.setAdapter(adapter);
        // Initialize DBHelper

        SharedPreferences sharedPreferencesuser = getSharedPreferences("UserLoginData", MODE_PRIVATE);

// Use 0 (or any default numeric value) instead of parsing a string
         unitid = sharedPreferencesuser.getInt("unit_id", 0);
         stateid = sharedPreferencesuser.getInt("state_id", 0);
         roleid = sharedPreferencesuser.getInt("role_id", 0);




        dbHelper = new DBHelper(this);
        requestMultiplePermissions();
        checkPermissions();
        setUpGClient();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_PERMISSION);
        }


        TextView textViewprojectlable = findViewById(R.id.textViewProjectLabel);
        textViewprojectlable.setText(Html.fromHtml("<b> Project Name:</b><font color='red'>*</font>"));
        TextView tfsoa = findViewById(R.id.textViewUnitLabel);
        tfsoa.setText(Html.fromHtml("<b>Name of TSF Operational Area/Unit:</b> <font color='red'>*</font>"));
        TextView txtstate = findViewById(R.id.textViewStateLabel);
        txtstate.setText(Html.fromHtml("<b>State Name:</b><font color='red'>*</font>"));
        TextView textsurvey = findViewById(R.id.textViewDateLabel);
        textsurvey.setText(Html.fromHtml("<b>Date of Survey:</b><font color='red'>*</font>"));
        TextView textbaseline = findViewById(R.id.textbline);
        textbaseline.setText(Html.fromHtml("<b>Year of Baseline Survey:</b><font color='red'>*</font>"));
        TextView textDistrict = findViewById(R.id.textdist);
        textDistrict.setText(Html.fromHtml("<b>District Name:</b><font color='red'>*</font>"));
        TextView textBlock = findViewById(R.id.textblock);
        textBlock.setText(Html.fromHtml("<b>Block Name:</b><font color='red'>*</font>"));
        TextView textPanchayat = findViewById(R.id.textpunchayat);
        textPanchayat.setText(Html.fromHtml("<b>Panchayat Name:</b><font color='red'>*</font>"));
        TextView textVillage = findViewById(R.id.textvilllage);
        textVillage.setText(Html.fromHtml("<b> Village Name:</b><font color='red'>*</font>"));
        TextView textProjectType = findViewById(R.id.textprojecttype);
        textProjectType.setText(Html.fromHtml("<b>WHS(Project Type):</b><font color='red'>*</font>"));
        TextView textNameofRespondent = findViewById(R.id.textNameofRespondent);
        textNameofRespondent.setText(Html.fromHtml("<b>Name of Respondent:</b><font color='red'>*</font>"));
        TextView textMobilenumber = findViewById(R.id.textMobilenumber);
        textMobilenumber.setText(Html.fromHtml("<b>Mobile number:</b><font color='red'>*</font>"));
        TextView textRespondentPhoto = findViewById(R.id.textRespondentPhoto);
        textRespondentPhoto.setText(Html.fromHtml("<b>Upload Respondent Photo:</b><font color='red'>*</font>"));
        btnsubmit = findViewById(R.id.btnsubmit);
        btnclose =findViewById(R.id.btnclose);
        btnclose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your logic here
                // Example: close dialog, finish activity, or show a Toast
               Intent intent =new Intent(getApplicationContext(), Homedashbord.class);
               startActivity(intent);
            }
        });

        //Spinner All label define
        spinnerProject = findViewById(R.id.spinner_project);
        spinner_unit = findViewById(R.id.spinner_unit);
        spinner_state = findViewById(R.id.spinner_state);
        year_baseline = findViewById(R.id.year_baseline);
        spDistrict = findViewById(R.id.dstrict);
        spBlock = findViewById(R.id.block);
        spPanchayat = findViewById(R.id.punchayat);
        spVillage = findViewById(R.id.village);
        spProjectType = findViewById(R.id.projecttype);

        //Edit Text define all
        editTextDate = findViewById(R.id.edittext_date);
        edittextnameofrespondent = findViewById(R.id.edittextnameofrespondent);

        edittextnameofrespondent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (firstFamilyMemberNameEditText != null) {
                    firstFamilyMemberNameEditText.setText(s.toString());
                    //addusergroup.setText(s.toString());
                }

                if (addusergroup != null){
                    addusergroup.setText(s.toString());
                }


            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        edittextmobilenumber = findViewById(R.id.edittextmobilenumber);
        edittextmobilenumberalertmobileno = findViewById(R.id.edittextmobilenumberalertmobileno);
        //Button define
        buttonChooseFile = findViewById(R.id.buttonChooseFile);
        respondentphoto = findViewById(R.id.respondentphoto);
        //Linear Layout family Member container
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

        chooseFilegeotag = findViewById(R.id.btngeotagimage);
        waterbodygeotagphoto = findViewById(R.id.waterbodygeotagphoto);
        typeOfStructure = findViewById(R.id.edittext_type_of_structure);
        length = findViewById(R.id.edittext_length);
        width = findViewById(R.id.edittext_width);
        depth = findViewById(R.id.edittext_depth);
        latitude = findViewById(R.id.edittext_latitude);
        longitude = findViewById(R.id.edittext_longitude);
        chooseFilegeotag.setOnClickListener(v -> {

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_CAMERA_PERMISSION);
            } else {
                gps = new GetLocation(Addfielddatacollectionbyemployee.this);
                locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
                assert locationManager != null;
                GpsStatus = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

                if (GpsStatus == true) {
                    get_location_current_loacation();
                    if (longitude.getText().toString().equals("0.0") || latitude.getText().toString().equals("0.0")) {
                        gps.showAlertDialoglocation();

                    } else {
                        getLocationAndCapturePhoto(latitude, longitude, waterbodygeotagphoto);

                    }

                } else {
                    gps.showSettingsAlert();

                }




            }
        });


        etCatchmentArea = findViewById(R.id.etCatchmentArea);
        edittext_catchment_area = findViewById(R.id.edittext_catchment_area);
        spLandSlope = findViewById(R.id.spLandSlope);
        edittext_land_slope = findViewById(R.id.edittext_land_slope);
        spGeoLocation = findViewById(R.id.spGeoLocation);
        edittext_geographical = findViewById(R.id.edittext_geographical);
      //  spStreamNature = findViewById(R.id.spStreamNature);
//        if ("Farm Pound".equals(typeOfStructure)) {
//            spStreamNature.setVisibility(View.GONE);
//        } else {
//            spStreamNature.setVisibility(View.VISIBLE);
//        }
      //  edittext_stream_nature = findViewById(R.id.edittext_stream_nature);
        spHydroLocation = findViewById(R.id.spHydroLocation);
        edittext_hydro_location = findViewById(R.id.edittext_hydro_location);
        etDrainageDistance = findViewById(R.id.etDrainageDistance);
        edittext_drainage_distance = findViewById(R.id.edittext_drainage_distance);
        spLULC = findViewById(R.id.spLULC);
        tvScore = findViewById(R.id.tvScore);

        etCatchmentArea.addTextChangedListener(new TextWatcher() {
            @Override public void afterTextChanged(Editable s) {
                String inputStr = s.toString().trim();
                if (!inputStr.isEmpty()) {
                    try {
                        double area = Double.parseDouble(inputStr);
                        double percentage = (area > 3) ? 20 : (area >= 1 ? 10 : 0);
                        edittext_catchment_area.setText(String.format(Locale.getDefault(), "%.2f%%", percentage));
                    } catch (NumberFormatException e) {
                        edittext_catchment_area.setText("0.00");
                    }
                } else {
                    edittext_catchment_area.setText("");
                }
                calculateSlopeResult();   // 👈 Recalculate total whenever value changes
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });


        etDrainageDistance.addTextChangedListener(new TextWatcher() {
            @Override public void afterTextChanged(Editable s) {
                String inputStr = s.toString().trim();
                if (!inputStr.isEmpty()) {
                    try {
                        double distance = Double.parseDouble(inputStr);
                        double percentage = (distance > 1000) ? 0.00 :
                                (distance >= 300 ? 7.50 : 15.00);
                        edittext_drainage_distance.setText(String.format(Locale.getDefault(), "%.2f%%", percentage));
                    } catch (NumberFormatException e) {
                        edittext_drainage_distance.setText("0.00");
                    }
                } else {
                    edittext_drainage_distance.setText("");
                }
                calculateSlopeResult();   // 👈 Refresh total here too
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });



        setSpinnerValues(spLandSlope, new String[]{"Select Land Slope", "1%", "2%", "3%", "4%", "5%", "6%", "7%"});
        setSpinnerValues(spGeoLocation, new String[]{"--Select Source Type --", "Mid Land", "High Land", "Low Land"});
        //setSpinnerValues(spStreamNature, new String[]{"Select Stream", "Perennial", "Seasonal"});
        setSpinnerValues(spHydroLocation, new String[]{"--Select--", "Transition Zone", "Recharge Zone", "Discharge Zone"});
        setSpinnerValues(spLULC, new String[]{"Select Land Use/Select Land Cover (LULC)", "Agricultural Land", "Fallow Land", "Barren Land", "Forest"});
        AdapterView.OnItemSelectedListener slopeListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateSlopeResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spLandSlope.setOnItemSelectedListener(slopeListener);
        spGeoLocation.setOnItemSelectedListener(slopeListener);
        spHydroLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedHydroLocation = parent.getItemAtPosition(position).toString().trim();
                double valuehydrolocation = selectedHydroLocation.equals("Discharge Zone") ? 15.0 :
                        selectedHydroLocation.equals("Transition Zone") ? 7.5 : 0.0;

                edittext_hydro_location.setText(String.format(Locale.getDefault(), "%.2f%%", valuehydrolocation));
                calculateSlopeResult();   // 👈 Add this
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                edittext_hydro_location.setText("0.00%");
                calculateSlopeResult();
            }
        });
        spLULC.setOnItemSelectedListener(slopeListener);

        layoutRows = findViewById(R.id.layoutRows);
        etTotalLand = findViewById(R.id.etTotalLand);
        btnAddMorebenf = findViewById(R.id.btnAddMorebenf);
        btnAddMorebenf.setOnClickListener(v -> addWaterUserRow());
        addWaterUserRow(); // Add initial row
        tvAgreementFileName = findViewById(R.id.tvAgreementFileName);
        tvKhataFileName = findViewById(R.id.tvKhataFileName);
        tvOtherFileName = findViewById(R.id.tvOtherFileName);
        Button btnChooseAgreement = findViewById(R.id.btnChooseAgreement);
        Button btnChooseKhata = findViewById(R.id.btnChooseKhata);
        Button btnChooseOther = findViewById(R.id.btnChooseOther);
        tvAgreementFileName = findViewById(R.id.tvAgreementFileName);
        tvKhataFileName = findViewById(R.id.tvKhataFileName);
        tvOtherFileName = findViewById(R.id.tvOtherFileName);
        btnChooseAgreement.setOnClickListener(v ->
                selectPdf(REQUEST_CODE_AGREEMENT));
        btnChooseKhata.setOnClickListener(v -> selectPdf(REQUEST_CODE_KHATA));
        btnChooseOther.setOnClickListener(v -> selectPdf(REQUEST_CODE_OTHER));
        buttonChooseFile = findViewById(R.id.buttonChooseFile);
//Select Date
        editTextDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    calendar = Calendar.getInstance();
                }
                int year = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    year = calendar.get(Calendar.YEAR);
                }
                int month = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    month = calendar.get(Calendar.MONTH);
                }
                int day = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    day = calendar.get(Calendar.DAY_OF_MONTH);
                }

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        Addfielddatacollectionbyemployee.this, // or your Activity name
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                // Format: dd-mm-yyyy
                                String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, monthOfYear + 1, year);
                                editTextDate.setText(selectedDate);
                            }
                        },
                        year, month, day
                );

                datePickerDialog.show();
            }
        });



        // Units

        DBHelper dbHelper = new DBHelper(this);


        List<ProjectItem> projectTypes = new ArrayList<>();
        projectTypes.add(new ProjectItem(0, "--Select Project--")); // Dummy first item
        projectTypes.addAll(new DBHelper(this).getAllProjects());

        ArrayAdapter<ProjectItem> adapterProjectType = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                projectTypes
        );
        adapterProjectType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProject.setAdapter(adapterProjectType);


        List<UnitItem> unitList = new ArrayList<>();
        unitList.add(new UnitItem(0, "--Select Unit--")); // dummy first item
        unitList.addAll(new DBHelper(this).getunit(unitid));   // add DB values

        ArrayAdapter<UnitItem> unitAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                unitList
        );

        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_unit.setAdapter(unitAdapter);




                // List<StateItem> stateList = dbHelper.getStatesByUnitId(unitId);
                List<StateItem> stateList = dbHelper.getStatesByUnitId(stateid);


                ArrayAdapter<StateItem> stateAdapter = new ArrayAdapter<>(
                        Addfielddatacollectionbyemployee.this,
                        R.layout.spinner_item,
                        stateList
                );
                stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinner_state.setAdapter(stateAdapter);



        // Unit spinner logic to update state spinner
//        spinner_unit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                UnitItem selectedUnit = (UnitItem) parent.getItemAtPosition(position);
//                int unitId = selectedUnit.getId();
//
//               // List<StateItem> stateList = dbHelper.getStatesByUnitId(unitId);
//                List<StateItem> stateList = dbHelper.getStatesByUnitId();
//
//
//                ArrayAdapter<StateItem> stateAdapter = new ArrayAdapter<>(
//                        Addfielddatacollectionbyemployee.this,
//                        R.layout.spinner_item,
//                        stateList
//                );
//                stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//                spinner_state.setAdapter(stateAdapter);
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {
//            }
//        });


        List<BaselineYearItem> baselineYearList = new ArrayList<>();
        baselineYearList.add(new BaselineYearItem("--Financial Year--", 0)); // default
        baselineYearList.addAll(new DBHelper(this).getAllFinancialYears());

        ArrayAdapter<BaselineYearItem> adpfnar = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                baselineYearList
        );
        adpfnar.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        year_baseline.setAdapter(adpfnar);

        // Bind views
      //  populateSpinner(spDistrict, new String[]{"--Select District--", "East Singhbhum"});

        spinner_state.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                StateItem selectedState = (StateItem) parent.getItemAtPosition(position);
                int stateId = selectedState.getId();

                // Fetch districts from DB
                List<DistrictItem> districtList = dbHelper.getDistrictsByStateId(stateId);

                // Populate district spinner
                ArrayAdapter<DistrictItem> districtAdapter = new ArrayAdapter<>(
                        Addfielddatacollectionbyemployee.this,
                        R.layout.spinner_item,
                        districtList
                );
                districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spDistrict.setAdapter(districtAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                DistrictItem selectedDistrict = (DistrictItem) parent.getItemAtPosition(position);
                int districtId = selectedDistrict.getId();

              //  Log.d("DISTRICT_SELECTION", "Selected District ID: " + districtId);
                //if (districtId == 0) return;

                List<SpinnerItem> blockList = dbHelper.getBlocksByDistrictId(districtId);
              //  Log.d("BLOCK_FETCH", "Fetched blocks count: " + blockList.size());

                ArrayAdapter<SpinnerItem> blockAdapter = new ArrayAdapter<>(
                        Addfielddatacollectionbyemployee.this,
                        R.layout.spinner_item,
                        blockList
                );
                blockAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spBlock.setAdapter(blockAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


// PANCHAYAT Spinner
        spBlock.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SpinnerItem selectedBlock = (SpinnerItem) parent.getItemAtPosition(position);
                long blockId = selectedBlock.getId();

                List<SpinnerItempanchayat> panchayatList = dbHelper.getPanchayatsByBlockId(blockId);

                ArrayAdapter<SpinnerItempanchayat> panchayatAdapter = new ArrayAdapter<>(
                        Addfielddatacollectionbyemployee.this,
                        R.layout.spinner_item,
                        panchayatList
                );
                panchayatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spPanchayat.setAdapter(panchayatAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spPanchayat.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SpinnerItempanchayat selectedPanchayat = (SpinnerItempanchayat) parent.getItemAtPosition(position);
                long panchayatId = selectedPanchayat.getId();

                List<VillageItem> villageList = dbHelper.getVillagesByPanchayatId(panchayatId);

                ArrayAdapter<VillageItem> villageAdapter = new ArrayAdapter<>(
                        Addfielddatacollectionbyemployee.this,
                        R.layout.spinner_item,
                        villageList
                );
                villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spVillage.setAdapter(villageAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        spVillage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                VillageItem selectedVillage = (VillageItem) spVillage.getSelectedItem();
                long villageId = selectedVillage.getId();  // Use long
                String villageName = selectedVillage.getName();

                if (villageId != 0) {
                    Log.d("VILLAGE_SELECTED", "ID: " + villageId + ", Name: " + villageName);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        List<ProjectTypeItem> projectTypeList = new ArrayList<>();
        projectTypeList.add(new ProjectTypeItem(0, "--Select project type--")); // dummy first item
        projectTypeList.addAll(new DBHelper(this).getProjectTypes()); // add DB values
        ArrayAdapter<ProjectTypeItem> projectadpter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                projectTypeList
        );
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProjectType.setAdapter(projectadpter);

        buttonChooseFile.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
            } else {
                openCamera();
            }
        });
        spProjectType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String selProjectType = parent.getItemAtPosition(pos).toString();

                if (pos > 0) {  // ✅ skip first item (like "Select Project Type")
                    typeOfStructure.setText(selProjectType);
                    project_type_id = pos;  // or cast id if your adapter maps DB IDs
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });


        // Bind views
        // Bind views


        btnsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                insertBaselineSurveySample();

            }



        });

    }

    private void get_location_current_loacation() {
        getCurrentLocation();
        if (mobileLocation != null) {
            String mAltitude, mBearingAccuracyDegrees, mBearing;
            String mExtras, mProvider;
            mBearing = Double.toString(mobileLocation.getBearing());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mBearingAccuracyDegrees = Double.toString(mobileLocation.getBearingAccuracyDegrees());
            }
            mAltitude = Double.toString(mobileLocation.getAltitude());
            mExtras = String.valueOf(mobileLocation.getExtras());
            mProvider = mobileLocation.getProvider();
            // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // }
            if (mExtras == "null") {
                locManager.removeUpdates(locListener); // This needs to stop getting the location data and save the battery power.
                lon = Double.toString(mobileLocation.getLongitude());
                lat = Double.toString(mobileLocation.getLatitude());
                longitude.setText("0.0");
                latitude.setText("0.0");
                showAlertDialog("Error !!", "Please Disable Gps Mock Location");
            } else {
                locManager.removeUpdates(locListener);
                lon = Double.toString(mobileLocation.getLongitude());
                lat = Double.toString(mobileLocation.getLatitude());
                longitude.setText("" + lon);
                latitude.setText("" + lat);


            }

        } else {
            longitude.setText("0.0");
            latitude.setText("0.0");

        }
    }

    private void getCurrentLocation() {
        locManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);

        locListener = new android.location.LocationListener() {
            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onProviderEnabled(String provider) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onProviderDisabled(String provider) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onLocationChanged(Location location) {
                // TODO Auto-generated method stub
                mobileLocation = location;
            }
        };
        if (ContextCompat.checkSelfPermission(Addfielddatacollectionbyemployee.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locListener);
            return;
        }

    }

    private synchronized void setUpGClient() {
        googleApiClient = new GoogleApiClient.Builder(this)
                .enableAutoManage(this, 0, this)
                .addConnectionCallbacks((GoogleApiClient.ConnectionCallbacks) this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        googleApiClient.connect();
    }


    private void checkPermissions() {
        int permissionLocation = ContextCompat.checkSelfPermission(Addfielddatacollectionbyemployee.this,
                Manifest.permission.ACCESS_FINE_LOCATION);
        List<String> listPermissionsNeeded = new ArrayList<>();
        if (permissionLocation != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION);
            if (!listPermissionsNeeded.isEmpty()) {
                ActivityCompat.requestPermissions(this,
                        listPermissionsNeeded.toArray(new String[listPermissionsNeeded.size()]), REQUEST_ID_MULTIPLE_PERMISSIONS);
            }
        } else {
            getMyLocation();
        }

    }

    private void getMyLocation() {
        if (googleApiClient != null) {
            if (googleApiClient.isConnected()) {
                int permissionLocation = ContextCompat.checkSelfPermission(Addfielddatacollectionbyemployee.this,
                        Manifest.permission.ACCESS_FINE_LOCATION);
                if (permissionLocation == PackageManager.PERMISSION_GRANTED) {
                    mylocation = LocationServices.FusedLocationApi.getLastLocation(googleApiClient);
                    LocationRequest locationRequest = new LocationRequest();
                    locationRequest.setInterval(3000);
                    locationRequest.setFastestInterval(3000);
                    locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
                    LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                            .addLocationRequest(locationRequest);
                    builder.setAlwaysShow(true);
                    LocationServices.FusedLocationApi
                            .requestLocationUpdates(googleApiClient, locationRequest, (LocationListener) this);
                    PendingResult<LocationSettingsResult> result =
                            LocationServices.SettingsApi
                                    .checkLocationSettings(googleApiClient, builder.build());
                    result.setResultCallback(new ResultCallback<LocationSettingsResult>() {

                        @Override
                        public void onResult(LocationSettingsResult result) {
                            final Status status = result.getStatus();
                            switch (status.getStatusCode()) {
                                case LocationSettingsStatusCodes.SUCCESS:
                                    // All location settings are satisfied.
                                    // You can initialize location requests here.
                                    int permissionLocation = ContextCompat
                                            .checkSelfPermission(Addfielddatacollectionbyemployee.this,
                                                    Manifest.permission.ACCESS_FINE_LOCATION);
                                    if (permissionLocation == PackageManager.PERMISSION_GRANTED) {
                                        mylocation = LocationServices.FusedLocationApi
                                                .getLastLocation(googleApiClient);
                                    }
                                    break;
                                case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                                    // Location settings are not satisfied.
                                    // But could be fixed by showing the user a dialog.
                                    try {
                                        // Show the dialog by calling startResolutionForResult(),
                                        // and check the result in onActivityResult().
                                        // Ask to turn on GPS automatically
                                        status.startResolutionForResult(Addfielddatacollectionbyemployee.this,
                                                REQUEST_CHECK_SETTINGS_GPS);
                                    } catch (IntentSender.SendIntentException e) {
                                        // Ignore the error.
                                    }
                                    break;
                                case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                    // Location settings are not satisfied.
                                    // However, we have no way
                                    // to fix the
                                    // settings so we won't show the dialog.
                                    // finish();
                                    break;
                            }
                        }
                    });
                }
            }
        }
    }



    private void requestMultiplePermissions() {
        Dexter.withActivity(this)
                .withPermissions(
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        // check if all permissions are granted
                        if (report.areAllPermissionsGranted()) {
                            // Toast.makeText(getApplicationContext(), "All permissions are granted by user!", Toast.LENGTH_SHORT).show();
                        }

                        // check for permanent denial of any permission
                        if (report.isAnyPermissionPermanentlyDenied()) {
                            // show alert dialog navigating to Settings
                            //openSettingsDialog();
                        }
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {

                    }


                }).
                withErrorListener(new PermissionRequestErrorListener() {
                    @Override
                    public void onError(DexterError error) {
                        // Toast.makeText(getApplicationContext(), "Some Error! ", Toast.LENGTH_SHORT).show();
                    }
                })
                .onSameThread()
                .check();
    }


    private void saveWaterUserGroups(int groupId, String mobile_number) {
        String currentTime = String.valueOf(System.currentTimeMillis());

        for (int i = 0; i < rowViews.size(); i++) {
            View row = rowViews.get(i);

            EditText etName = row.findViewById(R.id.etName);
            Spinner spCategory = row.findViewById(R.id.spCategory);
            EditText etPlotNo = row.findViewById(R.id.etPlotNo);
            EditText etLandArea = row.findViewById(R.id.etLandArea);
            EditText etIrrigation = row.findViewById(R.id.etIrrigation);

            String name = etName.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString().trim();
            String plotKhata = etPlotNo.getText().toString().trim();
            String landAreaStr = etLandArea.getText().toString().trim();
            String irrigationStr = etIrrigation.getText().toString().trim();

            // Validation for required fields
            if (name.isEmpty()) {
                showAlert("Error !!", "Enter Name in row " + (i + 1));
                etName.requestFocus();
                return;
            }

            if (category.equals("--Select Category--")) {
                showAlert("Error !!", "Select Category in row " + (i + 1));
                spCategory.requestFocus();
                return;
            }

            if (plotKhata.isEmpty()) {
                showAlert("Error !!", "Enter Plot/Khata No in row " + (i + 1));
                etPlotNo.requestFocus();
                return;
            }

            // Handle nullable doubles safely
            Double landArea = null, irrigation = null;
            try {
                if (!landAreaStr.isEmpty()) {
                    landArea = Double.parseDouble(landAreaStr);
                }
            } catch (NumberFormatException e) {
                showAlert("Error !!", "Invalid Land Area in row " + (i + 1));
                etLandArea.requestFocus();
                return;
            }

            try {
                if (!irrigationStr.isEmpty()) {
                    irrigation = Double.parseDouble(irrigationStr);
                }
            } catch (NumberFormatException e) {
                showAlert("Error !!", "Invalid Irrigation Area in row " + (i + 1));
                etIrrigation.requestFocus();
                return;
            }

            // Save to DB
            dbHelper.insertWaterUserGroup(
                    groupId,
                    name,
                    category,
                    plotKhata,
                    landArea,
                    irrigation,
                    mobile_number,
                    currentTime,
                    currentTime
            );
        }

        //showAlert("Success", "Water User Group data saved successfully");
    }

    // Reusable AlertDialog

    private void WHSSavetechnicalfacility(int projectId, String mobile_number) {


        String selectedLandSlope = spLandSlope.getSelectedItem().toString().trim();
        selectedLandSlope = selectedLandSlope.replace("%", "").trim();

        String selectedGeoLocation = spGeoLocation.getSelectedItem().toString().trim();
        String selectedHydroLocation = spHydroLocation.getSelectedItem().toString().trim();
        String selectedLULC = spLULC.getSelectedItem().toString().trim();
        String currentTime = String.valueOf(System.currentTimeMillis());

        String catchmentStr = etCatchmentArea.getText().toString().replace("%", "").trim();
        String drainageStr = etDrainageDistance.getText().toString().replace("%", "").trim();
        String landslopStr = edittext_land_slope.getText().toString().replace("%", "").trim();
        String geoLocationStr = edittext_geographical.getText().toString().replace("%", "").trim();
        //String streamNatureStr = edittext_stream_nature.getText().toString().replace("%", "").trim();
        String hydroLocationStr = edittext_hydro_location.getText().toString().replace("%", "").trim();
        String lulcStr = edittext_lulc.getText().toString().replace("%", "").trim();
        String totalvalue = tvScore.getText().toString().replace("%", "").trim();

        // Validation
        if (catchmentStr.isEmpty()) {
            showAlert("Error !!", "Enter Catchment Area");
            etCatchmentArea.requestFocus();
            return;
        }
        if (drainageStr.isEmpty()) {
            showAlert("Error !!", "Enter Distance From Drainage");
            etDrainageDistance.requestFocus();
            return;
        }
        if (landslopStr.isEmpty()) {
            showAlert("Error !!", "Enter Land Slope");
            edittext_land_slope.requestFocus();
            return;
        }
        if (geoLocationStr.isEmpty()) {
            showAlert("Error !!", "Enter Geographical Location");
            edittext_geographical.requestFocus();
            return;
        }
//        if (streamNatureStr.isEmpty()) {
//            showAlert("Error !!", "Enter Stream Nature");
//            edittext_stream_nature.requestFocus();
//            return;
//        }
        if (hydroLocationStr.isEmpty()) {
            showAlert("Error !!", "Enter Hydro Location");
            edittext_hydro_location.requestFocus();
            return;
        }
        if (lulcStr.isEmpty()) {
            showAlert("Error !!", "Enter LULC");
            edittext_lulc.requestFocus();
            return;
        }

        // Convert after validation
        double catchmentArea = Double.parseDouble(catchmentStr);
        double distanceFromDrainage = Double.parseDouble(drainageStr);

        double landslop = Double.parseDouble(landslopStr);


        double geoLocation = Double.parseDouble(geoLocationStr);

        double streamNature = 0.0;

        double hydroLocation = Double.parseDouble(hydroLocationStr);

        double lulc = Double.parseDouble(lulcStr);

        String numericValue = totalvalue.replace("Total Score: ", "").trim();
        double tvScoreinpersantage = Double.parseDouble(numericValue);
      //  double tvScoreinpersantage = Double.parseDouble(totalvalue);

        dbHelper.insertTechnicalFeasibility(
                projectId,
                catchmentArea,
                selectedLandSlope,
                selectedGeoLocation,
                selectedHydroLocation,
                streamNature,
                distanceFromDrainage,
                selectedLULC,
                tvScoreinpersantage,
                mobile_number,
                currentTime,
                currentTime
        );

       // showAlert("Success", "Technical facility details saved successfully");
    }

    // Reusable alert



    private void Uploaddocument(int projectId, String mobile_number) {
        // Assuming these are file paths or Base64 strings
        if (beneficiaryAgreement == null) {
            showAlert("Error !!", "Please upload Beneficiary Agreement document");
            return;
        }

        if (khataDocument == null) {
            showAlert("Error !!", "Please upload Khata document");
            return;
        }

        if (otherDocument == null) {
            showAlert("Error !!", "Please upload Other document");
            return;
        }
//        int MAX_PDF_SIZE = 1024 * 1024; // 500 KB target size
//
//        if (beneficiaryAgreement != null)
//            beneficiaryAgreement = compressPdf(beneficiaryAgreement, MAX_PDF_SIZE);
//
//        if (khataDocument != null)
//            khataDocument = compressPdf(khataDocument, MAX_PDF_SIZE);
//
//        if (otherDocument != null)
//            otherDocument = compressPdf(otherDocument, MAX_PDF_SIZE);

        // If all validations pass, insert into DB
        dbHelper.insertBeneficiaryDocument(
                projectId,
                beneficiaryAgreement,
                khataDocument,
                otherDocument,
                mobile_number
        );

        //showAlert("Success", "Documents uploaded successfully");
    }

    private byte[] compressPdf(byte[] pdfBytes, int maxSize) {

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
            DeflaterOutputStream dos = new DeflaterOutputStream(baos, deflater);

            dos.write(pdfBytes);
            dos.close();

            byte[] compressed = baos.toByteArray();

            // if compression fails or still big, return original
            if (compressed.length > maxSize) {
                return pdfBytes;
            }

            return compressed;

        } catch (Exception e) {
            e.printStackTrace();
            return pdfBytes;  // fallback
        }
    }



    private void saveWaterHarvestingStructures(int projectId, String mobile_number) {
        EditText edittext_type_of_structure = findViewById(R.id.edittext_type_of_structure);
        EditText editTextLength = findViewById(R.id.edittext_length);
        EditText editTextWidth = findViewById(R.id.edittext_width);
        EditText editTextDepth = findViewById(R.id.edittext_depth);
        EditText editTextLatitude = findViewById(R.id.edittext_latitude);
        EditText editTextLongitude = findViewById(R.id.edittext_longitude);
        ImageView imageView = findViewById(R.id.waterbodygeotagphoto);

        // Get image path (if stored as tag)
        String imagePath = (String) imageView.getTag();

        String typeofstructure = edittext_type_of_structure.getText().toString().trim();
        String lengthStr = editTextLength.getText().toString().trim();
        String widthStr = editTextWidth.getText().toString().trim();
        String depthStr = editTextDepth.getText().toString().trim();
        String latitudeStr = editTextLatitude.getText().toString().trim();
        String longitudeStr = editTextLongitude.getText().toString().trim();

        // Validation with AlertDialog
        if (typeofstructure.isEmpty()) {
            showAlert(" Error !!", "Enter Type of Structure");
            edittext_type_of_structure.requestFocus();
            return;
        }

        if (lengthStr.isEmpty()) {
            showAlert(" Error !!", "Enter Length");
            editTextLength.requestFocus();
            return;
        }

        if (widthStr.isEmpty()) {
            showAlert(" Error !!", "Enter Width");
            editTextWidth.requestFocus();
            return;
        }

        if (depthStr.isEmpty()) {
            showAlert(" Error !!", "Enter Depth");
            editTextDepth.requestFocus();
            return;
        }

        if (latitudeStr.isEmpty()) {
            showAlert(" Error !!", "Enter Latitude");
            editTextLatitude.requestFocus();
            return;
        }

        if (longitudeStr.isEmpty()) {
            showAlert(" Error !!", "Enter Longitude");
            editTextLongitude.requestFocus();
            return;
        }

        // Optional: Check if image is selected
        if (isRespondentphotogeotag == false ) {
            showAlert(" Error !!", "Please capture or select a geotag photo");
            return;
        }

        // Convert numbers after validation
        double length = parseDoubleOrZero(lengthStr);
        double width = parseDoubleOrZero(widthStr);
        double depth = parseDoubleOrZero(depthStr);
        double latitude = parseDoubleOrZero(latitudeStr);
        double longitude = parseDoubleOrZero(longitudeStr);

        // INSERT into DB
        dbHelper.insertWaterHarvestingStructure(
                project_type_id,
                length,
                width,
                depth,
                latitude,
                longitude,
                projectId,
                mobile_number,
                photoBytegeotag
        );

       // showAlert("Success", "Water harvesting structure saved successfully");
    }

    // Reusable AlertDialog method
    private void saveAllLandRows(int baselineId, String mobile_number) {
        int count = landContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = landContainer.getChildAt(i);

            EditText editTextKhataNumber = row.findViewById(R.id.editTextKhataNumber);
            EditText totalAreaEditText = row.findViewById(R.id.editTextTotalArea);
            EditText irrigatedAreaEditText = row.findViewById(R.id.editTextIrrigatedArea);
            EditText nonIrrigatedAreaEditText = row.findViewById(R.id.editTextNonIrrigatedArea);
            Spinner spinnerWaterSources = row.findViewById(R.id.spinnerWaterSources);
            Spinner spinnerLandType = row.findViewById(R.id.spinnerlandtype);

            String plotKhata = editTextKhataNumber.getText().toString().trim();
            String totalAreaStr = totalAreaEditText.getText().toString().trim();
            String irrigatedAreaStr = irrigatedAreaEditText.getText().toString().trim();
            String nonIrrigatedAreaStr = nonIrrigatedAreaEditText.getText().toString().trim();
            String irrigationSources = spinnerWaterSources.getSelectedItem().toString();
            String landType = spinnerLandType.getSelectedItem().toString();

            // Validation with AlertDialog
            if (plotKhata.isEmpty()) {
                showAlert(" Error !!", "Enter Khata Number in row " + (i + 1));
                editTextKhataNumber.requestFocus();
                return;
            }

            if (totalAreaStr.isEmpty()) {
                showAlert(" Error !!", "Enter Total Area in row " + (i + 1));
                totalAreaEditText.requestFocus();
                return;
            }

            if (irrigatedAreaStr.isEmpty()) {
                showAlert(" Error !!", "Enter Irrigated Area in row " + (i + 1));
                irrigatedAreaEditText.requestFocus();
                return;
            }

            if (nonIrrigatedAreaStr.isEmpty()) {
                showAlert(" Error !!", "Enter Non-Irrigated Area in row " + (i + 1));
                nonIrrigatedAreaEditText.requestFocus();
                return;
            }

            if (landType.equals("--Select Land Type--")) {
                showAlert(" Error !!", "Select Land Type in row " + (i + 1));
                spinnerLandType.requestFocus();
                return;
            }

            if (irrigationSources.equals("--Select Water Source--")) {
                showAlert(" Error !!", "Select Water Source in row " + (i + 1));
                spinnerWaterSources.requestFocus();
                return;
            }

            double area = parseDouble(totalAreaStr);
            Double irrigatedArea = parseNullableDouble(irrigatedAreaStr);
            Double nonIrrigatedArea = parseNullableDouble(nonIrrigatedAreaStr);

//            dbHelper.insertLand(
//                    baselineId,
//                    plotKhata,
//                    landType,
//                    irrigatedArea,
//                    nonIrrigatedArea,
//                    area,
//                    irrigationSources,
//                    txtlandContainertotal.getText().toString(),
//                    mobile_number,
//                    "", // crop_income_total
//                    ""  // total_livestock_inc
//            );

            dbHelper.insertLand(
                    baselineId,
                    plotKhata,
                    landType,
                    irrigatedArea,
                    nonIrrigatedArea,
                    area,
                    irrigationSources,
                    txtlandContainertotal.getText().toString(),
                    "", // crop_income_total
                    "", // total_livestock_inc
                    mobile_number
            );


        }

       // showAlert("Success", "All land records saved!");
    }

    // Helper method to show AlertDialog
    private void showAlert(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }



    private Double parseNullableDouble(String value) {
        try {
            return value.isEmpty() ? null : Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }


    private void insertBaselineSurveySample() {
        // Call your insert method from DBHelper

        // Check Step 1 - Baseline Survey
        if (!validateBaselineSurvey()) {
            return; // Stop here if failed
        }
        flg1 = true;

// Check Step 2 - Household
        if (!validateHousehold()) {
            return;
        }
        flg2 = true;

// Check Step 3 - Land
        if (!validateLandAllLandRows()) {
            return;
        }
        flg3 = true;

// Check Step 4 - Water Harvesting Structure
        if (!validasaveWaterHarvestingStructures()) {
            return;
        }
        flg4 = true;

// Check Step 5 - Upload Document
        if (!validateUploaddocument()) {
            return;
        }
        flg5 = true;

// Check Step 6 - Technical Facility
        if (!validateWHSSavetechnicalfacility()) {
            return;
        }
        flg6 = true;

// If all passed
        if (!validateWaterUserGroups()) {
            return;
        }
        flg7= true;


        // ✅ STEP 4 - Check all flags
        if (flg1 && flg2 && flg3 && flg4 && flg5 && flg6 && flg7) {
            // Only now save everything
            ProjectItem selected = (ProjectItem) spinnerProject.getSelectedItem();
            int projectId = selected.getId();
            String mobile_number = edittextmobilenumber.getText().toString().trim();
            String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            //  ProjectItem selected = (ProjectItem) spinnerProject.getSelectedItem();
            // int projectId = selected.getId();
            String projectName = selected.getName();
            UnitItem selectedUnit = (UnitItem) spinner_unit.getSelectedItem();
            int unitId = selectedUnit.getId();
            String unitName = selectedUnit.getName();
            StateItem selectedState = (StateItem) spinner_state.getSelectedItem();
            int stateId = selectedState.getId();
            String stateName = selectedState.getName();
            DistrictItem selectedDistrict = (DistrictItem) spDistrict.getSelectedItem();
            int districtId = selectedDistrict.getId();
            String districtName = selectedDistrict.getName();

            SpinnerItem selectedBlock = (SpinnerItem) spBlock.getSelectedItem();
            long blockId = selectedBlock.getId();
            String blockName = selectedBlock.getName();
            SpinnerItempanchayat selectedPanchayat = (SpinnerItempanchayat) spPanchayat.getSelectedItem();
            long panchayatId = selectedPanchayat.getId();
            String panchayatName = selectedPanchayat.getName();

            VillageItem selectedVillage = (VillageItem) spVillage.getSelectedItem();
            long villageId = selectedVillage.getId();
            String villageName = selectedVillage.getName();

            ProjectTypeItem projectType = (ProjectTypeItem) spProjectType.getSelectedItem();
            int projectTypeId = projectType.getId();
            String projectTypeName = projectType.getName();

            if (projectId == 0) {
                Savevalidationrequired("Please select project name.");
                return;
            }

            if (unitId == 0) {
                Savevalidationrequired("Please select name of TSF Oprational Area/Unit.");
                return;
            }

            if (stateId == 0) {
                Savevalidationrequired("Please select state name.");
                return;
            }

            if(editTextDate.getText().toString() == null || editTextDate.getText().toString().isEmpty()){
                Savevalidationrequired("Please select date of survey.");
                return;
            }

            if(year_baseline.getSelectedItem().toString() == null || year_baseline.getSelectedItem().toString().isEmpty()){
                Savevalidationrequired("Please select year of baseline survey.");
                return;
            }

            if(districtId == 0){
                Savevalidationrequired("Please select district name.");
                return;
            }
            if(blockId == 0){
                Savevalidationrequired("Please select block name.");
                return;

            }
            if(panchayatId == 0){
                Savevalidationrequired("Please select panchayat name.");
                return;
            }
            if(villageId == 0){
                Savevalidationrequired("Please Select Village name");
                return;

            }
            if(projectTypeId == 0){
                Savevalidationrequired("Please select project type.");
                return;

            }
            if(edittextnameofrespondent.getText().toString() == null || edittextnameofrespondent.getText().toString().isEmpty()){
                Savevalidationrequired("Please enter name of respondent.");
                return;

            }
            if(edittextmobilenumber.getText().toString() == null || edittextmobilenumber.getText().toString().isEmpty()){
                Savevalidationrequired("Please enter mobile number.");
                return;
            }

            if(isRespondentphoto == false){
                Savevalidationrequired("Please upload respondent photo.");
                return;

            }
            else {
                try {

                    String dateOfSurvey = editTextDate.getText().toString();
                    BaselineYearItem selectedYear = (BaselineYearItem) year_baseline.getSelectedItem();
                    int financialYearId = selectedYear.getYearId();  // e.g., 1, 2, 3, etc.
                    String selectedLabel = selectedYear.getDisplayName(); // e.g., "2025-26"
                    long panchayatid = selectedPanchayat.getId();
                    long villageid = selectedVillage.getId();

                    // 📝 Insert into SQLite
                    long rowId = dbHelper.insertBaselineSurvey(
                            projectId,
                            projectTypeId,
                            unitId,
                            financialYearId,
                            dateOfSurvey,
                            edittextnameofrespondent.getText().toString(),
                            edittextmobilenumber.getText().toString(),
                            edittextmobilenumberalertmobileno.getText().toString(),
                            photoBytesrepoindent, // BLOB
                            stateId,
                            districtId,
                            (int) blockId,
                            panchayatid,
                            villageid,
                            0.0, // total
                            getCurrentDateTime(), // created_at
                            getCurrentDateTime()  // updated_at
                    );

                    if (rowId > 0) {
                       // Savevalidationrequiredbasline("Baseline survey saved successfully!");
                        // clearForm();
                    } else {
                       // Savevalidationrequired("Failed to save data!");
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    Savevalidationrequired( e.getMessage());
                    // Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }

                householdList.clear();
                for (int i = 0; i < familyContainer.getChildCount(); i++) {
                    View row = familyContainer.getChildAt(i);

                    EditText nameEdit = row.findViewById(R.id.editTextName);
                    EditText ageEdit = row.findViewById(R.id.editTextAge);
                    Spinner genderSpinner = row.findViewById(R.id.spinnerGender);
                    Spinner categorySpinner = row.findViewById(R.id.spinnerCategory);
                    Spinner educationSpinner = row.findViewById(R.id.spinnerEducation);

                    String name = nameEdit.getText().toString().trim();
                    String ageStr = ageEdit.getText().toString().trim();
                    String gender = genderSpinner.getSelectedItem().toString();
                    String category = categorySpinner.getSelectedItem().toString();
                    String education = educationSpinner.getSelectedItem().toString();

                    // Validation
                    if (name.isEmpty()) {
                        showAlert("Error !!", "Please enter Name  " + (i + 1));
                        nameEdit.requestFocus();
                        return;
                    }

                    if (ageStr.isEmpty()) {
                        showAlert("Error !!", "Please enter Age " + (i + 1));
                        ageEdit.requestFocus();
                        return;
                    }

                    int age;
                    try {
                        age = Integer.parseInt(ageStr);
                        if (age <= 0) {
                            showAlert("Error !!", "Please enter a valid Age  " + (i + 1));
                            ageEdit.requestFocus();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        showAlert("Error !!", "Invalid Age format " + (i + 1));
                        ageEdit.requestFocus();
                        return;
                    }

                    if (gender.equals("--Select Gender--")) {
                        showAlert("Error !!", "Please select Gender " + (i + 1));
                        genderSpinner.requestFocus();
                        return;
                    }

                    if (category.equals("--Select Category--")) {
                        showAlert("Error !!", "Please select Category  " + (i + 1));
                        categorySpinner.requestFocus();
                        return;
                    }

                    if (education.equals("--Select Education--")) {
                        showAlert("Error !!", "Please select Education " + (i + 1));
                        educationSpinner.requestFocus();
                        return;

                    }

                    householdList.add(new HouseholdMember(name, age, gender, category, education));



                }

// Save all members to DB
                for (HouseholdMember member : householdList) {
                    dbHelper.insertHousehold(
                            member.name,
                            member.age,
                            member.gender,
                            member.category,
                            member.education,
                            projectId,
                            mobile_number,
                            createdAt
                    );
                }

// Success message
                saveAllLandRows(projectId,mobile_number);
                saveWaterHarvestingStructures(projectId,mobile_number);
                Uploaddocument(projectId,mobile_number);
                WHSSavetechnicalfacility(projectId,mobile_number);
                saveWaterUserGroups(projectId,mobile_number);


                showAlertsave("Success", "All data saved successfully!");
                Intent intent = new Intent(getApplicationContext(), Homedashbord.class);
                startActivity(intent);
                finish();
        }

        }

    }

    private void showAlertsave(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false) // user must press OK
                .setPositiveButton("OK", (dialog, which) -> {
                    // 👇 Navigate to home screen on OK
                    Intent intent = new Intent(getApplicationContext(), Homedashbord.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish(); // close current activity
                })
                .show();
    }


    private boolean validateWaterUserGroups() {
        for (int i = 0; i < rowViews.size(); i++) {
            View row = rowViews.get(i);

            EditText etName = row.findViewById(R.id.etName);
            Spinner spCategory = row.findViewById(R.id.spCategory);
            EditText etPlotNo = row.findViewById(R.id.etPlotNo);
            EditText etLandArea = row.findViewById(R.id.etLandArea);
            EditText etIrrigation = row.findViewById(R.id.etIrrigation);

            String name = etName.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString().trim();
            String plotKhata = etPlotNo.getText().toString().trim();
            String landAreaStr = etLandArea.getText().toString().trim();
            String irrigationStr = etIrrigation.getText().toString().trim();

            // Validation for required fields
            if (name.isEmpty()) {
                showAlert("Error !!", "Enter Name " + (i + 1));
                etName.requestFocus();
                return false;
            }

            if (category.equals("--Select Category--")) {
                showAlert("Error !!", "Select Category " + (i + 1));
                spCategory.requestFocus();
                return false;
            }

            if (plotKhata.isEmpty()) {
                showAlert("Error !!", "Enter Plot/Khata No " + (i + 1));
                etPlotNo.requestFocus();
                return false;
            }

            // Handle nullable doubles safely
            try {
                if (!landAreaStr.isEmpty()) {
                    Double.parseDouble(landAreaStr);
                }
            } catch (NumberFormatException e) {
                showAlert("Error !!", "Invalid Land Area " + (i + 1));
                etLandArea.requestFocus();
                return false;
            }

            try {
                if (!irrigationStr.isEmpty()) {
                    Double.parseDouble(irrigationStr);
                }
            } catch (NumberFormatException e) {
                showAlert("Error !!", "Invalid Irrigation Area  " + (i + 1));
                etIrrigation.requestFocus();
                return false;
            }
        }

        return true; // ✅ All rows are valid
    }

    private boolean validateWHSSavetechnicalfacility() {

        String catchmentStr = etCatchmentArea.getText().toString().replace("%", "").trim();
        String drainageStr = etDrainageDistance.getText().toString().replace("%", "").trim();
        String landslopStr = edittext_land_slope.getText().toString().replace("%", "").trim();
        String geoLocationStr = edittext_geographical.getText().toString().replace("%", "").trim();
     //   String streamNatureStr = edittext_stream_nature.getText().toString().replace("%", "").trim();
        String hydroLocationStr = edittext_hydro_location.getText().toString().replace("%", "").trim();
        String lulcStr = edittext_lulc.getText().toString().replace("%", "").trim();



        // Validation
        if (catchmentStr.isEmpty()) {
            showAlert("Error !!", "Enter Catchment Area");
            etCatchmentArea.requestFocus();
            return false;
        }
        if (drainageStr.isEmpty()) {
            showAlert("Error !!", "Enter Distance From Drainage");
            etDrainageDistance.requestFocus();
            return false;
        }
        if (landslopStr.isEmpty()) {
            showAlert("Error !!", "Enter Land Slope");
            edittext_land_slope.requestFocus();
            return false;
        }
        if (geoLocationStr.isEmpty()) {
            showAlert("Error !!", "Enter Geographical Location");
            edittext_geographical.requestFocus();
            return false;
        }
//        if (streamNatureStr.isEmpty()) {
//            showAlert("Error !!", "Enter Stream Nature");
//            edittext_stream_nature.requestFocus();
//            return false;
//        }
        if (hydroLocationStr.isEmpty()) {
            showAlert("Error !!", "Enter Hydro Location");
            edittext_hydro_location.requestFocus();
            return false;
        }
        if (lulcStr.isEmpty()) {
            showAlert("Error !!", "Enter LULC");
            edittext_lulc.requestFocus();
            return false;
        }

        return true; // ✅ All fields are valid
    }


    private boolean validateUploaddocument() {
        if (beneficiaryAgreement == null) {
            showAlert("Error !!", "Please upload Beneficiary Agreement document");
            return false;
        }

        if (khataDocument == null) {
            showAlert("Error !!", "Please upload Khata document");
            return false;
        }

        if (otherDocument == null) {
            showAlert("Error !!", "Please upload Other document");
            return false;
        }

        return true; // ✅ All documents are uploaded
    }


    private boolean validasaveWaterHarvestingStructures() {
        EditText edittext_type_of_structure = findViewById(R.id.edittext_type_of_structure);
        EditText editTextLength = findViewById(R.id.edittext_length);
        EditText editTextWidth = findViewById(R.id.edittext_width);
        EditText editTextDepth = findViewById(R.id.edittext_depth);
        EditText editTextLatitude = findViewById(R.id.edittext_latitude);
        EditText editTextLongitude = findViewById(R.id.edittext_longitude);
        ImageView imageView = findViewById(R.id.waterbodygeotagphoto);

        String typeofstructure = edittext_type_of_structure.getText().toString().trim();
        String lengthStr = editTextLength.getText().toString().trim();
        String widthStr = editTextWidth.getText().toString().trim();
        String depthStr = editTextDepth.getText().toString().trim();
        String latitudeStr = editTextLatitude.getText().toString().trim();
        String longitudeStr = editTextLongitude.getText().toString().trim();

        // Validation with AlertDialog
        if (typeofstructure.isEmpty()) {
            showAlert("Error !!", "Enter Type of Structure");
            edittext_type_of_structure.requestFocus();
            return false;
        }
        if (lengthStr.isEmpty()) {
            showAlert("Error !!", "Enter Length");
            editTextLength.requestFocus();
            return false;
        }
        if (widthStr.isEmpty()) {
            showAlert("Error !!", "Enter Width");
            editTextWidth.requestFocus();
            return false;
        }
        if (depthStr.isEmpty()) {
            showAlert("Error !!", "Enter Depth");
            editTextDepth.requestFocus();
            return false;
        }
        if (latitudeStr.isEmpty()) {
            showAlert("Error !!", "Enter Latitude");
            editTextLatitude.requestFocus();
            return false;
        }
        if (longitudeStr.isEmpty()) {
            showAlert("Error !!", "Enter Longitude");
            editTextLongitude.requestFocus();
            return false;
        }
        if (!isRespondentphotogeotag) {
            showAlert("Error !!", "Please capture or select a geotag photo");
            return false;
        }

        return true; // All validations passed
    }


    private boolean validateLandAllLandRows() {
        int count = landContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = landContainer.getChildAt(i);

            EditText editTextKhataNumber = row.findViewById(R.id.editTextKhataNumber);
            EditText totalAreaEditText = row.findViewById(R.id.editTextTotalArea);
            EditText irrigatedAreaEditText = row.findViewById(R.id.editTextIrrigatedArea);
            EditText nonIrrigatedAreaEditText = row.findViewById(R.id.editTextNonIrrigatedArea);
            Spinner spinnerWaterSources = row.findViewById(R.id.spinnerWaterSources);
            Spinner spinnerLandType = row.findViewById(R.id.spinnerlandtype);

            String plotKhata = editTextKhataNumber.getText().toString().trim();
            String totalAreaStr = totalAreaEditText.getText().toString().trim();
            String irrigatedAreaStr = irrigatedAreaEditText.getText().toString().trim();
            String nonIrrigatedAreaStr = nonIrrigatedAreaEditText.getText().toString().trim();
            String irrigationSources = spinnerWaterSources.getSelectedItem().toString();
            String landType = spinnerLandType.getSelectedItem().toString();

            if (plotKhata.isEmpty()) {
                showAlert("Error !!", "Enter Khata Number " + (i + 1));
                editTextKhataNumber.requestFocus();
                return false;
            }
            if (totalAreaStr.isEmpty()) {
                showAlert("Error !!", "Enter Total Area  " + (i + 1));
                totalAreaEditText.requestFocus();
                return false;
            }
            if (irrigatedAreaStr.isEmpty()) {
                showAlert("Error !!", "Enter Irrigated Area  " + (i + 1));
                irrigatedAreaEditText.requestFocus();
                return false;
            }
            if (nonIrrigatedAreaStr.isEmpty()) {
                showAlert("Error !!", "Enter Non-Irrigated Area  " + (i + 1));
                nonIrrigatedAreaEditText.requestFocus();
                return false;
            }
            if (landType.equals("--Select Land Type--")) {
                showAlert("Error !!", "Select Land Type  " + (i + 1));
                spinnerLandType.requestFocus();
                return false;
            }
            if (irrigationSources.equals("--Select Water Source--")) {
                showAlert("Error !!", "Select Water Source  " + (i + 1));
                spinnerWaterSources.requestFocus();
                return false;
            }
        }
        return true;
    }
    private boolean validateHousehold() {
        householdList.clear();

        for (int i = 0; i < familyContainer.getChildCount(); i++) {
            View row = familyContainer.getChildAt(i);

            EditText nameEdit = row.findViewById(R.id.editTextName);
            EditText ageEdit = row.findViewById(R.id.editTextAge);
            Spinner genderSpinner = row.findViewById(R.id.spinnerGender);
            Spinner categorySpinner = row.findViewById(R.id.spinnerCategory);
            Spinner educationSpinner = row.findViewById(R.id.spinnerEducation);

            String name = nameEdit.getText().toString().trim();
            String ageStr = ageEdit.getText().toString().trim();
            String gender = genderSpinner.getSelectedItem().toString();
            String category = categorySpinner.getSelectedItem().toString();
            String education = educationSpinner.getSelectedItem().toString();

            // Validation checks
            if (name.isEmpty()) {
                showAlert("Error !!", "Please enter Name " + (i + 1));
                nameEdit.requestFocus();
                return false;
            }

            if (ageStr.isEmpty()) {
                showAlert("Error !!", "Please enter Age " + (i + 1));
                ageEdit.requestFocus();
                return false;
            }

            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0) {
                    showAlert("Error !!", "Please enter a valid Age" + (i + 1));
                    ageEdit.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showAlert("Error !!", "Invalid Age format " + (i + 1));
                ageEdit.requestFocus();
                return false;
            }

            if (gender.equals("--Select Gender--")) {
                showAlert("Error !!", "Please select Gender " + (i + 1));
                genderSpinner.requestFocus();
                return false;
            }

            if (category.equals("--Select Category--")) {
                showAlert("Error !!", "Please select Category " + (i + 1));
                categorySpinner.requestFocus();
                return false;
            }

            if (education.equals("--Select Education--")) {
                showAlert("Error !!", "Please select Education " + (i + 1));
                educationSpinner.requestFocus();
                return false;
            }

            // Add to list if valid
            householdList.add(new HouseholdMember(name, age, gender, category, education));
        }

        return true; // ✅ All rows valid
    }

    private boolean validateBaselineSurvey() {
        ProjectItem selected = (ProjectItem) spinnerProject.getSelectedItem();
        int projectId = selected.getId();

        String mobile_number = edittextmobilenumber.getText().toString().trim();
        String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        UnitItem selectedUnit = (UnitItem) spinner_unit.getSelectedItem();
        int unitId = selectedUnit.getId();

        StateItem selectedState = (StateItem) spinner_state.getSelectedItem();
        int stateId = selectedState.getId();

        DistrictItem selectedDistrict = (DistrictItem) spDistrict.getSelectedItem();
        int districtId = selectedDistrict.getId();

        SpinnerItem selectedBlock = (SpinnerItem) spBlock.getSelectedItem();
        long blockId = selectedBlock.getId();

        SpinnerItempanchayat selectedPanchayat = (SpinnerItempanchayat) spPanchayat.getSelectedItem();
        long panchayatId = selectedPanchayat.getId();

        VillageItem selectedVillage = (VillageItem) spVillage.getSelectedItem();
        long villageId = selectedVillage.getId();

        ProjectTypeItem projectType = (ProjectTypeItem) spProjectType.getSelectedItem();
        int projectTypeId = projectType.getId();

        // VALIDATIONS
        if (projectId == 0) { Savevalidationrequired("Error !! Please select project name."); return false; }
        if (unitId == 0) { Savevalidationrequired("Error !! Please select TSF Operational Area/Unit."); return false; }
        if (stateId == 0) { Savevalidationrequired("Error !! Please select state name."); return false; }
        if (editTextDate.getText().toString().isEmpty()) { Savevalidationrequired("Error !! Please select date of survey."); return false; }
        if (year_baseline.getSelectedItem() == null || year_baseline.getSelectedItem().toString().isEmpty()) { Savevalidationrequired("Error !! Please select year of baseline survey."); return false; }
        if (districtId == 0) { Savevalidationrequired("Error !! Please select district name."); return false; }
        if (blockId == 0) { Savevalidationrequired("Error !! Please select block name."); return false; }
        if (panchayatId == 0) { Savevalidationrequired("Error !! Please select panchayat name."); return false; }
        if (villageId == 0) { Savevalidationrequired("Error !! Please select village name."); return false; }
        if (projectTypeId == 0) { Savevalidationrequired("Error !! Please select project type."); return false; }
        if (edittextnameofrespondent.getText().toString().isEmpty()) { Savevalidationrequired("Error !! Please enter name of respondent."); return false; }
        if (mobile_number.isEmpty()) { Savevalidationrequired("Error !! Please enter mobile number."); return false; }
        if (!isRespondentphoto) { Savevalidationrequired("Error !! Please upload respondent photo."); return false; }

        return true; // ✅ All validations passed
    }
    private String getCurrentDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }
    private void Savevalidationrequired(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error !! ")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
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
    private void AnnualIncomeenterpricecalculation(EditText etTotalNetIncomeBusiness) {
        EditText etAnnualIncomeMicro = findViewById(R.id.AnnualIncomemicroenterprise); // ID from your layout

        if (etAnnualIncomeMicro == null) return;
        double businessIncome = parseDouble(etTotalNetIncomeBusiness.getText().toString().trim());

        etAnnualIncomeMicro.setText(String.format(Locale.getDefault(), "%.2f", businessIncome));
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

    private void Totalcalculation(EditText etAnnualIncomeAg, EditText etAnnualIncomeMicro, EditText etAnnualIncomeWage) {
        double Totalagincome = parseDouble(etAnnualIncomeAg.getText().toString());
        double totallivestock = parseDouble(etAnnualIncomeMicro.getText().toString());
        double totalwage = parseDouble(etAnnualIncomeWage.getText().toString());
        double total = Totalagincome + totallivestock + totalwage;
        etTotalFinalIncome.setText(String.format(Locale.getDefault(), "%.2f", total));


    }

    private void calculatetotalAGincome(EditText etTotalNetIncome, EditText etTotalNetIncomeStock,
                                        EditText etTotalNetIncomeallied, EditText etGrandTotalAgIncome) {

        double crop = parseDouble(etTotalNetIncome.getText().toString());
        double livestock = parseDouble(etTotalNetIncomeStock.getText().toString());
        double allied = parseDouble(etTotalNetIncomeallied.getText().toString());

        double total = crop + livestock + allied;

        etGrandTotalAgIncome.setText(String.format(Locale.getDefault(), "%.2f", total));
    }


    private void addIncomeWatcher(EditText etDays, EditText etMembers, EditText etResult) {
        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            public void afterTextChanged(Editable s) {
                calculateIndividualIncome(etDays, etMembers, etResult);
                calculateTotalIncome();
            }
        };
        etDays.addTextChangedListener(watcher);
        etMembers.addTextChangedListener(watcher);
    }


    private void calculateIndividualIncome(EditText etDays, EditText etMembers, EditText etResult) {
        try {
            double days = parseDouble(etDays.getText().toString());
            double members = parseDouble(etMembers.getText().toString());
            double income = days * members; // You can multiply with wage if you want
            etResult.setText(String.format(Locale.getDefault(), "%.2f", income));
        } catch (Exception e) {
            etResult.setText("0.00");
        }
    }

    private void calculateTotalIncome() {
        double total = 0;
        total += getIncome(etAnnualIncomeAg);
        total += getIncome(etAnnualIncomeMicro);
        total += getIncome(etAnnualIncomeWage);
        etTotalFinalIncome.setText(String.format(Locale.getDefault(), "%.2f", total));
    }

    private double getIncome(EditText et) {
        try {
            return parseDouble(et.getText().toString());
        } catch (Exception e) {
            return 0;
        }
    }


private void calculateSlopeResult() {
    String selectedLandSlope = spLandSlope.getSelectedItem().toString();
    String selectedGeoLocation = spGeoLocation.getSelectedItem().toString();
    //String selectedStreamNature = spStreamNature.getSelectedItem().toString();

    String selectedStreamNature = "NA";
    String selectedLULC = spLULC.getSelectedItem().toString();

    // Stream Nature (if you want to show score separately)
    double StreamNaturetemp = 0.0;

   // edittext_stream_nature.setText(String.format(Locale.getDefault(), "%.2f%%", StreamNaturetemp));

    // Geo Location
    double geoLocationScore = 0.0;
    if (selectedGeoLocation.equals("Low Land")) {
        geoLocationScore = 15.0;
    } else if (selectedGeoLocation.equals("Mid Land")) {
        geoLocationScore = 7.5;
    }
    edittext_geographical.setText(String.format(Locale.getDefault(), "%.2f%%", geoLocationScore));

    // ✅ DO NOT reset hydro location here
    double hydroLocation = parseDoubleOrZero(edittext_hydro_location.getText().toString());

    // LULC
    edittext_lulc = findViewById(R.id.edittext_lulc);
    double lulccalculation = selectedLULC.equals("Agricultural Land") ? 15.0 : 0.0;
    edittext_lulc.setText(String.format(Locale.getDefault(), "%.2f%%", lulccalculation));

    // Land Slope
    double landSlopeValue = 0;
    if (!selectedLandSlope.contains("Select")) {
        try {
            double slope = Double.parseDouble(selectedLandSlope.replace("%", "").trim());
            if (slope < 2.0) {
                landSlopeValue = 20.0;
            } else if (slope <= 5.0) {
                landSlopeValue = 10.0;
            }
        } catch (NumberFormatException ignored) {}
    }
    edittext_land_slope.setText(String.format(Locale.getDefault(), "%.2f%%", landSlopeValue));

    // Catchment & Drainage
    double catchmentArea = parseDoubleOrZero(edittext_catchment_area.getText().toString());
    double drainageDistance = parseDoubleOrZero(edittext_drainage_distance.getText().toString());

    // Total Score
//    double totalScore = catchmentArea + drainageDistance + landSlopeValue +
//            geoLocationScore + StreamNaturetemp + hydroLocation + lulccalculation;
//
//    tvScore.setText(String.format("Total Score: %.2f %%", totalScore));

    double totalScore = catchmentArea + drainageDistance + landSlopeValue +
            geoLocationScore + StreamNaturetemp + hydroLocation + lulccalculation;

    tvScore.setText(String.format("Total Score: %.2f %%", totalScore));

// ✅ Conditional color change
    if (totalScore > 75) {
        tvScore.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
    } else {
        tvScore.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
    }

}


    private double parseDoubleOrZero(String value) {
        try {
            return Double.parseDouble(value.trim().replace("%", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void getLocationAndCapturePhoto(EditText latitude, EditText longitude, ImageView photoView) {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lng = location.getLongitude();
                        latitude.setText(String.valueOf(lat));
                        longitude.setText(String.valueOf(lng));
                    } else {
                        Toast.makeText(this, "Unable to get location.", Toast.LENGTH_SHORT).show();
                    }

                    // Now open camera
                    dispatchTakePictureIntent(photoView);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to get location.", Toast.LENGTH_SHORT).show());
    }

    private void dispatchTakePictureIntent(ImageView imageView) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            photoFilegeotag = createImageFile();
//            photoUrigeotag = FileProvider.getUriForFile(getApplicationContext(), getPackageName() + ".provider", photoFilegeotag);

            photoUrigeotag = FileProvider.getUriForFile(
                    getApplicationContext(),
                    "com.tatasteel.tsfwatershed.fileprovider",
                    photoFilegeotag
            );
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUrigeotag);
            startActivityForResult(intent, REQUEST_IMAGE_CAPTUREGEO);
            //imageView.setImageURI(photoUrigeotag);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void selectPdf(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select PDF"), requestCode);
    }
    private void addWaterUserRow() {
        View row = getLayoutInflater().inflate(R.layout.water_user_row, null);
        EditText etName = row.findViewById(R.id.etName);
        Spinner spCategory = row.findViewById(R.id.spCategory);
        EditText etLandArea = row.findViewById(R.id.etLandArea);
        EditText etIrrigation = row.findViewById(R.id.etIrrigation);

        ImageButton btnRemoveRow = row.findViewById(R.id.btnRemoveRow);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"--Select Category--", "SC", "ST", "OBC", "General"});
        spCategory.setAdapter(adapter);

        // 👉 Set default value for etName if it's the first row
        if (!isFirstFamilyMembergroup) {
            addusergroup = etName; // ✅ Save reference
            isFirstFamilyMembergroup = true;
        }

        // Listen for Land Area change to update total
        etLandArea.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { calculateTotalwatergroup(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        etIrrigation.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { calculateTotalwatergroup(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        layoutRows.addView(row);
        rowViews.add(row);
        btnRemoveRow.setOnClickListener(v -> {
            layoutRows.removeView(row);
            rowViews.remove(row);
            calculateTotalwatergroup(); // recalculate after removal
        });

    }

    private void calculateTotalwatergroup() {
        double total = 0.0;

        for (View row : rowViews) {
            EditText etLandArea = row.findViewById(R.id.etLandArea);
            EditText etIrrigation = row.findViewById(R.id.etIrrigation);

            String landVal = etLandArea.getText().toString().trim();
            String irrigationVal = etIrrigation.getText().toString().trim();

            double land = 0;
            double irrigation = 0;

            try {
                if (!landVal.isEmpty()) {
                    land = parseDouble(landVal);
                }
                if (!irrigationVal.isEmpty()) {
                    irrigation = parseDouble(irrigationVal);
                }

                // Land Area minus Irrigation Area
                double difference = land;

                if (difference > 0) {
                    total += difference;
                }

            } catch (NumberFormatException ignored) {
            }
        }

        etTotalLand.setText(String.format(Locale.getDefault(), "%.2f", total));
    }
    private void setSpinnerValues(Spinner spinner, String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values);
        spinner.setAdapter(adapter);
    }





    private File createImageFile() throws IOException {
      //  String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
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


    private void openCamera() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/png", "image/jpeg"});
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Image"), 101);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            respondentphoto.setImageURI(imageUri);
            // Optional: check MIME type again
            ContentResolver cR = getContentResolver();
            String mime = cR.getType(imageUri);
            isRespondentphoto = true;
             photoBytesrepoindent = convertImageToBytesRepondent(imageUri);


            if (mime != null && (mime.equals("image/png") || mime.equals("image/jpeg"))) {
                uploadFile(imageUri);  // Call your upload function
            } else {
                Toast.makeText(this, "Only PNG or JPEG files are allowed", Toast.LENGTH_SHORT).show();
            }

        }
        if (requestCode == REQUEST_IMAGE_CAPTUREGEO && resultCode == RESULT_OK) {
            if (photoUrigeotag != null) {
                waterbodygeotagphoto.setImageURI(photoUrigeotag);
                photoBytegeotag = convertImageToBytesRepondent(photoUrigeotag);
                isRespondentphotogeotag= true;


            } else {
               // Toast.makeText(this, "Failed to load captured image", Toast.LENGTH_SHORT).show();
            }
        }

        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri pdfUri = data.getData();
            String fileName = getFileNamepdf(pdfUri);

            switch (requestCode) {
                case REQUEST_CODE_AGREEMENT:
                    tvAgreementFileName.setText(fileName);
                    beneficiaryAgreement = getBytesFromUri(pdfUri);
                    break;
                case REQUEST_CODE_KHATA:
                    tvKhataFileName.setText(fileName);
                    khataDocument = getBytesFromUri(pdfUri);
                    break;
                case REQUEST_CODE_OTHER:
                    tvOtherFileName.setText(fileName);
                    otherDocument = getBytesFromUri(pdfUri);
                    break;
            }
        }


    }

    private byte[] getBytesFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];

            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }

            return byteBuffer.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


//    private byte[] convertImageToBytesRepondent(Uri uri) {
//            try {
//                InputStream inputStream = getContentResolver().openInputStream(uri);
//                ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
//
//                int bufferSize = 1024;
//                byte[] buffer = new byte[bufferSize];
//
//                int len;
//                while ((len = inputStream.read(buffer)) != -1) {
//                    byteBuffer.write(buffer, 0, len);
//                }
//
//                return byteBuffer.toByteArray();
//            } catch (IOException e) {
//                e.printStackTrace();
//                return null;
//            }
//        }


    private byte[] convertImageToBytesRepondent(Uri uri) {
        try {
            // Load bitmap from URI
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            if (bitmap == null) {
                return null;
            }

            return compressImageToUnder500KB(bitmap);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private byte[] compressImageToUnder500KB(Bitmap bitmap) {

        int MAX_SIZE = 500 * 1024;   // 500 KB
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int quality = 100;

        // Step 1 - Compress quality
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

        while (baos.size() > MAX_SIZE && quality > 20) {
            baos.reset();
            quality -= 10;
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        // Step 2 - Resize image if still large
        while (baos.size() > MAX_SIZE) {

            int newWidth = (int) (bitmap.getWidth() * 0.8);
            int newHeight = (int) (bitmap.getHeight() * 0.8);

            if (newWidth < 500 || newHeight < 500) break;

            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);

            baos.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        return baos.toByteArray();
    }



    private String getFileNamepdf (Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private void extractGeoTag(String imagePath) {
        try {
            ExifInterface exif = new ExifInterface(imagePath);
            float[] latLong = new float[2];
            if (exif.getLatLong(latLong)) {
                geoInfo.setText("Latitude: " + latLong[0] + ", Longitude: " + latLong[1]);
            } else {
                geoInfo.setText("No GPS info found");
            }
        } catch (IOException e) {
            geoInfo.setText("Failed to read EXIF");
        }
    }
    private void uploadFile(Uri fileUri) {
            try {
                InputStream inputStream = getContentResolver().openInputStream(fileUri);
                byte[] fileData = new byte[inputStream.available()];
                inputStream.read(fileData);
                inputStream.close();
                //String fileName =  fileData; // or get from URI
                String fileName = getFileName(fileUri);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private String getFileNameuploadfile(Uri uri) {
        String result = null;
        if ("content".equals(uri.getScheme())) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void populateSpinner(Spinner spinner, String[] data) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, data);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }



    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof EditText) {
                Rect outRect = new Rect();
                v.getGlobalVisibleRect(outRect);
                if (!outRect.contains((int) ev.getRawX(), (int) ev.getRawY())) {
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }


    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    private void showAlertDialog(String message, String please_disable_gps_mock_location) {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle(message);
        alert.setMessage(please_disable_gps_mock_location);
        alert.setNegativeButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alert.show();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {

    }

    @Override
    public void onConnectionSuspended(int i) {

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

