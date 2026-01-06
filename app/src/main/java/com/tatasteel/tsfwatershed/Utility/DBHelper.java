package com.tatasteel.tsfwatershed.Utility;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.icu.text.SimpleDateFormat;
import android.util.Log;

import com.tatasteel.tsfwatershed.Model.CropDetail;
import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetail;
import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetailpost;
import com.tatasteel.tsfwatershed.watersheduserform.BaselineYearItem;
import com.tatasteel.tsfwatershed.watersheduserform.DistrictItem;
import com.tatasteel.tsfwatershed.watersheduserform.ProjectItem;
import com.tatasteel.tsfwatershed.watersheduserform.ProjectTypeItem;
import com.tatasteel.tsfwatershed.watersheduserform.SpinnerItem;
import com.tatasteel.tsfwatershed.watersheduserform.SpinnerItempanchayat;
import com.tatasteel.tsfwatershed.watersheduserform.StateItem;
import com.tatasteel.tsfwatershed.watersheduserform.UnitItem;
import com.tatasteel.tsfwatershed.watersheduserform.VillageItem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {
    private Context context;
    private static final String DATABASE_NAME = "project_baseline.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context; // Store the context for use later
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY, " +
                "season_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL" +
                ");");
        db.execSQL("CREATE TABLE IF NOT EXISTS crops (" +
                "id INTEGER PRIMARY KEY, " +
                "category_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id)" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS financial_years (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS project_types (" +
                "id INTEGER PRIMARY KEY, " +
                "project_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS projects (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "status TEXT NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS seasons (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS units (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL" +
                ");");


        db.execSQL("CREATE TABLE IF NOT EXISTS states (" +
                "stateid INTEGER PRIMARY KEY," +
                "statesname TEXT NOT NULL);");

        db.execSQL("CREATE TABLE IF NOT EXISTS districts (" +
                "districtsid INTEGER PRIMARY KEY, " +
                "districtname TEXT NOT NULL, " +
                "stateid INTEGER, " +
                "FOREIGN KEY(stateid) REFERENCES states(stateid));");

        db.execSQL("CREATE TABLE IF NOT EXISTS blocks (" +
                "blockid INTEGER PRIMARY KEY, " +
                "blockname TEXT NOT NULL, " +
                "districtsid INTEGER NOT NULL, " +
                "FOREIGN KEY(districtsid) REFERENCES districts(districtsid));");

        db.execSQL("CREATE TABLE IF NOT EXISTS panchayats (" +
                "panchayatsid INTEGER PRIMARY KEY, " +
                "panchayatsname TEXT NOT NULL, " +
                "blockid INTEGER NOT NULL, " +
                "FOREIGN KEY(blockid) REFERENCES blocks(blockid));");

        db.execSQL("CREATE TABLE IF NOT EXISTS villages (" +
                "villageid INTEGER PRIMARY KEY, " +
                "villagename TEXT NOT NULL, " +
                "panchayatsid INTEGER NOT NULL, " +
                "FOREIGN KEY(panchayatsid) REFERENCES panchayats(panchayatsid)" +
                ");");

// Enable foreign keys
        db.execSQL("PRAGMA foreign_keys=ON;");


        //import data into table
        importCsvData(db);


        // 1.1 baselines

        db.execSQL("CREATE TABLE IF NOT EXISTS baselines (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "project_id INTEGER NOT NULL," +
                "project_type_id INTEGER NOT NULL," +
                "unit_id INTEGER NOT NULL," +
                "financial_year_id INTEGER NOT NULL," +
                "date_of_survey TEXT," +
                "name_of_respondent TEXT NOT NULL," +
                "mobile_number TEXT," +
                "alternet_mobile_number TEXT," +
                "upload_respondent_photo BLOB," +   // BLOB column is fine
                "state_id INTEGER NOT NULL," +
                "district_id INTEGER NOT NULL," +
                "block_id INTEGER NOT NULL," +
                "panchayat_id INTEGER NOT NULL," +
                "village_id INTEGER NOT NULL," +
                "total REAL," +
                "created_at TEXT," +
                "updated_at TEXT," +               // ✅ add comma here
                "onlineuploadstatus TEXT" +        // ✅ corrected
                ");");


        // 1.2. Family Members households
        db.execSQL("CREATE TABLE households (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "age INTEGER NOT NULL," +
                "gender TEXT NOT NULL," +
                "category TEXT," +
                "education_level TEXT," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "created_at TEXT," +
                "updated_at TEXT," +
                "baseline_id INTEGER NOT NULL" +
                ");");

        // 1.3. lands holding information
        db.execSQL("CREATE TABLE lands (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "baseline_id INTEGER NOT NULL," +
                "plot_khata TEXT NOT NULL," +
                "land_type TEXT NOT NULL," +
                "irrigated_area REAL," +
                "non_irrigated_area REAL," +
                "area REAL NOT NULL," +
                "irrigation_sources TEXT," +
                "water_user_land_total TEXT," +
                "crop_income_total TEXT," +
                "total_livestock_inc TEXT," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "created_at TEXT," +
                "updated_at TEXT" +
                ");");

// 1.4.Water harvesting structur
        db.execSQL("CREATE TABLE water_harvesting_structures (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "project_type_id INTEGER NOT NULL," +
                "length REAL NOT NULL," +
                "width REAL NOT NULL," +
                "depth REAL NOT NULL," +
                "latitude REAL NOT NULL," +
                "longitude REAL NOT NULL," +
                "geotagged_file BLOB," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "created_at TEXT," +
                "updated_at TEXT" +
                ");");

//1.4.1 Upload Document
        db.execSQL("CREATE TABLE IF NOT EXISTS beneficiary_documents (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "beneficiary_id INTEGER NOT NULL," +
                "beneficiary_agreement BLOB NOT NULL," +  // 👈 updated from TEXT to BLOB
                "khata_document BLOB NOT NULL," +         // 👈
                "other_document BLOB NOT NULL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +// 👈
                "created_at TEXT," +
                "updated_at TEXT" +
                ");");


// 1.5. technical_feasibilities
        db.execSQL("CREATE TABLE technical_feasibilities (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "baseline_id INTEGER NOT NULL," +
                "catchment_area REAL," +
                "land_slope REAL," +
                "geological_location REAL," +
                "hydrological_location REAL," +
                "nature_of_stream REAL," +
                "distance_from_drainage_line REAL," +
                "lulc REAL," +
                "technical_feasibility_score REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "created_at TEXT," +
                "updated_at TEXT" +
                ");");


        // 1.6 Water User Group

        db.execSQL("CREATE TABLE water_user_groups (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "group_id INTEGER NOT NULL," + // Optional group identifier if needed
                "name_of_beneficiary TEXT NOT NULL," +
                "category TEXT NOT NULL," +
                "plot_khata_no TEXT," +
                "land_comment REAL," +  // nullable numeric
                "potential_irrigation REAL," +  // nullable numeric
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "created_at TEXT," +
                "updated_at TEXT" +
                ");");

//1.7. Crop Detail
        db.execSQL("CREATE TABLE crop_planning (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "season_id INTEGER NOT NULL," +          // Foreign key reference to seasons table
                "category_id INTEGER NOT NULL," +        // Foreign key reference to categories table
                "crop_id INTEGER NOT NULL," +            // Foreign key reference to crops table
                "area REAL," +
                "production REAL," +
                "productivity REAL," +
                "market_rate REAL," +
                "price REAL," +
                "total_income REAL," +
                "input_cost REAL," +
                "net_profit REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "name_of_beneficiary TEXT NOT NULL," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");
        // 1.8.LIVE STOCK
        db.execSQL("CREATE TABLE livestock (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +                 // Required string
                "number INTEGER NOT NULL," +            // Required integer >= 1
                "purpose_rearing TEXT," +               // Nullable string
                "total_income REAL," +                  // Nullable numeric
                "cost_rearing REAL," +                  // Nullable numeric
                "net_income REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +// Nullable numeric
                "name_of_beneficiary TEXT NOT NULL," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");

        // 1.9.Other Allied Sector
        db.execSQL("CREATE TABLE other_allied_sector (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sector_name TEXT NOT NULL," +             // Required string (max 255)
                "annual_production REAL NOT NULL," +       // Required numeric >= 0
                "unit_of_measurement TEXT NOT NULL," +     // Required string (max 50)
                "market_rate REAL NOT NULL," +
                "total_income REAL NOT NULL," +// Required numeric >= 0
                "annual_expenditure REAL NOT NULL," +
                "netIncome REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +// Required numeric >= 0
                "name_of_beneficiary TEXT NOT NULL," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");


// 1.9 A micro_enterprises

        db.execSQL("CREATE TABLE micro_enterprises (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "has_enterprise TEXT NOT NULL CHECK(has_enterprise IN ('Yes', 'No'))," +
                "business_name TEXT," +                    // Required if has_enterprise = Yes
                "entrepreneur_name TEXT," +               // Required if has_enterprise = Yes
                "persons_employed INTEGER," +
                "total_income REAL," +
                "annual_expenditure REAL," +
                "net_income REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "name_of_beneficiary TEXT NOT NULL," +
                "registration_status TEXT ," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");

//1.10 daily_wage_labors

        db.execSQL("CREATE TABLE daily_wage_labors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "has_dailyWages TEXT NOT NULL CHECK(has_dailyWages IN ('Yes', 'No'))," +
                "no_of_family_members INTEGER," +               // Required if has_dailyWages = Yes
                "working_days INTEGER," +
                "seasonal_or_year_round TEXT," +
                "distance_from_home_km REAL," +
                "wage_rate REAL," +
                "net_income REAL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "name_of_beneficiary TEXT NOT NULL," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");

//1.11  sources_of_income

        db.execSQL("CREATE TABLE sources_of_income (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "occupation TEXT NOT NULL CHECK(occupation IN ('Agriculture and Allied', 'Micro Enterprise', 'Wage Labor'))," +
                "source_type TEXT NOT NULL CHECK(source_type IN ('PRIMARY SOURCE', 'SECONDARY SOURCE', 'NONE'))," +
                "no_of_days_engagement INTEGER NOT NULL," +
                "member_involved INTEGER NOT NULL," +
                "annual_income REAL NOT NULL," +
                "projectId INTEGER NOT NULL," +
                "mobile_number TEXT," +
                "name_of_beneficiary TEXT NOT NULL," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");


//pre level Approval


        db.execSQL("CREATE TABLE IF NOT EXISTS pre_work_level (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "project_id INTEGER NOT NULL," +
                "application_code TEXT," +
                "plot_khata TEXT," +
                "measurement_date TEXT," +   // YYYY-MM-DD format
                "lat REAL," +
                "long REAL," +
                "project_type_id INTEGER," +
                "tbm_remarks TEXT," +
                "stations TEXT," +
                "bs REAL," +
                "hi REAL," +
                "average_level REAL," +
                "mobile_number TEXT," +  // ✅ Added mobile field
                "onlineuploadstatus TEXT," +
                "created_at TEXT DEFAULT (datetime('now','localtime'))," +
                "updated_at TEXT DEFAULT (datetime('now','localtime'))" +
                ");");

            // 🧱 1️⃣ Main Measurement Table
            String CREATE_TABLE_POST_WORK_MEASUREMENT = "CREATE TABLE IF NOT EXISTS PostWorkMeasurement (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "baseline_id INTEGER, " +
                    "measurement_date TEXT, " +
                    "bs REAL, " +
                    "hi REAL, " +
                    "rl REAL, " +
                    "lat REAL, " +
                    "long REAL, " +
                    "length REAL, " +
                    "width REAL, " +
                    "height REAL, " +
                    "remarks TEXT, " +
                    "user_id INTEGER, " +
                    "inlet_base64 BLOB, " +
                    "masonry_outlet_base64 BLOB, " +
                    "masonry_outlet_outer_base64 BLOB, " +
                    "earthwork_photograph_base64 BLOB, " +
                    "display_board_base64 BLOB, " +
                    "mobile_number TEXT, " +
                    "post_label TEXT, " +             // ✅ Added — “Post Label” field
                    "uploaded INTEGER DEFAULT 0" +
                    ");";
            db.execSQL(CREATE_TABLE_POST_WORK_MEASUREMENT);

            // 🧱 2️⃣ Layer Table (Child of Measurement)
            String CREATE_TABLE_POST_WORK_LAYER = "CREATE TABLE IF NOT EXISTS PostWorkLayer (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "measurement_id INTEGER, " +          // FK to PostWorkMeasurement.id
                    "layer_number INTEGER, " +
                    "mobile_number TEXT, " +
                    "post_label TEXT, " +                 // ✅ Added for better traceability
                    "FOREIGN KEY(measurement_id) REFERENCES PostWorkMeasurement(id) ON DELETE CASCADE" +
                    ");";
            db.execSQL(CREATE_TABLE_POST_WORK_LAYER);

            // 🧱 3️⃣ Station Table (Child of Layer)
            String CREATE_TABLE_POST_WORK_STATION = "CREATE TABLE IF NOT EXISTS PostWorkStation (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "layer_id INTEGER, " +               // FK to PostWorkLayer.id
                    "chainage REAL, " +
                    "is_value REAL, " +                  // ✅ “is_value” to avoid SQL keyword conflict
                    "rl REAL, " +
                    "remarks TEXT, " +
                    "mobile_number TEXT, " +
                    "post_label TEXT, " +                // ✅ Added for label-level grouping
                    "FOREIGN KEY(layer_id) REFERENCES PostWorkLayer(id) ON DELETE CASCADE" +
                    ");";
            db.execSQL(CREATE_TABLE_POST_WORK_STATION);

    }


    private void importCsvData(SQLiteDatabase db) {
        importTableFromCSV(db, "data/states.csv", "INSERT INTO states (stateid, statesname) VALUES (?, ?)");
        importTableFromCSV(db, "data/districts.csv", "INSERT INTO districts (districtsid, districtname, stateid) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/blocks.csv", "INSERT INTO blocks (blockid, blockname, districtsid) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/panchayats.csv", "INSERT INTO panchayats (panchayatsid, panchayatsname, blockid) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/villages.csv", "INSERT INTO villages (villageid, villagename, panchayatsid) VALUES (?, ?, ?)");
        // Newly added tables
        importTableFromCSV(db, "data/categories.csv",
                "INSERT INTO categories (id, season_id, name) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/crops.csv",
                "INSERT INTO crops (id, category_id, name) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/financial_years.csv",
                "INSERT INTO financial_years (id, name) VALUES (?, ?)");
        importTableFromCSV(db, "data/project_types.csv",
                "INSERT INTO project_types (id, project_id, name) VALUES (?, ?, ?)");
        importTableFromCSV(db, "data/projects.csv",
                "INSERT INTO projects (id, name, type, status) VALUES (?, ?, ?, ?)");
        importTableFromCSV(db, "data/seasons.csv",
                "INSERT INTO seasons (id, name) VALUES (?, ?)");
        importTableFromCSV(db, "data/units.csv",
                "INSERT INTO units (id, name) VALUES (?, ?)");

    }

    private void importTableFromCSV(SQLiteDatabase db, String fileName, String insertQuery) {

        AssetManager assetManager = context.getAssets(); // Pass context to this class or constructor
        try (InputStream is = assetManager.open(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String line;
            db.beginTransaction();
            SQLiteStatement stmt = db.compileStatement(insertQuery);

            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue; // skip header
                }

                String[] tokens = line.split(",", -1);
                stmt.clearBindings();
                for (int i = 0; i < tokens.length; i++) {
                    if (tokens[i].trim().isEmpty()) {
                        stmt.bindNull(i + 1);
                    } else {
                        stmt.bindString(i + 1, tokens[i].trim());
                    }
                }
                stmt.executeInsert();
            }

            db.setTransactionSuccessful();
            db.endTransaction();

        } catch (IOException e) {
            Log.e("CSVImport", "Error reading CSV: " + fileName, e);
        }
    }


    public List<ProjectItem> getAllProjects() {
        List<ProjectItem> projectList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id, name FROM projects", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                projectList.add(new ProjectItem(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return projectList;
    }




    public List<UnitItem> getunit(int unitid) {
        List<UnitItem> unitItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // ✅ Correct query with parameter binding to prevent SQL injection
        String query = "SELECT id, name FROM units WHERE id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(unitid)});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                unitItems.add(new UnitItem(id, name));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return unitItems;
    }


    public List<BaselineYearItem> getAllFinancialYears() {
        List<BaselineYearItem> yearList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT name, id FROM financial_years", null);
        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int id = cursor.getInt(1);
                yearList.add(new BaselineYearItem(name, id));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return yearList;
    }


    public List<StateItem> getStatesByUnitId(int stateid) {
        List<StateItem> stateList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // ✅ Query with filter
        String query = "SELECT stateid, statesname FROM states WHERE stateid = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(stateid)});

        // Optional default item
        stateList.add(new StateItem(0, "--Select State--"));

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("stateid"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("statesname"));
                stateList.add(new StateItem(id, name));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return stateList;
    }

    public List<DistrictItem> getDistrictsByStateId(int stateId) {
        List<DistrictItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT districtsid, districtname FROM districts WHERE stateid = ?",
                new String[]{String.valueOf(stateId)});

        list.add(new DistrictItem(0, "--Select District--")); // default option

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("districtsid"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("districtname"));
                list.add(new DistrictItem(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }


    public List<SpinnerItem> getBlocksByDistrictId(int districtId) {
        List<SpinnerItem> blockList = new ArrayList<>();
       // default option

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT blockid, blockname FROM blocks WHERE districtsid = ?",
                new String[]{String.valueOf(districtId)});
      //  Log.e("DB_DEBUG", "RAJ No blocks found for district ID: " + districtId);
        blockList.add(new SpinnerItem(0, "--Select Block--"));

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("blockid"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("blockname"));
                blockList.add(new SpinnerItem(id, name));
            } while (cursor.moveToNext());
        } else {
            Log.e("DB_DEBUG", "No blocks found for district ID: " + districtId);
        }

        cursor.close();
        return blockList;
    }




    public List<SpinnerItempanchayat> getPanchayatsByBlockId(long blockId) {
        List<SpinnerItempanchayat> panchayatList = new ArrayList<>();
        panchayatList.add(new SpinnerItempanchayat(0, "--Select Panchayat--")); // default

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT panchayatsid, panchayatsname FROM panchayats WHERE blockid = ?",
                new String[]{String.valueOf(blockId)}
        );

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(0);   // simpler, since we know column order
                String name = cursor.getString(1);
                panchayatList.add(new SpinnerItempanchayat(id, name));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close(); // always close DB
        return panchayatList;
    }




    public List<VillageItem> getVillagesByPanchayatId(long panchayatId) {
        List<VillageItem> villageList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT villageid, villagename FROM villages WHERE panchayatsid = ?",
                new String[]{String.valueOf(panchayatId)}
        );

        villageList.add(new VillageItem(0, "--Select Village--")); // default

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(0); // use getLong for villageid
                String name = cursor.getString(1);
                villageList.add(new VillageItem(id, name));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return villageList;
    }

    public List<ProjectTypeItem> getProjectTypes() {
        List<ProjectTypeItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id, name FROM project_types", null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new ProjectTypeItem(
                        cursor.getInt(0),
                        cursor.getString(1)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // In your Activity







    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all existing tables before re-creating them
        db.execSQL("DROP TABLE IF EXISTS baselines");
        db.execSQL("DROP TABLE IF EXISTS households");
        db.execSQL("DROP TABLE IF EXISTS lands");
        db.execSQL("DROP TABLE IF EXISTS water_harvesting_structures");
        db.execSQL("DROP TABLE IF EXISTS beneficiary_documents");
        db.execSQL("DROP TABLE IF EXISTS technical_feasibilities");
        db.execSQL("DROP TABLE IF EXISTS water_user_groups");
        db.execSQL("DROP TABLE IF EXISTS crop_planning");
        db.execSQL("DROP TABLE IF EXISTS livestock");
        db.execSQL("DROP TABLE IF EXISTS other_allied_sector");
        db.execSQL("DROP TABLE IF EXISTS micro_enterprises");
        db.execSQL("DROP TABLE IF EXISTS daily_wage_labors");
        db.execSQL("DROP TABLE IF EXISTS sources_of_income");

        // Recreate tables
        onCreate(db);
    }


    //INSERT DATA INTO LOCAL DB



    public long insertHousehold(
            String name,
            int age,
            String gender,
            String category,
            String educationLevel,
            int baselineId,
            String mobile_number,
            String createdAt

    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("age", age);
        values.put("gender", gender);
        values.put("category", category); // nullable
        values.put("education_level", educationLevel);
        values.put("projectId", baselineId);
        values.put("mobile_number", mobile_number); // nullable
        values.put("created_at", createdAt);
        values.put("updated_at", createdAt);
        values.put("baseline_id", baselineId);

        return db.insert("households", null, values);
    }


    public long insertLand(
            int baselineId,
            String plotKhata,
            String landType,
            Double irrigatedArea,
            Double nonIrrigatedArea,
            double area,
            String irrigationSources,
            String waterUserLandTotal,
            String cropIncomeTotal,
            String totalLivestockInc,
            String mobile_number
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("baseline_id", baselineId);
        values.put("plot_khata", plotKhata);
        values.put("land_type", landType);
        values.put("irrigated_area", irrigatedArea); // can be null
        values.put("non_irrigated_area", nonIrrigatedArea); // can be null
        values.put("area", area);
        values.put("irrigation_sources", irrigationSources);
        values.put("water_user_land_total", waterUserLandTotal);
        values.put("crop_income_total", cropIncomeTotal);
        values.put("total_livestock_inc", totalLivestockInc);
        values.put("projectId", baselineId);
        values.put("mobile_number", mobile_number);

        String timestamp = String.valueOf(System.currentTimeMillis());
        values.put("created_at", timestamp);
        values.put("updated_at", timestamp);
        return db.insert("lands", null, values);
    }


    public long insertWaterHarvestingStructure(
            int projectTypeId,
            double length,
            double width,
            double depth,
            double latitude,
            double longitude,
            int baselineId,
            String mobile_number,
            byte[] geotaggedFile // can be null
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("project_type_id", projectTypeId);
        values.put("length", length);
        values.put("width", width);
        values.put("depth", depth);
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        values.put("projectId",baselineId);
        values.put("geotagged_file", geotaggedFile);
        values.put("mobile_number",mobile_number);
        String timestamp = String.valueOf(System.currentTimeMillis());
        values.put("created_at", timestamp);
        values.put("updated_at", timestamp);
        return db.insert("water_harvesting_structures", null, values);
    }



    public long insertBeneficiaryDocument(
            int beneficiaryId,
            byte[] beneficiaryAgreement,
            byte[] khataDocument,
            byte[] otherDocument,
           String mobile_number
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("beneficiary_id", beneficiaryId);
        values.put("beneficiary_agreement", beneficiaryAgreement); // BLOB
        values.put("khata_document", khataDocument);               // BLOB
        values.put("other_document", otherDocument);
        values.put("projectId",beneficiaryId);
        values.put("mobile_number",mobile_number);// BLOB
        String timestamp = String.valueOf(System.currentTimeMillis());
        values.put("created_at", timestamp);
        values.put("updated_at", timestamp);
        return db.insert("beneficiary_documents", null, values);
    }





    public long insertTechnicalFeasibility(
                                           int baselineId,
                                           double catchmentArea,
                                           String landslop,
                                           String geoLocation,
                                           String hydroLocation,
                                           double streamNature,
                                           double distanceFromDrainage,
                                           String lulc,
                                           double tvScoreinpersantage,
                                           String mobile_number,
                                           String createdAt,
                                           String updatedAt) {
        ContentValues values = new ContentValues();
        SQLiteDatabase db = this.getWritableDatabase();
        values.put("baseline_id", baselineId);
        values.put("catchment_area", catchmentArea);
        values.put("land_slope", landslop);
        values.put("geological_location", geoLocation);
        values.put("hydrological_location", hydroLocation);
        values.put("nature_of_stream", streamNature);
        values.put("distance_from_drainage_line", distanceFromDrainage);
        values.put("lulc", lulc);
        values.put("technical_feasibility_score", tvScoreinpersantage);
        values.put("projectId",baselineId);
        values.put("mobile_number",mobile_number);
        values.put("created_at", createdAt);
        values.put("updated_at", updatedAt);
        return db.insert("technical_feasibilities", null, values);


    }

    public long insertWaterUserGroup(
                                     int groupId,
                                     String nameOfBeneficiary,
                                     String category,
                                     String plotKhataNo,
                                     Double landComment,             // Nullable
                                     Double potentialIrrigation,
                                     String mobile_number,// Nullable
                                     String createdAt,
                                     String updatedAt) {
        ContentValues values = new ContentValues();
        SQLiteDatabase db = this.getWritableDatabase();
        values.put("group_id", groupId);
        values.put("name_of_beneficiary", nameOfBeneficiary);
        values.put("category", category);
        values.put("plot_khata_no", plotKhataNo);

        // Handle nullable fields
        if (landComment != null)
            values.put("land_comment", landComment);
        else
            values.putNull("land_comment");

        if (potentialIrrigation != null)
            values.put("potential_irrigation", potentialIrrigation);
        else
            values.putNull("potential_irrigation");

        values.put("projectId", groupId);
        values.put("mobile_number", mobile_number);

        values.put("created_at", createdAt);
        values.put("updated_at", updatedAt);

       return db.insert("water_user_groups", null, values);
    }


//    public long insertCropPlanning(
//            long seasonId, long categoryId, long cropId,
//            double area, double production, double productivity,
//            double marketRate, double totalIncome, double inputCost,
//            double netProfit, int projectId, String mobile_number, String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put("season_id", seasonId);
//        values.put("category_id", categoryId);
//        values.put("crop_id", cropId);
//        values.put("area", area);
//        values.put("production", production);
//        values.put("productivity", productivity);
//        values.put("market_rate", marketRate);
//        values.put("total_income", totalIncome);
//        values.put("input_cost", inputCost);
//        values.put("net_profit", netProfit);
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        Cursor c = db.query(
//                "crop_planning",
//                new String[]{"id"},
//                "projectId=? AND mobile_number=? AND name_of_beneficiary=?",
//                new String[]{
//                        String.valueOf(projectId),
//                        mobile_number,
//                        name_of_beneficiary
//                      //  String.valueOf(seasonId),
//                       // String.valueOf(categoryId),
//                        //String.valueOf(cropId)
//                },
//                null, null, null
//        );
//
//        long rowId;
//        if (c != null && c.moveToFirst()) {
//            long existingId = c.getLong(c.getColumnIndexOrThrow("id"));
//            db.update(
//                    "crop_planning",
//                    values,
//                    "id=?",
//                    new String[]{String.valueOf(existingId)}
//            );
//            rowId = existingId;
//        } else {
//            rowId = db.insert("crop_planning", null, values);
//        }
//
//        if (c != null) c.close();
//        return rowId;
//    }

    public long insertCropPlanning(
            long seasonId, long categoryId, long cropId,
            double area, double production, double productivity,
            double marketRate, double totalIncome, double inputCost,
            double netProfit, int projectId, String mobile_number, String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("season_id", seasonId);
        values.put("category_id", categoryId);
        values.put("crop_id", cropId);
        values.put("area", area);
        values.put("production", production);
        values.put("productivity", productivity);
        values.put("market_rate", marketRate);
        values.put("total_income", totalIncome);
        values.put("input_cost", inputCost);
        values.put("net_profit", netProfit);
        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // ✅ ALWAYS INSERT NEW RECORD
        return db.insert("crop_planning", null, values);
    }


    public long insertLivestock(
            String name,
            int number,
            String purposeRearing,
            Double totalIncome,
            Double costRearing,
            Double netIncome,
            int projectId,
            String mobile_number,
            String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("number", number);

        if (purposeRearing != null)
            values.put("purpose_rearing", purposeRearing);
        else
            values.putNull("purpose_rearing");

        if (totalIncome != null)
            values.put("total_income", totalIncome);
        else
            values.putNull("total_income");

        if (costRearing != null)
            values.put("cost_rearing", costRearing);
        else
            values.putNull("cost_rearing");

        if (netIncome != null)
            values.put("net_income", netIncome);
        else
            values.putNull("net_income");

        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // ✅ Always insert, never update
        long resultId = db.insert("livestock", null, values);

        return resultId;
    }


//    public long insertLivestock(
//            String name,
//            int number,
//            String purposeRearing,
//            Double totalIncome,
//            Double costRearing,
//            Double netIncome,
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        values.put("name", name);
//        values.put("number", number);
//
//        // Handle nullable fields
//        if (purposeRearing != null)
//            values.put("purpose_rearing", purposeRearing);
//        else
//            values.putNull("purpose_rearing");
//
//        if (totalIncome != null)
//            values.put("total_income", totalIncome);
//        else
//            values.putNull("total_income");
//
//        if (costRearing != null)
//            values.put("cost_rearing", costRearing);
//        else
//            values.putNull("cost_rearing");
//
//        if (netIncome != null)
//            values.put("net_income", netIncome);
//        else
//            values.putNull("net_income");
//
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // 1️⃣ Check if record already exists for this projectId + mobile_number + name_of_beneficiary
//        Cursor cursor = db.rawQuery(
//                "SELECT id FROM livestock WHERE projectId=? AND mobile_number=? AND name_of_beneficiary=? LIMIT 1",
//                new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//        boolean exists = cursor.moveToFirst();
//        long resultId = -1;
//
//        if (exists) {
//            // We have an existing row, update it
//            long existingId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
//            cursor.close();
//
//            int rows = db.update("livestock", values,
//                    "projectId=? AND mobile_number=? AND name_of_beneficiary=?",
//                    new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//            if (rows > 0) {
//                resultId = existingId; // return updated row id
//            } else {
//                // fallback insert
//                resultId = db.insert("livestock", null, values);
//            }
//        } else {
//            cursor.close();
//            // Insert new row
//            resultId = db.insert("livestock", null, values);
//        }
//
//        return resultId;
//    }


//    public long insertOtherAlliedSector(
//            String sectorName,
//            double annualProduction,
//            String unit,
//            double marketRate,
//            double TotalIncome,
//            double annualExpenditure,
//            double netIncome,
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Required fields
//        values.put("sector_name", sectorName);
//        values.put("annual_production", annualProduction);
//        values.put("unit_of_measurement", unit);
//        values.put("market_rate", marketRate);
//        values.put("total_income", TotalIncome);
//        values.put("annual_expenditure", annualExpenditure);
//        values.put("netIncome", netIncome);
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // 1️⃣ Check if a row exists for this composite key
//        Cursor cursor = db.rawQuery(
//                "SELECT id FROM other_allied_sector WHERE projectId=? AND mobile_number=? AND name_of_beneficiary=? LIMIT 1",
//                new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//        boolean exists = cursor.moveToFirst();
//        long resultId = -1;
//
//        if (exists) {
//            // Row found – update it
//            long existingId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
//            cursor.close();
//
//            int rows = db.update(
//                    "other_allied_sector",
//                    values,
//                    "projectId=? AND mobile_number=? AND name_of_beneficiary=?",
//                    new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//            if (rows > 0) {
//                resultId = existingId; // return the id of the updated row
//            } else {
//                // Fallback insert if update failed
//                resultId = db.insert("other_allied_sector", null, values);
//            }
//        } else {
//            cursor.close();
//            // No row – insert a new one
//            resultId = db.insert("other_allied_sector", null, values);
//        }
//
//        return resultId;
//    }


//    public long insertMicroEnterprise(
//            String hasEnterprise,             // Required: "Yes" or "No"
//            String businessName,              // Required if hasEnterprise = "Yes"
//            String entrepreneurName,          // Required if hasEnterprise = "Yes"
//            Integer personsEmployed,          // Nullable
//            Double totalIncome,               // Nullable
//            Double annualExpenditure,         // Nullable
//            Double netIncome,                 // Nullable
//            String registrationStatus,        // "Registered" or "Not Registered"
//            int projectId,
//            String mobile_number,String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Required field
//        values.put("has_enterprise", hasEnterprise);
//
//        // Conditional fields if has_enterprise = "Yes"
//        if ("Yes".equalsIgnoreCase(hasEnterprise)) {
//            values.put("business_name", businessName != null ? businessName : "");
//            values.put("entrepreneur_name", entrepreneurName != null ? entrepreneurName : "");
//        } else {
//            values.putNull("business_name");
//            values.putNull("entrepreneur_name");
//        }
//
//        // Optional / nullable fields
//        if (personsEmployed != null)
//            values.put("persons_employed", personsEmployed);
//        else
//            values.putNull("persons_employed");
//
//        if (totalIncome != null)
//            values.put("total_income", totalIncome);
//        else
//            values.putNull("total_income");
//
//        if (annualExpenditure != null)
//            values.put("annual_expenditure", annualExpenditure);
//        else
//            values.putNull("annual_expenditure");
//
//        if (netIncome != null)
//            values.put("net_income", netIncome);
//        else
//            values.putNull("net_income");
//
//        // ✅ Always map to Registered / Not Registered
//        if (registrationStatus != null) {
//            if (registrationStatus.equalsIgnoreCase("Yes")) {
//                values.put("registration_status", "Registered");
//            } else if (registrationStatus.equalsIgnoreCase("No")) {
//                values.put("registration_status", "Not Registered ");
//            }
//        }
//
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary",name_of_beneficiary);
//
//        // Insert
//        long result = db.insert("micro_enterprises", null, values);
//
//        if (result == -1) {
//            Log.e("DB_ERROR", "Insert failed for micro_enterprises");
//        } else {
//            Log.d("DB_SUCCESS", "Inserted row id: " + result);
//        }
//        return result;
//    }



    public long insertOtherAlliedSector(
            String sectorName,
            double annualProduction,
            String unit,
            double marketRate,
            double TotalIncome,
            double annualExpenditure,
            double netIncome,
            int projectId,
            String mobile_number,
            String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("sector_name", sectorName);
        values.put("annual_production", annualProduction);
        values.put("unit_of_measurement", unit);
        values.put("market_rate", marketRate);
        values.put("total_income", TotalIncome);
        values.put("annual_expenditure", annualExpenditure);
        values.put("netIncome", netIncome);
        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // ✅ ALWAYS INSERT. Never update.
        return db.insert("other_allied_sector", null, values);
    }


//    public long insertMicroEnterprise(
//            String hasEnterprise,             // Required: "Yes" or "No"
//            String businessName,              // Required if hasEnterprise = "Yes"
//            String entrepreneurName,          // Required if hasEnterprise = "Yes"
//            Integer personsEmployed,          // Nullable
//            Double totalIncome,               // Nullable
//            Double annualExpenditure,         // Nullable
//            Double netIncome,                 // Nullable
//            String registrationStatus,        // "Registered" or "Not Registered"
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Required field
//        values.put("has_enterprise", hasEnterprise);
//
//        // Conditional fields if has_enterprise = "Yes"
//        if ("Yes".equalsIgnoreCase(hasEnterprise)) {
//            values.put("business_name", businessName != null ? businessName : "");
//            values.put("entrepreneur_name", entrepreneurName != null ? entrepreneurName : "");
//        } else {
//            values.putNull("business_name");
//            values.putNull("entrepreneur_name");
//        }
//
//        // Optional / nullable fields
//        if (personsEmployed != null)
//            values.put("persons_employed", personsEmployed);
//        else
//            values.putNull("persons_employed");
//
//        if (totalIncome != null)
//            values.put("total_income", totalIncome);
//        else
//            values.putNull("total_income");
//
//        if (annualExpenditure != null)
//            values.put("annual_expenditure", annualExpenditure);
//        else
//            values.putNull("annual_expenditure");
//
//        if (netIncome != null)
//            values.put("net_income", netIncome);
//        else
//            values.putNull("net_income");
//
//        // Always map to Registered / Not Registered
//        if (registrationStatus != null) {
//            if (registrationStatus.equalsIgnoreCase("Yes")) {
//                values.put("registration_status", "Registered");
//            } else if (registrationStatus.equalsIgnoreCase("No")) {
//                values.put("registration_status", "Not Registered");
//            }
//        }
//
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // Check if record already exists
//        Cursor cursor = db.rawQuery(
//                "SELECT id FROM micro_enterprises WHERE projectId=? AND mobile_number=? AND name_of_beneficiary=? LIMIT 1",
//                new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//        long resultId = -1;
//
//        if (cursor.moveToFirst()) {
//            // Update existing row
//            long existingId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
//            cursor.close();
//
//            int rows = db.update(
//                    "micro_enterprises",
//                    values,
//                    "projectId=? AND mobile_number=? AND name_of_beneficiary=?",
//                    new String[]{String.valueOf(projectId), mobile_number, name_of_beneficiary});
//
//            if (rows > 0) {
//                resultId = existingId; // Return existing id if updated
//                Log.d("DB_SUCCESS", "Updated row id: " + existingId);
//            } else {
//                // Fallback insert if update fails
//                resultId = db.insert("micro_enterprises", null, values);
//                Log.d("DB_SUCCESS", "Inserted row id (fallback): " + resultId);
//            }
//        } else {
//            cursor.close();
//            // Insert new row
//            resultId = db.insert("micro_enterprises", null, values);
//            Log.d("DB_SUCCESS", "Inserted new row id: " + resultId);
//        }
//
//        if (resultId == -1) {
//            Log.e("DB_ERROR", "Insert/Update failed for micro_enterprises");
//        }
//
//        return resultId;
//    }



    public long insertMicroEnterprise(
            String hasEnterprise,
            String businessName,
            String entrepreneurName,
            Integer personsEmployed,
            Double totalIncome,
            Double annualExpenditure,
            Double netIncome,
            String registrationStatus,
            int projectId,
            String mobile_number,
            String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Required field
        values.put("has_enterprise", hasEnterprise);

        // If has enterprise = Yes
        if ("Yes".equalsIgnoreCase(hasEnterprise)) {
            values.put("business_name", businessName != null ? businessName : "");
            values.put("entrepreneur_name", entrepreneurName != null ? entrepreneurName : "");
        } else {
            values.putNull("business_name");
            values.putNull("entrepreneur_name");
        }

        // Optional fields
        if (personsEmployed != null) values.put("persons_employed", personsEmployed);
        else values.putNull("persons_employed");

        if (totalIncome != null) values.put("total_income", totalIncome);
        else values.putNull("total_income");

        if (annualExpenditure != null) values.put("annual_expenditure", annualExpenditure);
        else values.putNull("annual_expenditure");

        if (netIncome != null) values.put("net_income", netIncome);
        else values.putNull("net_income");

        // Convert Yes/No → Registered/Not Registered
        if (registrationStatus != null) {
            if (registrationStatus.equalsIgnoreCase("Yes")) {
                values.put("registration_status", "Registered");
            } else {
                values.put("registration_status", "Not Registered");
            }
        }

        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // ✅ ALWAYS INSERT — Never update, never overwrite
        long resultId = db.insert("micro_enterprises", null, values);

        if (resultId == -1) {
            Log.e("DB_ERROR", "Insert failed for micro_enterprises");
        } else {
            Log.d("DB_SUCCESS", "Inserted row id: " + resultId);
        }

        return resultId;
    }


    public long insertDailyWageLabor(
            String hasDailyWages,
            Integer noOfFamilyMembers,
            Integer workingDays,
            String seasonalOrYearRound,
            Double distanceFromHomeKm,
            Double wageRate,
            Double netIncome,
            int projectId,
            String mobile_number,
            String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Required field
        values.put("has_dailyWages", hasDailyWages);

        // Insert fields without conditions (null allowed)
        values.put("no_of_family_members", noOfFamilyMembers);
        values.put("working_days", workingDays);
        values.put("seasonal_or_year_round", seasonalOrYearRound);
        values.put("distance_from_home_km", distanceFromHomeKm);
        values.put("wage_rate", wageRate);
        values.put("net_income", netIncome);

        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // Insert directly
        return db.insert("daily_wage_labors", null, values);
    }


//    public long insertDailyWageLabor(
//            String hasDailyWages,
//            Integer noOfFamilyMembers,
//            Integer workingDays,
//            String seasonalOrYearRound,
//            Double distanceFromHomeKm,
//            Double wageRate,
//            Double netIncome,
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Required
//        values.put("has_dailyWages", hasDailyWages);
//
//        // Conditional field
//        if ("Yes".equalsIgnoreCase(hasDailyWages)) {
//            values.put("no_of_family_members", noOfFamilyMembers != null ? noOfFamilyMembers : 0);
//        } else {
//            values.putNull("no_of_family_members");
//        }
//
//        // Optional fields
//        if (workingDays != null) values.put("working_days", workingDays);
//        else values.putNull("working_days");
//
//        if (seasonalOrYearRound != null && !seasonalOrYearRound.isEmpty())
//            values.put("seasonal_or_year_round", seasonalOrYearRound);
//        else
//            values.putNull("seasonal_or_year_round");
//
//        if (distanceFromHomeKm != null) values.put("distance_from_home_km", distanceFromHomeKm);
//        else values.putNull("distance_from_home_km");
//
//        if (wageRate != null) values.put("wage_rate", wageRate);
//        else values.putNull("wage_rate");
//
//        if (netIncome != null) values.put("net_income", netIncome);
//        else values.putNull("net_income");
//
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // Composite key check
//        String whereClause = "projectId=? AND mobile_number=? AND name_of_beneficiary=?";
//        String[] whereArgs = {
//                String.valueOf(projectId),
//                mobile_number,
//                name_of_beneficiary
//        };
//
//        // Check if record exists
//        Cursor cursor = db.rawQuery(
//                "SELECT id FROM daily_wage_labors WHERE projectId=? AND mobile_number=? AND name_of_beneficiary=? LIMIT 1",
//                whereArgs
//        );
//
//        long resultId = -1;
//
//        if (cursor.moveToFirst()) {
//            // Record exists → update
//            long existingId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
//            cursor.close();
//
//            int rows = db.update("daily_wage_labors", values, whereClause, whereArgs);
//
//            if (rows > 0) {
//                resultId = existingId;
//            } else {
//                // fallback insert
//                resultId = db.insert("daily_wage_labors", null, values);
//            }
//        } else {
//            cursor.close();
//            // No record → insert
//            resultId = db.insert("daily_wage_labors", null, values);
//        }
//
//        return resultId;  // returns ID of inserted or updated row
//    }





//    public long insertDailyWageLabor(
//                                     String hasDailyWages,            // "Yes" or "No"
//                                     Integer noOfFamilyMembers,       // Required if hasDailyWages = "Yes"
//                                     Integer workingDays,             // Nullable
//                                     String seasonalOrYearRound,      // Nullable
//                                     Double distanceFromHomeKm,       // Nullable
//                                     Double wageRate,                 // Nullable
//                                     Double netIncome,int projectId,String mobile_number,String name_of_beneficiary) {              // Nullable
//
//        ContentValues values = new ContentValues();
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        // Required enum check
//        values.put("has_dailyWages", hasDailyWages);
//
//        // Conditional logic: only insert family members if hasDailyWages = "Yes"
//        if ("Yes".equalsIgnoreCase(hasDailyWages)) {
//            values.put("no_of_family_members", noOfFamilyMembers != null ? noOfFamilyMembers : 0);
//        } else {
//            values.putNull("no_of_family_members");
//        }
//
//        // Optional/nullable fields
//        if (workingDays != null)
//            values.put("working_days", workingDays);
//        else
//            values.putNull("working_days");
//
//        if (seasonalOrYearRound != null && !seasonalOrYearRound.isEmpty())
//            values.put("seasonal_or_year_round", seasonalOrYearRound);
//        else
//            values.putNull("seasonal_or_year_round");
//
//        if (distanceFromHomeKm != null)
//            values.put("distance_from_home_km", distanceFromHomeKm);
//        else
//            values.putNull("distance_from_home_km");
//
//        if (wageRate != null)
//            values.put("wage_rate", wageRate);
//        else
//            values.putNull("wage_rate");
//
//        if (netIncome != null)
//            values.put("net_income", netIncome);
//        else
//            values.putNull("net_income");
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary",name_of_beneficiary);
//        // Timestamps handled by SQLite defaults
//       return db.insert("daily_wage_labors", null, values);
//    }

//    public long insertDailyWageLabor(
//            String hasDailyWages,            // "Yes" or "No"
//            Integer noOfFamilyMembers,       // Required if hasDailyWages = "Yes"
//            Integer workingDays,             // Nullable
//            String seasonalOrYearRound,      // Nullable
//            Double distanceFromHomeKm,       // Nullable
//            Double wageRate,                 // Nullable
//            Double netIncome,
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Required enum check
//        values.put("has_dailyWages", hasDailyWages);
//
//        // Conditional logic
//        if ("Yes".equalsIgnoreCase(hasDailyWages)) {
//            values.put("no_of_family_members", noOfFamilyMembers != null ? noOfFamilyMembers : 0);
//        } else {
//            values.putNull("no_of_family_members");
//        }
//
//        // Optional/nullable fields
//        if (workingDays != null)
//            values.put("working_days", workingDays);
//        else
//            values.putNull("working_days");
//
//        if (seasonalOrYearRound != null && !seasonalOrYearRound.isEmpty())
//            values.put("seasonal_or_year_round", seasonalOrYearRound);
//        else
//            values.putNull("seasonal_or_year_round");
//
//        if (distanceFromHomeKm != null)
//            values.put("distance_from_home_km", distanceFromHomeKm);
//        else
//            values.putNull("distance_from_home_km");
//
//        if (wageRate != null)
//            values.put("wage_rate", wageRate);
//        else
//            values.putNull("wage_rate");
//
//        if (netIncome != null)
//            values.put("net_income", netIncome);
//        else
//            values.putNull("net_income");
//
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // First check if record exists
//        String whereClause = "projectId=? AND mobile_number=? AND name_of_beneficiary=?";
//        String[] whereArgs = {
//                String.valueOf(projectId),
//                mobile_number,
//                name_of_beneficiary
//        };
//
//        Cursor cursor = db.query("daily_wage_labors",
//                new String[]{"id"}, // just need any column
//                whereClause,
//                whereArgs,
//                null, null, null);
//
//        boolean exists = cursor.moveToFirst();
//        cursor.close();
//
//        if (exists) {
//            // Update existing row
//            return db.update("daily_wage_labors", values, whereClause, whereArgs);
//        } else {
//            // Insert new row
//            return db.insert("daily_wage_labors", null, values);
//        }
//    }


//    public long insertSourceOfIncome(
//            String occupation,             // Must be one of: "Agriculture and Allied", "Micro Enterprise", "Wage Labor"
//            String sourceType,             // Must be one of: "PRIMARY SOURCE", "SECONDARY SOURCE", "NONE"
//            int noOfDaysEngagement,        // Required, integer
//            int memberInvolved,            // Required, integer
//            double annualIncome,int projectId,String mobile_number,String name_of_beneficiary) {         // Required, real
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Validate enumerated values (optional safety check)
//        if (!occupation.equals("Agriculture and Allied") &&
//                !occupation.equals("Micro Enterprise") &&
//                !occupation.equals("Wage Labor")) {
//            throw new IllegalArgumentException("Invalid occupation value");
//        }
//
//        if (!sourceType.equals("PRIMARY SOURCE") &&
//                !sourceType.equals("SECONDARY SOURCE") &&
//                !sourceType.equals("NONE")) {
//            throw new IllegalArgumentException("Invalid source_type value");
//        }
//
//        // Required fields
//        values.put("occupation", occupation);
//        values.put("source_type", sourceType);
//        values.put("no_of_days_engagement", noOfDaysEngagement);
//        values.put("member_involved", memberInvolved);
//        values.put("annual_income", annualIncome);
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary",name_of_beneficiary);
//
//        // created_at and updated_at handled automatically by SQLite
//        return db.insert("sources_of_income", null, values);
//    }

//    public long insertSourceOfIncome(
//            String occupation,             // Must be one of: "Agriculture and Allied", "Micro Enterprise", "Wage Labor"
//            String sourceType,             // Must be one of: "PRIMARY SOURCE", "SECONDARY SOURCE", "NONE"
//            int noOfDaysEngagement,        // Required, integer
//            int memberInvolved,            // Required, integer
//            double annualIncome,
//            int projectId,
//            String mobile_number,
//            String name_of_beneficiary) {         // Required, real
//
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//
//        // Validate enumerated values (optional safety check)
//        if (!occupation.equals("Agriculture and Allied") &&
//                !occupation.equals("Micro Enterprise") &&
//                !occupation.equals("Wage Labor")) {
//            throw new IllegalArgumentException("Invalid occupation value");
//        }
//
//        if (!sourceType.equals("PRIMARY SOURCE") &&
//                !sourceType.equals("SECONDARY SOURCE") &&
//                !sourceType.equals("NONE")) {
//            throw new IllegalArgumentException("Invalid source_type value");
//        }
//
//        // Required fields
//        values.put("occupation", occupation);
//        values.put("source_type", sourceType);
//        values.put("no_of_days_engagement", noOfDaysEngagement);
//        values.put("member_involved", memberInvolved);
//        values.put("annual_income", annualIncome);
//        values.put("projectId", projectId);
//        values.put("mobile_number", mobile_number);
//        values.put("name_of_beneficiary", name_of_beneficiary);
//
//        // Check if row already exists for the same projectId + mobile_number + name_of_beneficiary
//        String whereClause = "projectId=? AND mobile_number=? AND name_of_beneficiary=?";
//        String[] whereArgs = {
//                String.valueOf(projectId),
//                mobile_number,
//                name_of_beneficiary
//        };
//
//        Cursor cursor = db.query("sources_of_income",
//                new String[]{"id"}, // any column, just to check existence
//                whereClause,
//                whereArgs,
//                null, null, null);
//
//        boolean exists = cursor.moveToFirst();
//        cursor.close();
//
//        if (exists) {
//            // Update existing row
//            return db.update("sources_of_income", values, whereClause, whereArgs);
//        } else {
//            // Insert new row
//            return db.insert("sources_of_income", null, values);
//        }
//    }


    public long insertSourceOfIncome(
            String occupation,
            String sourceType,
            int noOfDaysEngagement,
            int memberInvolved,
            double annualIncome,
            int projectId,
            String mobile_number,
            String name_of_beneficiary) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Required fields (NO validation, NO checking for duplicates)
        values.put("occupation", occupation);
        values.put("source_type", sourceType);
        values.put("no_of_days_engagement", noOfDaysEngagement);
        values.put("member_involved", memberInvolved);
        values.put("annual_income", annualIncome);
        values.put("projectId", projectId);
        values.put("mobile_number", mobile_number);
        values.put("name_of_beneficiary", name_of_beneficiary);

        // Direct INSERT only
        return db.insert("sources_of_income", null, values);
    }



//update method


    public long insertBaselineSurvey(
            int projectId, int projectTypeId, int unitId, int financialYearId,
            String dateOfSurvey, String nameOfRespondent, String mobileNumber, String alternateMobileNumber,
            byte[] respondentPhoto, // BLOB here
            int stateId, int districtId, int blockId, long  panchayat, long villageId,
            double total, String createdAt, String updatedAt) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("project_id", projectId);
        values.put("project_type_id", projectTypeId);
        values.put("unit_id", unitId);
        values.put("financial_year_id", financialYearId);
        values.put("date_of_survey", dateOfSurvey);
        values.put("name_of_respondent", nameOfRespondent);
        values.put("mobile_number", mobileNumber);
        values.put("alternet_mobile_number", alternateMobileNumber);
        values.put("upload_respondent_photo", respondentPhoto); // insert BLOB
        values.put("state_id", stateId);
        values.put("district_id", districtId);
        values.put("block_id", blockId);
        values.put("panchayat_id", panchayat);
        values.put("village_id", villageId);
        values.put("total", total);
        values.put("created_at", createdAt);
        values.put("updated_at", updatedAt);
        return db.insert("baselines", null, values);
    }


    // ✅ Function to fetch seasons from DB
    public List<SpinnerItem> getAllSeasons() {
        List<SpinnerItem> seasonList = new ArrayList<>();
        seasonList.add(new SpinnerItem(0, "--Select--")); // Default option

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, name FROM seasons", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                seasonList.add(new SpinnerItem(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return seasonList;
    }


    public List<SpinnerItem> getCategoriesBySeason(long seasonId) {
        List<SpinnerItem> categoryList = new ArrayList<>();
      //  categoryList.add(new SpinnerItem(0, "--Select--"));
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, name FROM categories WHERE season_id = ?",
                new String[]{String.valueOf(seasonId)});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                categoryList.add(new SpinnerItem(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return categoryList;
    }


    // Get crops by categoryId
    public List<SpinnerItem> getCropsByCategory(long categoryId) {
        List<SpinnerItem> crops = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Add default option
       // crops.add(new SpinnerItem(0, "--Select--"));

        Cursor cursor = db.rawQuery("SELECT id, name FROM crops WHERE category_id = ?", new String[]{String.valueOf(categoryId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                crops.add(new SpinnerItem(id, name));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return crops;
    }


    public Cursor getBaselineByMobile(String mobileNumber, String name_of_beneficiary) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT projectId, mobile_number, name_of_beneficiary " +
                        "FROM water_user_groups " +
                        "WHERE mobile_number = ? AND name_of_beneficiary = ?",
                new String[]{mobileNumber, name_of_beneficiary}
        );
    }







    // 🔹 Helper: check if ANY table has data for user
    public boolean hasAnyDataForUser(String mobileNumber, String name_of_respondent) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] tables = {
                "crop_planning",
                "livestock",
                "other_allied_sector",
                "micro_enterprises",
                "daily_wage_labors",
                "sources_of_income"
        };

        for (String table : tables) {
            // Adjust the query to also filter by name_of_respondent
            Cursor c = db.rawQuery(
                    "SELECT id FROM " + table + " WHERE mobile_number=? AND name_of_beneficiary=? LIMIT 1",
                    new String[]{mobileNumber, name_of_respondent}
            );

            boolean hasData = c.moveToFirst();
            c.close();
            if (hasData) return true;
        }
        return false;
    }



    //view data section

    @SuppressLint("Range")
//    public List<CropDetail> getCropsByProject(String mobileNumber, String beneficiaryName) {
//        List<CropDetail> list = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursorcrop = db.rawQuery("SELECT * FROM crop_planning WHERE  mobile_number=? AND name_of_beneficiary=?",
//                new String[]{mobileNumber, beneficiaryName});
//
//        if (cursorcrop.moveToFirst()) {
//            do {
//                CropDetail crop = new CropDetail();
//                crop.setSeasonId(cursorcrop.getInt(cursorcrop.getColumnIndex("season_id")));
//                crop.setCategoryId(cursorcrop.getInt(cursorcrop.getColumnIndex("category_id")));
//                crop.setCropId(cursorcrop.getInt(cursorcrop.getColumnIndex("crop_id")));
//                crop.setArea(cursorcrop.getDouble(cursorcrop.getColumnIndex("area")));
//                crop.setProduction(cursorcrop.getDouble(cursorcrop.getColumnIndex("production")));
//                crop.setProductivity(cursorcrop.getDouble(cursorcrop.getColumnIndex("productivity")));
//                crop.setMarketRate(cursorcrop.getDouble(cursorcrop.getColumnIndex("market_rate")));
//                crop.setCost(cursorcrop.getDouble(cursorcrop.getColumnIndex("price")));
//                crop.setTotalIncome(cursorcrop.getDouble(cursorcrop.getColumnIndex("total_income")));
//                crop.setTotalIncome(cursorcrop.getDouble(cursorcrop.getColumnIndex("input_cost")));
//                crop.setNetIncome(cursorcrop.getDouble(cursorcrop.getColumnIndex("net_profit")));
//                list.add(crop);
//            } while (cursorcrop.moveToNext());
//        }
//        cursorcrop.close();
//        return list;
//    }

    // In DBHelper.java
    public List<CropDetail> getCropsByProject(String mobileNumber, String nameOfBeneficiary) {
        List<CropDetail> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM crop_planning WHERE mobile_number=? AND name_of_beneficiary=?",
                new String[]{mobileNumber, nameOfBeneficiary});

        if (cursor.moveToFirst()) {
            do {
                CropDetail crop = new CropDetail();
                crop.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                crop.setSeasonId(cursor.getInt(cursor.getColumnIndexOrThrow("season_id")));
                crop.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow("category_id")));
                crop.setCropId(cursor.getInt(cursor.getColumnIndexOrThrow("crop_id")));
                crop.setArea(cursor.getDouble(cursor.getColumnIndexOrThrow("area")));
                crop.setProduction(cursor.getDouble(cursor.getColumnIndexOrThrow("production")));
                crop.setProductivity(cursor.getDouble(cursor.getColumnIndexOrThrow("productivity")));
                crop.setMarketRate(cursor.getDouble(cursor.getColumnIndexOrThrow("market_rate")));
                crop.setTotalIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
                crop.setCost(cursor.getDouble(cursor.getColumnIndexOrThrow("input_cost")));
                crop.setNetIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("net_profit")));
                list.add(crop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }




        // In DBHelper.java
        public List<WaterHarvestingStructureDetail> getUploadedBeneficiariespre() {
            List<WaterHarvestingStructureDetail> list = new ArrayList<>();
            SQLiteDatabase db = this.getReadableDatabase();

            // ✅ Correct SQL: fetch one record per mobile number where upload status is 'True' or '1'
            String sql =
                    "SELECT " +
                            "b.name_of_respondent, " +
                            "v.villagename, " +          // village name
                            "b.mobile_number, " +
                            "s.statesname, " +           // state name
                            "d.districtname, " +         // district name
                            "bl.blockname, " +           // block name
                            "w.length, w.width, w.depth, w.latitude, w.longitude, " +
                            "l.plot_khata, " +           // plot number
                            "b.date_of_survey, " +
                            "b.onlineuploadstatus " +
                            "FROM baselines b " +
                            "INNER JOIN water_harvesting_structures w " +
                            "ON b.project_id = w.projectId AND b.mobile_number = w.mobile_number " +
                            "LEFT JOIN states s ON b.state_id = s.stateid " +
                            "LEFT JOIN districts d ON b.district_id = d.districtsid " +
                            "LEFT JOIN blocks bl ON b.block_id = bl.blockid " +
                            "LEFT JOIN villages v ON b.village_id = v.villageid " +
                            "LEFT JOIN lands l ON b.id = l.baseline_id " +
                            "WHERE b.onlineuploadstatus = 'True' " +
                            "AND TRIM(b.onlineuploadstatus) <> '' " +
                            "GROUP BY b.mobile_number";  // ✅ ensures one row per mobile number

            Cursor c = db.rawQuery(sql, null);

            if (c.moveToFirst()) {
                do {
                    String name = c.getString(c.getColumnIndexOrThrow("name_of_respondent"));
                    String village = c.getString(c.getColumnIndexOrThrow("villagename"));
                    String mobile = c.getString(c.getColumnIndexOrThrow("mobile_number"));
                    String state = c.getString(c.getColumnIndexOrThrow("statesname"));
                    String district = c.getString(c.getColumnIndexOrThrow("districtname"));
                    String block = c.getString(c.getColumnIndexOrThrow("blockname"));
                    double length = c.getDouble(c.getColumnIndexOrThrow("length"));
                    double width = c.getDouble(c.getColumnIndexOrThrow("width"));
                    double depth = c.getDouble(c.getColumnIndexOrThrow("depth"));
                    double latitude = c.getDouble(c.getColumnIndexOrThrow("latitude"));
                    double longitude = c.getDouble(c.getColumnIndexOrThrow("longitude"));
                    String plotNo = c.getString(c.getColumnIndexOrThrow("plot_khata"));
                    String measurementDate = c.getString(c.getColumnIndexOrThrow("date_of_survey"));
                    String onlineuploadstatus = c.getString(c.getColumnIndexOrThrow("onlineuploadstatus"));

                    // ✅ Add data to list
                    list.add(new WaterHarvestingStructureDetail(
                            name,
                            village,
                            block,
                            district,
                            state,
                            "Farm Pond",   // project type
                            plotNo,
                            measurementDate,
                            mobile,
                            length,
                            width,
                            depth,
                            latitude,
                            longitude,
                            onlineuploadstatus
                    ));
                } while (c.moveToNext());
            }

            c.close();
            db.close();
            return list;
        }


    // ==========================
// ✅ Insert or Update Method
// ==========================
    public void insertPreWorkLevel(SQLiteDatabase db,
                                   int projectId,
                                   String applicationCode,
                                   String plotKhata,
                                   String measurementDate,
                                   Double lat,
                                   Double longitude,  // parameter is fine, maps to "long"
                                   int projectTypeId,
                                   String tbmRemarks,
                                   String stations,
                                   Double bs,
                                   Double hi,
                                   Double averageLevel,
                                   String mobileNumber) {

        // ✅ Ensure safe defaults
        if (plotKhata == null) plotKhata = "";
        if (measurementDate == null) measurementDate = "";
        if (tbmRemarks == null) tbmRemarks = "";
        if (stations == null) stations = "";
        if (mobileNumber == null) mobileNumber = "";

        if (lat == null) lat = 0.0;
        if (longitude == null) longitude = 0.0;
        if (bs == null) bs = 0.0;
        if (hi == null) hi = 0.0;
        if (averageLevel == null) averageLevel = 0.0;

        // ✅ Duplicate check (project_id + mobile_number)
        Cursor cursor = db.rawQuery(
                "SELECT id FROM pre_work_level WHERE project_id = ? AND mobile_number = ?",
                new String[]{String.valueOf(projectId), mobileNumber}
        );

        boolean exists = (cursor != null && cursor.moveToFirst());
        if (cursor != null) cursor.close();

        ContentValues values = new ContentValues();
        values.put("project_id", projectId);
        values.put("application_code", applicationCode);
        values.put("plot_khata", plotKhata);
        values.put("measurement_date", measurementDate);
        values.put("lat", lat);
        values.put("long", longitude);   // ✅ must be "long" (not "longitude")
        values.put("project_type_id", projectTypeId);
        values.put("tbm_remarks", tbmRemarks);
        values.put("stations", stations);
        values.put("bs", bs);
        values.put("hi", hi);
        values.put("average_level", averageLevel);
        values.put("mobile_number", mobileNumber);

        if (exists) {
            // ✅ Update existing record
            db.update("pre_work_level", values, "project_id=? AND mobile_number=?",
                    new String[]{String.valueOf(projectId), mobileNumber});
        } else {
            // ✅ Insert new record (created_at, updated_at auto handled by DB)
            db.insert("pre_work_level", null, values);
        }
    }


    public boolean isPreWorkLevelExists(String mobile) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM pre_work_level WHERE mobile_number=? ",
                new String[]{mobile}
        );

        boolean exists = cursor.moveToFirst(); // true if at least 1 record exists
        cursor.close();
        return exists;
    }


    public boolean isMobileNumberAvailable(String mobileNumber) {

        if (mobileNumber == null || mobileNumber.isEmpty()) {
            return false;  // mobile number empty → not available
        }

        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT mobile_number FROM PostWorkMeasurement WHERE mobile_number = ? LIMIT 1";
        Cursor cursor = db.rawQuery(sql, new String[]{mobileNumber});

        boolean exists = cursor.moveToFirst(); // true = found, false = not found

        cursor.close();
        db.close();

        return exists;
    }




    public Cursor getPrelabelDetailsviewdetial(String mobile) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, bs, hi, average_level, tbm_remarks, stations, measurement_date " +
                        "FROM pre_work_level " +
                        "WHERE mobile_number=? " +
                        "ORDER BY id DESC",
                new String[]{mobile}
        );
    }


    // ✅ DBHelper method
    public List<WaterHarvestingStructureDetailpost> getUploadedBeneficiariespost() {
        List<WaterHarvestingStructureDetailpost> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // ✅ Debug uploaded count
        Cursor testCursor = db.rawQuery("SELECT COUNT(*) FROM pre_work_level WHERE onlineuploadstatus='1'", null);
        if (testCursor.moveToFirst()) {
            Log.d("DEBUG", "✅ Uploaded PreWorkLevel Rows = " + testCursor.getInt(0));
        }
        testCursor.close();

        // ✅ Full SQL Query (with Panchayat + Plotnumber)
        String sql =
                "SELECT " +
                        "p.mobile_number, p.plot_khata, p.measurement_date AS pre_measurement_date, " +
                        "p.lat AS pre_lat, p.long AS pre_long, p.tbm_remarks, p.average_level, p.stations, " +
                        "b.name_of_respondent, v.villagename, s.statesname, d.districtname, bl.blockname, " +
                        "pn.panchayatsname, " +  // ✅ Panchayat name
                        "w.length, w.width, w.depth, w.latitude AS w_lat, w.longitude AS w_long, " +
                        "b.date_of_survey, p.onlineuploadstatus " +
                        "FROM pre_work_level p " +
                        "LEFT JOIN baselines b ON b.mobile_number = p.mobile_number " +
                        "LEFT JOIN states s ON b.state_id = s.stateid " +
                        "LEFT JOIN districts d ON b.district_id = d.districtsid " +
                        "LEFT JOIN blocks bl ON b.block_id = bl.blockid " +
                        "LEFT JOIN panchayats pn ON b.panchayat_id = pn.panchayatsid " +  // ✅ Panchayat join
                        "LEFT JOIN villages v ON b.village_id = v.villageid " +
                        "LEFT JOIN water_harvesting_structures w " +
                        "ON b.project_id = w.projectId AND b.mobile_number = w.mobile_number " +
                        "WHERE p.onlineuploadstatus = '1' " +
                        "AND p.mobile_number IS NOT NULL " +
                        "ORDER BY p.created_at DESC";

        Log.d("SQL_QUERY", sql);

        Cursor c = db.rawQuery(sql, null);
        Log.d("SQL_COUNT", "Rows fetched: " + c.getCount());

        if (c.moveToFirst()) {
            do {
                String name = c.getString(c.getColumnIndexOrThrow("name_of_respondent"));
                String village = c.getString(c.getColumnIndexOrThrow("villagename"));
                String panchayat = c.getString(c.getColumnIndexOrThrow("panchayatsname")); // ✅ Panchayat
                String mobile = c.getString(c.getColumnIndexOrThrow("mobile_number"));
                String district = c.getString(c.getColumnIndexOrThrow("districtname"));
                String block = c.getString(c.getColumnIndexOrThrow("blockname"));
                String plotNo = c.getString(c.getColumnIndexOrThrow("plot_khata"));
                String measurementDate = c.getString(c.getColumnIndexOrThrow("date_of_survey"));
                String onlineuploadstatus = c.getString(c.getColumnIndexOrThrow("onlineuploadstatus"));
                String preMeasurementDate = c.getString(c.getColumnIndexOrThrow("pre_measurement_date"));
                String preLat = String.valueOf(c.getDouble(c.getColumnIndexOrThrow("pre_lat")));
                String preLong = String.valueOf(c.getDouble(c.getColumnIndexOrThrow("pre_long")));
                String tbmRemarks = c.getString(c.getColumnIndexOrThrow("tbm_remarks"));
                String avgLevel = String.valueOf(c.getDouble(c.getColumnIndexOrThrow("average_level")));
                String stations = c.getString(c.getColumnIndexOrThrow("stations"));

                double length = 0, width = 0, depth = 0, latitude = 0, longitude = 0;
                int lengthIndex = c.getColumnIndex("length");
                if (lengthIndex != -1 && !c.isNull(lengthIndex)) length = c.getDouble(lengthIndex);
                int widthIndex = c.getColumnIndex("width");
                if (widthIndex != -1 && !c.isNull(widthIndex)) width = c.getDouble(widthIndex);
                int depthIndex = c.getColumnIndex("depth");
                if (depthIndex != -1 && !c.isNull(depthIndex)) depth = c.getDouble(depthIndex);
                int latIndex = c.getColumnIndex("w_lat");
                if (latIndex != -1 && !c.isNull(latIndex)) latitude = c.getDouble(latIndex);
                int longIndex = c.getColumnIndex("w_long");
                if (longIndex != -1 && !c.isNull(longIndex)) longitude = c.getDouble(longIndex);

                // ✅ Add data to list
                list.add(new WaterHarvestingStructureDetailpost(
                        name != null ? name : "",
                        village != null ? village : "",
                        panchayat != null ? panchayat : "",
                        block != null ? block : "",
                        district != null ? district : "",
                        "Farm Pond",
                        (plotNo != null && !plotNo.isEmpty()) ? plotNo : (plotNo != null ? plotNo : ""), // ✅ fallback logic
                        measurementDate,
                        mobile,
                        length,
                        width,
                        depth,
                        latitude,
                        longitude,
                        onlineuploadstatus,
                        preMeasurementDate,
                        preLat,
                        preLong,
                        tbmRemarks + " | Station: " + (stations != null ? stations : ""),
                        avgLevel
                ));
            } while (c.moveToNext());
        } else {
            Log.d("SQL_RESULT", "⚠️ No records found with onlineuploadstatus='1'");
        }

        c.close();
        db.close();
        return list;
    }







}
