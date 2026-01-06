package com.tatasteel.tsfwatershed.Postlabel;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.tatasteel.tsfwatershed.Adapter.DataAdapterofflinedataaddmember;
import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.Model.BaselineModelGroupdetail;
import com.tatasteel.tsfwatershed.Prelabeltsf.Addbenfdetails;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.Utility.GetLocation;
import com.tatasteel.tsfwatershed.Utility.GetLocationPOST;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Viewaddmemberdetialwithagridetilas;
import com.tatasteel.tsfwatershed.watersheduserform.Addfielddatacollectionbyemployee;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jspecify.annotations.NonNull;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Addpostlabelbenf extends AppCompatActivity {
    TextView tvBeneficiaryName, tvDimensions, tvVillage, tvPanchayat, tvBlock, tvDistrict, tvProjectType;
    EditText PlotNo;
    EditText etMeasurementDate, etLatitude, etLongitude,postetMeasurementDate;
    LinearLayout layoutRows;
    EditText txtautocalculateav;

    String benfmobilenumber;
    Button btnsave,btnclose;
    String  actiontype;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_PERMISSIONS = 1002;

    private Uri photoUri;
    private ImageView currentImageView;
    private FusedLocationProviderClient fusedLocationClient;

    private double latitude = 0.0, longitude = 0.0;
    private EditText etLatitudepost, etLongitudepost;
    private Button btnGeoTag;
    Button btnEarth,btnInlet,btnMasonryIn,btnMasonryOut,btnDisplay;
    ImageView imgEarth,imgInlet,imgMasonryIn,imgMasonryOut,imgDisplay;
    Button btnaddlayer,btnAddmorestation,btnremovelayer;

    private EditText editChange, edittextbs, editls, editfs, edittexthi, edittextrl, editremarks;

    TextView label;
    Button button;
    ImageView preview;

    private final double DEFAULT_RL = 200.0;

    LinearLayout layersContainer;
    Button btnAddLayer, btnAddRow, btnRemoveLayer;
    int layerCount = 0;
    ArrayList<TableLayout> layerTables = new ArrayList<>();
    EditText etBS, etHI, etRL;
    int stationCounter = 1; // Global variable to track station numbers

    private EditText tvHIHeader; // common HI EditText at top

    private void setupHeader() {
        tvHIHeader = findViewById(R.id.tvHIHeader); // H.I. header field
    }


    private static final int REQUEST_GALLERY_PICK = 2;
    private static final int REQUEST_LOCATION_PERMISSION = 100;
    private Button photoButton;
    private ImageView photoPreview;

    // Use a Map to track which ImageView corresponds to which button click
    private ImageView currentImagePreview;
    private String currentPhotoLabel = "";
    EditText  edittext_length,edittext_width,edittext_depth;
    public EditText   tvBSHeader,tvRLHeader,tvRemarksHeader;

    //Image Global Variable

    private static final int REQUEST_INLET = 101;
    private static final int REQUEST_MASONRY_OUTLET = 102;
    private static final int REQUEST_MASONRY_OUTLET_OUTER = 103;
    private static final int REQUEST_EARTHWORK = 104;
    private static final int REQUEST_DISPLAY_BOARD = 105;
    private Uri photoUrigeotag;
    private File photoFilegeotag;



    // Image Blobs
    // Each photo blob & flag
    private byte[] inletBlob, masonryOutBlob, masonryOuterBlob, earthworkBlob, displayBlob;
    private boolean inletBlobflag = false, masonryOutBlobflag = false, masonryOuterBlobflag = false, earthworkBlobflag = false, displayBlobflag = false;

    // Helpers

    private ImageView currentPreview;
    private String currentLabel = "";
    private File photoFile;
    private static final int REQUEST_IMAGE_CAPTUREGEO = 102;
    Button btngeotagimage;
    LocationManager locManager;
    android.location.LocationListener locListener;
    Location mobileLocation;

    String lon, lat;
    LocationManager locationManager;
    boolean GpsStatus;

    GetLocationPOST gps;
    private GoogleApiClient googleApiClient;
    private final static int REQUEST_CHECK_SETTINGS_GPS = 0x1;
    private final static int REQUEST_ID_MULTIPLE_PERMISSIONS = 0x2;
    private static final int PERMISSION_REQUEST_ID = 100;
    private static final int REQUEST_WRITE_PERMISSION = 200;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_GALLERY = 1002;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_addpostlabelbenf);
        edittext_length =findViewById(R.id.edittext_length);
        edittext_width =findViewById(R.id.edittext_width);
        edittext_depth =findViewById(R.id.edittext_depth);
        etLatitudepost = findViewById(R.id.etLatitudepost);
        etLongitudepost = findViewById(R.id.etLongitudepost);
        btngeotagimage = findViewById(R.id.btngeotagimage);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btngeotagimage.setOnClickListener(v -> getCurrentLocation());


        // Ask location permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        }

        setupRow(R.id.row_earth, "Earthwork Photograph");
        setupRow(R.id.row_inlet, "Inlet Photograph");
        setupRow(R.id.row_masonry_in, "Masonry Outlet (Inner) Photograph");
        setupRow(R.id.row_masonry_out, "Masonry Outlet (Outer) Photograph");
        setupRow(R.id.row_display, "Display Board Photograph");


        etBS = findViewById(R.id.tvBSHeader);
        etHI = findViewById(R.id.tvHIHeader);
        etRL = findViewById(R.id.tvRLHeader);
        etRL.setText("200");
        etRL.setEnabled(false); // make it non-editable

        etBS.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateHI();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        layersContainer = findViewById(R.id.layersContainer);
        btnAddLayer = findViewById(R.id.btnAddLayer);
        btnAddRow = findViewById(R.id.btnAddRow);
        btnRemoveLayer = findViewById(R.id.btnRemoveLayer);

        addNewLayer(); // start with 1st layer

        btnAddLayer.setOnClickListener(v -> addNewLayer());
        btnAddRow.setOnClickListener(v -> addRowToCurrentLayer());
        btnRemoveLayer.setOnClickListener(v -> removeLastLayer());

        // ✅ Check and request permissions
        checkPermissions();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
        }

        // ✅ Button click listeners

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
        postetMeasurementDate = findViewById(R.id.postetMeasurementDate);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        txtautocalculateav = findViewById(R.id.txtautocalculateav);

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
                        Addpostlabelbenf.this,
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


            // BIND (you already have this)
            postetMeasurementDate = findViewById(R.id.postetMeasurementDate);

// ensure clickable in code too
            postetMeasurementDate.setFocusable(false);
            postetMeasurementDate.setClickable(true);

// set current date as default
            Calendar currentCalendar = Calendar.getInstance();
            String todayDate = String.format("%02d-%02d-%04d",
                    currentCalendar.get(Calendar.DAY_OF_MONTH),
                    currentCalendar.get(Calendar.MONTH) + 1,
                    currentCalendar.get(Calendar.YEAR));
            postetMeasurementDate.setText(todayDate);

// set listener (works for both update and non-update flows)
            postetMeasurementDate.setOnClickListener(v -> {
                final Calendar calendar = Calendar.getInstance();

                // If already set, parse existing date
                if (postetMeasurementDate.getText().toString().length() == 10) {
                    String[] parts = postetMeasurementDate.getText().toString().split("-");
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);
                    calendar.set(year, month, day);
                }

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        Addpostlabelbenf.this,
                        (view, year, month, dayOfMonth) -> {
                            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
                            postetMeasurementDate.setText(selectedDate);
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            });

            layoutRows = findViewById(R.id.layoutRows);

            //addDynamicRow();
            loadpostlabeldetails(mobile);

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
                        Addpostlabelbenf.this,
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


            // BIND (you already have this)
            postetMeasurementDate = findViewById(R.id.postetMeasurementDate);

// ensure clickable in code too
            postetMeasurementDate.setFocusable(false);
            postetMeasurementDate.setClickable(true);

// set current date as default
            Calendar currentCalendar = Calendar.getInstance();
            String todayDate = String.format("%02d-%02d-%04d",
                    currentCalendar.get(Calendar.DAY_OF_MONTH),
                    currentCalendar.get(Calendar.MONTH) + 1,
                    currentCalendar.get(Calendar.YEAR));
            postetMeasurementDate.setText(todayDate);

// set listener (works for both update and non-update flows)
            postetMeasurementDate.setOnClickListener(v -> {
                final Calendar calendar = Calendar.getInstance();

                // If already set, parse existing date
                if (postetMeasurementDate.getText().toString().length() == 10) {
                    String[] parts = postetMeasurementDate.getText().toString().split("-");
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);
                    calendar.set(year, month, day);
                }

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        Addpostlabelbenf.this,
                        (view, year, month, dayOfMonth) -> {
                            String selectedDate = String.format("%02d-%02d-%04d", dayOfMonth, month + 1, year);
                            postetMeasurementDate.setText(selectedDate);
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            });




            layoutRows = findViewById(R.id.layoutRows);


// Click listener to add new row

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


        btnsave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveDataToDatabase();

            }
        });

    }

    private void loadpostlabeldetails(String mobile) {

        if (mobile == null || mobile.isEmpty()) {
            Toast.makeText(this, "Mobile number required", Toast.LENGTH_SHORT).show();
            return;
        }

        DBHelper dbHelper = new DBHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT * FROM PostWorkMeasurement WHERE mobile_number = ? LIMIT 1";
        Cursor cursor = db.rawQuery(sql, new String[]{mobile});

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {

                    // ---------------- GET DATA SAFELY ----------------
                    String measurementDate = safeGetString(cursor, "measurement_date");
                    String lat = safeGetString(cursor, "lat");
                    String lon = safeGetString(cursor, "long");
                    String length = safeGetString(cursor, "length");
                    String width = safeGetString(cursor, "width");
                    String height = safeGetString(cursor, "height");
                    String postLabel = safeGetString(cursor, "post_label");

                    // ------ BS / HI / RL (NOW CORRECT & SAFE) ------
                    String bs = safeGetString(cursor, "bs");
                    String hi = safeGetString(cursor, "hi");
                    String rl = safeGetString(cursor, "rl");

                    int measurementId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));

                    // --------------- SET UI FIELDS ------------------
                    setTextSafe(postetMeasurementDate, measurementDate);
                    setTextSafe(etLatitudepost, lat);
                    setTextSafe(etLongitudepost, lon);
                    setTextSafe(edittext_length, length);
                    setTextSafe(edittext_width, width);
                    setTextSafe(edittext_depth, height);

                    // ---------- SET BS / HI / RL TEXTVIEW ----------
                    setTextSafe(etBS, bs);
                    setTextSafe(etHI, hi);
                    setTextSafe(etRL, rl);

                    // ----------- Load all layers + stations --------
                    loadLayers(measurementId, mobile, postLabel);

                } else {
                    Toast.makeText(this, "No saved data found for this mobile", Toast.LENGTH_SHORT).show();
                }

            } finally {
                cursor.close();
            }
        }
    }

    private void setTextSafe(TextView view, String value) {
        if (view != null) {
            view.setText(value != null ? value : "");
        }
    }



    private void loadLayers(int measurementId, String mobile, String postLabel) {

        layerTables.clear();
        layersContainer.removeAllViews();
        layerCount = 0;

        SQLiteDatabase db = new DBHelper(this).getReadableDatabase();

        // 1️⃣ Fetch all layers
        Cursor cLayer = db.rawQuery(
                "SELECT id, layer_number FROM PostWorkLayer WHERE measurement_id = ? ORDER BY layer_number",
                new String[]{String.valueOf(measurementId)}
        );

        if (cLayer.moveToFirst()) {
            do {
                int layerId = cLayer.getInt(cLayer.getColumnIndexOrThrow("id"));
                int layerNo = cLayer.getInt(cLayer.getColumnIndexOrThrow("layer_number"));

                // Add UI layer
                layerCount++;
                addLayerUI(layerNo);

                // 2️⃣ Fetch stations for this layer
                Cursor cStation = db.rawQuery(
                        "SELECT * FROM PostWorkStation WHERE layer_id = ? AND mobile_number = ? ORDER BY id",
                        new String[]{String.valueOf(layerId), mobile}
                );

                TableLayout table = layerTables.get(layerTables.size() - 1);

                // Fill rows
                int rowIndex = 1;

                if (cStation.moveToFirst()) {
                    do {
                        double chainage = cStation.getDouble(cStation.getColumnIndexOrThrow("chainage"));
                        double isValue = cStation.getDouble(cStation.getColumnIndexOrThrow("is_value"));
                        double rl = cStation.getDouble(cStation.getColumnIndexOrThrow("rl"));
                        String remarks = cStation.getString(cStation.getColumnIndexOrThrow("remarks"));

                        // Create row
                        TableRow row = createRow(rowIndex, table);

                        // Fill values
                        ((EditText) row.getChildAt(1)).setText(String.valueOf(chainage));   // chainage
                        ((EditText) row.getChildAt(2)).setText(String.valueOf(isValue));    // I.S
                        ((EditText) row.getChildAt(6)).setText(String.valueOf(rl));         // R.L
                        ((EditText) row.getChildAt(7)).setText(remarks);                   // remarks

                        // Insert BEFORE Avg row
                        table.addView(row, table.getChildCount() - 1);

                        rowIndex++;
                    } while (cStation.moveToNext());
                }

                cStation.close();

                // Recalculate Average RL
                calculateAverageRL();

            } while (cLayer.moveToNext());
        }

        cLayer.close();
        db.close();
    }




    private void addLayerUI(int layerNo) {

        // Title
        TextView tv = new TextView(this);
        tv.setText(layerNo + getLayerSuffix(layerNo) + " Layer");
        tv.setTextSize(18);
        tv.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        tv.setPadding(8, 15, 8, 5);

        // Table
        TableLayout table = new TableLayout(this);
        table.setStretchAllColumns(true);
        table.setTag("Layer" + layerNo);
        // Only add AVG row (stations will be inserted)
        TableRow avgRow = new TableRow(this);
        TextView lbl = new TextView(this);
        lbl.setText("Average RL:");
        lbl.setGravity(Gravity.END);
        lbl.setPadding(5, 5, 5, 5);

        EditText avgVal = new EditText(this);
        avgVal.setEnabled(false);
        avgVal.setTag("avg" + layerNo);

        avgRow.addView(lbl);
        avgRow.addView(avgVal);
        table.addView(avgRow);

        // Add to container
        layerTables.add(table);
        layersContainer.addView(tv);
        layersContainer.addView(table);
    }


    private String safeGetString(Cursor c, String column) {
        int idx = c.getColumnIndex(column);
        if (idx < 0) return "";
        String s = c.getString(idx);
        return s == null ? "" : s;
    }

    private void saveDataToDatabase() {
        try {
            // ✅ Step 1: Bind all EditTexts
            EditText edittext_length = findViewById(R.id.edittext_length);
            EditText edittext_width = findViewById(R.id.edittext_width);
            EditText edittext_depth = findViewById(R.id.edittext_depth);
            EditText etLatitudepost = findViewById(R.id.etLatitudepost);
            EditText etLongitudepost = findViewById(R.id.etLongitudepost);
            EditText postetMeasurementDate = findViewById(R.id.postetMeasurementDate);

            EditText tvBSHeader = findViewById(R.id.tvBSHeader);
            EditText tvHIHeader = findViewById(R.id.tvHIHeader);
            EditText tvRLHeader = findViewById(R.id.tvRLHeader);
            EditText tvRemarksHeader = findViewById(R.id.tvRemarksHeader);

            // ✅ Null-check to prevent crashes
            if (tvBSHeader == null || tvHIHeader == null || tvRLHeader == null || tvRemarksHeader == null) {
                showAlert(this, "Error !!", "Layout binding failed. Please ensure EditText IDs are correct in XML.");
                return;
            }

            // ✅ Step 2: Extract values
            String measurementDate = postetMeasurementDate.getText().toString().trim();
            String latStr = etLatitudepost.getText().toString().trim();
            String longStr = etLongitudepost.getText().toString().trim();
            String lenStr = edittext_length.getText().toString().trim();
            String widStr = edittext_width.getText().toString().trim();
            String heiStr = edittext_depth.getText().toString().trim();
            String bsStr = tvBSHeader.getText().toString().trim();
            String hiStr = tvHIHeader.getText().toString().trim();
            String rlStr = tvRLHeader.getText().toString().trim();
            String remarksStr = tvRemarksHeader.getText().toString().trim();

            // ✅ Validate mandatory fields
            if (measurementDate.isEmpty() || latStr.isEmpty() || longStr.isEmpty() ||
                    lenStr.isEmpty() || widStr.isEmpty() || heiStr.isEmpty()) {
                showAlert(this, "Error !!", "Please fill all mandatory fields before saving.");
                return;
            }

            // ✅ Step 3: User info from SharedPreferences
            SharedPreferences sharedPreferences = getApplication().getSharedPreferences("UserLoginData", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("user_id", -1);
            String mobile_number = sharedPreferences.getString("mobile", "0");

            // ✅ Step 4: DB operations
            DBHelper dbHelper = new DBHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            // 🧱 1️⃣ Insert into PostWorkMeasurement
            ContentValues measurementValues = new ContentValues();
            measurementValues.put("baseline_id", 1);
            measurementValues.put("measurement_date", postetMeasurementDate.getText().toString());
            measurementValues.put("bs", Double.parseDouble(bsStr));
            measurementValues.put("hi", Double.parseDouble(hiStr));
            measurementValues.put("rl", Double.parseDouble(rlStr));
            measurementValues.put("lat", Double.parseDouble(latStr));
            measurementValues.put("long", Double.parseDouble(longStr));
            measurementValues.put("length", Double.parseDouble(lenStr));
            measurementValues.put("width", Double.parseDouble(widStr));
            measurementValues.put("height", Double.parseDouble(heiStr));
            measurementValues.put("remarks", remarksStr);
            measurementValues.put("user_id", userId);
            measurementValues.put("mobile_number", benfmobilenumber);
            measurementValues.put("inlet_base64", inletBlob);
            measurementValues.put("masonry_outlet_base64", masonryOutBlob);
            measurementValues.put("masonry_outlet_outer_base64", masonryOuterBlob);
            measurementValues.put("earthwork_photograph_base64", earthworkBlob);
            measurementValues.put("display_board_base64", displayBlob);
            measurementValues.put("post_label", "Post Work Measurement");
            measurementValues.put("uploaded", 0);

            long measurementId = db.insert("PostWorkMeasurement", null, measurementValues);
            if (measurementId == -1)
                throw new Exception("Failed to insert main measurement record.");

            // 🧱 2️⃣ Insert Layers
            for (int i = 0; i < layerTables.size(); i++) {
                TableLayout layerTable = layerTables.get(i);
                int layerNumber = i + 1;
                String postLabel = layerNumber + getLayerSuffix(layerNumber) + " Layer";

                ContentValues layerValues = new ContentValues();
                layerValues.put("measurement_id", measurementId);
                layerValues.put("layer_number", layerNumber);
                layerValues.put("mobile_number", benfmobilenumber);
                layerValues.put("post_label", postLabel);

                long layerId = db.insert("PostWorkLayer", null, layerValues);
                Log.d("DB_DEBUG", "Inserted layerId: " + layerId);

                if (layerId == -1)
                    throw new Exception("Failed to insert layer " + layerNumber);


                // 🧱 3️⃣ Insert Stations for each layer
                for (int r = 0; r < layerTable.getChildCount(); r++) {

                    View child = layerTable.getChildAt(r);

                    if (!(child instanceof TableRow)) continue;

                    TableRow row = (TableRow) child;

                    // Skip "Average RL Row"
                    if (row.getChildCount() < 8) continue;

                    try {
                        EditText et_chainage = (EditText) row.getChildAt(1); // chainage
                        EditText et_is       = (EditText) row.getChildAt(3); // IS
                        EditText et_rl       = (EditText) row.getChildAt(6); // RL
                        EditText et_remarks  = (EditText) row.getChildAt(7); // Remarks

                        String chainage = et_chainage.getText().toString().trim();
                        String isVal    = et_is.getText().toString().trim();
                        String rlVal    = et_rl.getText().toString().trim();
                        String remark   = et_remarks.getText().toString().trim();

                        // Insert only if IS & RL have values
                        if (!isVal.isEmpty() && !rlVal.isEmpty()) {

                            ContentValues stationValues = new ContentValues();
                            stationValues.put("layer_id", layerId);
                            stationValues.put("chainage", chainage);
                            stationValues.put("is_value", Double.parseDouble(isVal));
                            stationValues.put("rl", Double.parseDouble(rlVal));
                            stationValues.put("remarks", remark);
                            stationValues.put("mobile_number", benfmobilenumber);
                            stationValues.put("post_label", postLabel);

                            db.insert("PostWorkStation", null, stationValues);
                        }

                    } catch (Exception e) {
                        Log.e("SAVE_STATION_ERROR", "Row Parse Failed: " + e.getMessage());
                    }
                }


            }

            db.setTransactionSuccessful();
            db.endTransaction();
            db.close();

            showAlert(this, "✅ Success", "Data saved successfully!");
            Intent i = new Intent(getApplicationContext(),Listofpostlabelbenf.class);
            startActivity(i);

        } catch (Exception e) {
            showAlert(this, "Error !!", "Something went wrong:\n" + e.getMessage());
        }
    }

    // ✅ Helper function for layer suffix



    private void showAlert(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }



    private void calculateHI() {
        try {
            String bsStr = etBS.getText().toString().trim();
            String rlStr = etRL.getText().toString().trim();

            if (!bsStr.isEmpty() && !rlStr.isEmpty()) {
                double bs = Double.parseDouble(bsStr);
                double rl = Double.parseDouble(rlStr);

                double hi = rl + bs;
                etHI.setText(String.format("%.3f", hi)); // show 3 decimal places
            } else {
                etHI.setText("");
            }
        } catch (NumberFormatException e) {
            etHI.setText("");
        }
    }

    private void addNewLayer() {
        layerCount++;
        // Title
        TextView tv = new TextView(this);
        tv.setText(layerCount + getLayerSuffix(layerCount) + " Layer");
        tv.setTextSize(18);
        tv.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        tv.setPadding(8, 15, 8, 5);

        // Table
        TableLayout table = new TableLayout(this);
        table.setStretchAllColumns(true);
        table.setTag("Layer" + layerCount);

        // Add 2 default rows
        for (int i = 1; i <= 2; i++) {
            table.addView(createRow(i, table));
        }

        // Average Row
        TableRow avgRow = new TableRow(this);
        TextView lbl = new TextView(this);
        lbl.setText("Average RL:");
        lbl.setGravity(Gravity.END);
        lbl.setPadding(5, 5, 5, 5);

        EditText avgVal = new EditText(this);
        avgVal.setEnabled(false);
        avgVal.setTag("avg" + layerCount);

        avgRow.addView(lbl);
        avgRow.addView(avgVal);
        table.addView(avgRow);

        layerTables.add(table);
        layersContainer.addView(tv);
        layersContainer.addView(table);
    }
    private TableRow createRow(int stationNo, TableLayout parentTable) {
        TableRow row = new TableRow(this);
        row.setPadding(4, 4, 4, 4);

        // Station #
        TextView txtStation = new TextView(this);
        txtStation.setText(String.valueOf(stationNo));
        txtStation.setGravity(Gravity.CENTER);
        txtStation.setTextSize(14);
        row.addView(txtStation);

        EditText etchainage = new EditText(this);
        etchainage.setHint("Chainage");
        etchainage.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etchainage.setGravity(Gravity.CENTER);
        etchainage.setText("0"); // ✅ Set default value to 0
        row.addView(etchainage);
        // B.S
        EditText etBS = new EditText(this);
        etBS.setHint("B.S");
        etBS.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etBS.setGravity(Gravity.CENTER);
        etBS.setVisibility(View.GONE);
        row.addView(etBS);

        // I.S
//        EditText etIS = new EditText(this);
//        etIS.setHint("I.S");
//        etRL.setEnabled(true);
//        etIS.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
//        etIS.setGravity(Gravity.CENTER);
//        row.addView(etIS);
        EditText etIS = new EditText(this);
        etIS.setHint("I.S");
        etIS.setEnabled(true);
        etIS.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etIS.setGravity(Gravity.CENTER);

// 🔥 Set width (in DP converted to PX)
        int widthInDp = 80; // ← change size as needed
        float scale = getResources().getDisplayMetrics().density;
        int widthInPx = (int) (widthInDp * scale + 0.5f);

        etIS.setLayoutParams(new TableRow.LayoutParams(widthInPx, TableRow.LayoutParams.WRAP_CONTENT));

        row.addView(etIS);


        // F.S
        EditText etFS = new EditText(this);
        etFS.setHint("F.S");
        etFS.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etFS.setGravity(Gravity.CENTER);
        etFS.setVisibility(View.GONE);
        row.addView(etFS);

        // H.I (auto-set from TBM)
        EditText etHI = new EditText(this);
        etHI.setHint("H.I");
        etHI.setEnabled(false);
        etHI.setVisibility(View.GONE);
        etHI.setGravity(Gravity.CENTER);
        row.addView(etHI);

        // R.L (auto-calc)
        EditText etRL = new EditText(this);
        etRL.setHint("R.L");
        etRL.setEnabled(false);
        etRL.setGravity(Gravity.CENTER);
        row.addView(etRL);

        // Remarks
        EditText remarks = new EditText(this);
        remarks.setHint("Remarks");
        row.addView(remarks);

        // Delete button
        ImageButton btnDelete = new ImageButton(this);
        btnDelete.setImageResource(android.R.drawable.ic_delete);
        btnDelete.setBackgroundColor(Color.TRANSPARENT);
        btnDelete.setOnClickListener(v -> {
            parentTable.removeView(row);
            calculateAverageRL();
        });
        row.addView(btnDelete);

        // --- Calculation Logic ---
        etIS.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String tbmHIVal = ((EditText) findViewById(R.id.tvHIHeader)).getText().toString().trim();
                String isVal = etIS.getText().toString().trim();

                if (!tbmHIVal.isEmpty() && !isVal.isEmpty()) {
                    try {
                        double hi = Double.parseDouble(tbmHIVal);
                        double is = Double.parseDouble(isVal);

                        double rl = hi - is;
                        etRL.setText(String.format("%.3f", rl));

                        calculateAverageRL();
                    } catch (NumberFormatException ignored) {}
                }
            }
        });


        return row;
    }

    private void calculateAverageRL() {
        for (TableLayout table : layerTables) {

            double sum = 0;
            int count = 0;

            int rowCount = table.getChildCount();

            // Skip header row (0) and last row (avg row)
            for (int i = 0; i < rowCount - 1; i++) {

                TableRow row = (TableRow) table.getChildAt(i);

                // R.L is at index 6
                if (row.getChildCount() > 6) {

                    EditText etRL = (EditText) row.getChildAt(6);
                    String val = etRL.getText().toString().trim();

                    if (!val.isEmpty()) {
                        try {
                            sum += Double.parseDouble(val);
                            count++;
                        } catch (Exception ignored) { }
                    }
                }
            }

            double avg = (count > 0) ? (sum / count) : 0;

            // Average row → RL field is index 1 (as per your design)
            TableRow avgRow = (TableRow) table.getChildAt(rowCount - 1);
            EditText avgField = (EditText) avgRow.getChildAt(1);

            avgField.setText(String.format("%.3f", avg));
        }
    }

    private void addRowToCurrentLayer() {
        if (layerTables.isEmpty()) return;
        TableLayout current = layerTables.get(layerTables.size() - 1);
        int currentRowCount = current.getChildCount() - 1; // exclude avg row
        current.addView(createRow(currentRowCount + 1, current), currentRowCount);
    }

    private void removeLastLayer() {
        if (layerTables.isEmpty()) return;
        int lastIndex = layerTables.size() - 1;
        TableLayout lastTable = layerTables.remove(lastIndex);
        // Remove both table and title TextView
        layersContainer.removeViewAt(layersContainer.getChildCount() - 1);
        layersContainer.removeViewAt(layersContainer.getChildCount() - 1);
        layerCount--;
    }
    private String getLayerSuffix(int number) {
        if (number % 10 == 1 && number != 11) return "st";
        if (number % 10 == 2 && number != 12) return "nd";
        if (number % 10 == 3 && number != 13) return "rd";
        return "th";
    }

    private void setupRow(int layoutId, String labelText) {

        checkAndRequestPermissions();

        View row = findViewById(layoutId);
        TextView label = row.findViewById(R.id.photoLabel);
        Button button = row.findViewById(R.id.photoButton);
        ImageView preview = row.findViewById(R.id.photoPreview);

        label.setText(labelText);

        button.setOnClickListener(v -> {

            // Pass values by storing into global variables
            currentPreview = preview;
            currentLabel = labelText;

            // open dialog
            showImagePickerDialog();
        });
    }

    private void showImagePickerDialog() {

        String[] options = {"Take Photo", "Choose from Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {   // TAKE PHOTO

                        // Permission check
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                            ActivityCompat.requestPermissions(
                                    this,
                                    new String[]{Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION},
                                    REQUEST_CAMERA_PERMISSION
                            );
                        } else {

                            // GPS check
                            gps = new GetLocationPOST(Addpostlabelbenf.this);
                            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

                            if (locationManager != null && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

                                get_location_current_loacation();

                                // currentPreview and currentLabel already set in setupRow()
                                getLocationAndCapturePhoto(latitude, longitude, currentPreview);

                            } else {
                                gps.showSettingsAlert();
                            }
                        }

                    } else {   // GALLERY
                        openGallery();
                    }

                })
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_GALLERY);
    }


    private void getLocationAndCapturePhoto(double latitude, double longitude, ImageView preview) {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                etLatitudepost.setText(String.valueOf(location.getLatitude()));
                etLongitudepost.setText(String.valueOf(location.getLongitude()));
            }
            try {
                dispatchTakePictureIntent();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void dispatchTakePictureIntent() throws IOException {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            photoFilegeotag = createImageFile();
            photoUrigeotag = FileProvider.getUriForFile(
                    getApplicationContext(),
                    "com.tatasteel.tsfwatershed.fileprovider",
                    photoFilegeotag
            );
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUrigeotag);
            startActivityForResult(intent, REQUEST_IMAGE_CAPTUREGEO);
        } else {
            Toast.makeText(this, "No camera app found!", Toast.LENGTH_SHORT).show();
        }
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
                etLongitudepost.setText("0.0");
                etLatitudepost.setText("0.0");
                showAlertDialog("Error !!", "Please Disable Gps Mock Location");
            } else {
                locManager.removeUpdates(locListener);
                lon = Double.toString(mobileLocation.getLongitude());
                lat = Double.toString(mobileLocation.getLatitude());
                etLongitudepost.setText("" + lon);
                etLatitudepost.setText("" + lat);


            }

        } else {
            etLongitudepost.setText("0.0");
            etLatitudepost.setText("0.0");

        }
    }

    private void checkPermissions() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    1001);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSIONS) {
            boolean allGranted = true;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                //dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, "Please grant Camera and Location permissions", Toast.LENGTH_LONG).show();
                showPermissionDialog();
            }
        }
    }


    // ---------------------------- PHOTO OPTIONS ----------------------------

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "POSTWORK_" + timeStamp;
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }
    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if (requestCode == REQUEST_IMAGE_CAPTUREGEO && resultCode == RESULT_OK && photoFilegeotag != null) {
//
//            Bitmap bitmap = BitmapFactory.decodeFile(photoFilegeotag.getAbsolutePath());
//
//            if (currentPreview != null && bitmap != null) {
//
//                // Show preview
//                currentPreview.setImageBitmap(bitmap);
//
//                // Compress to < 1MB
//                byte[] imageBytes = compressImageToUnder1MB(bitmap);
//
//                // Assign to correct blob based on label
//                switch (currentLabel) {
//                    case "Inlet Photograph":
//                        inletBlob = imageBytes;
//                        inletBlobflag = true;
//                        break;
//
//                    case "Masonry Outlet (Inner) Photograph":
//                        masonryOutBlob = imageBytes;
//                        masonryOutBlobflag = true;
//                        break;
//
//                    case "Masonry Outlet (Outer) Photograph":
//                        masonryOuterBlob = imageBytes;
//                        masonryOuterBlobflag = true;
//                        break;
//
//                    case "Earthwork Photograph":
//                        earthworkBlob = imageBytes;
//                        earthworkBlobflag = true;
//                        break;
//
//                    case "Display Board Photograph":
//                        displayBlob = imageBytes;
//                        displayBlobflag = true;
//                        break;
//                }
//
//                Toast.makeText(this, currentLabel + " captured and compressed < 1MB!", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }

    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) return;

        Bitmap bitmap = null;

        // If from Camera
        if (requestCode == REQUEST_IMAGE_CAPTUREGEO && photoFilegeotag != null) {
            bitmap = BitmapFactory.decodeFile(photoFilegeotag.getAbsolutePath());
        }

        // If from Gallery
        if (requestCode == REQUEST_GALLERY && data != null) {
            Uri selectedImage = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (bitmap != null && currentPreview != null) {
            currentPreview.setImageBitmap(bitmap);

            // Compress to <1MB
            byte[] compressedBytes = compressImageToUnder1MB(bitmap);

            // Assign blob based on label
            switch (currentLabel) {
                case "Inlet Photograph":
                    inletBlob = compressedBytes;
                    inletBlobflag = true;
                    break;

                case "Masonry Outlet (Inner) Photograph":
                    masonryOutBlob = compressedBytes;
                    masonryOutBlobflag = true;
                    break;

                case "Masonry Outlet (Outer) Photograph":
                    masonryOuterBlob = compressedBytes;
                    masonryOuterBlobflag = true;
                    break;

                case "Earthwork Photograph":
                    earthworkBlob = compressedBytes;
                    earthworkBlobflag = true;
                    break;

                case "Display Board Photograph":
                    displayBlob = compressedBytes;
                    displayBlobflag = true;
                    break;
            }
        }
    }

    private byte[] compressImageToUnder1MB(Bitmap bitmap) {

        int MAX_SIZE = 100 * 1024;   // 500 KB (you can change to 1024*1024 for 1MB)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        int quality = 100;
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

        // Step 1: reduce quality
        while (baos.size() > MAX_SIZE && quality > 10) {
            baos.reset();
            quality -= 5;
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        // Step 2: reduce dimensions if still large
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        while (baos.size() > MAX_SIZE) {

            width = (int) (width * 0.80);
            height = (int) (height * 0.80);

            if (width < 400 || height < 400)
                break;   // do not reduce too much

            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

            baos.reset();
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        return baos.toByteArray();
    }



    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permissions Required")
                .setMessage("Camera and location permissions are required to capture geo-tagged photos.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void checkAndRequestPermissions() {
        String[] permissions = {
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };

        List<String> needed = new ArrayList<>();
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                needed.add(perm);
            }
        }

        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), REQUEST_PERMISSIONS);
        } else {
            //  openCamera();
        }
    }


    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        // Check permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Request permission if not granted
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
            return;
        }

        // Get last known location
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        // ✅ Set values to EditTexts
                        etLatitudepost.setText(String.valueOf(latitude));
                        etLongitudepost.setText(String.valueOf(longitude));
                    } else {
                        Toast.makeText(this, "Unable to fetch location. Please turn on GPS.", Toast.LENGTH_LONG).show();
                    }
                });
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
