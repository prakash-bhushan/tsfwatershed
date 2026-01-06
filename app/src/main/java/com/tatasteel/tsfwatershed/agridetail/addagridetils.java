package com.tatasteel.tsfwatershed.agridetail;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Adapter.DataAdapterofflinedata;
import com.tatasteel.tsfwatershed.Adapter.DataAdapterofflinedataaddmember;
import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.Model.BaselineModelGroupdetail;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Viewaddmemberdetialwithagridetilas;

import java.util.ArrayList;
import java.util.List;

public class addagridetils extends AppCompatActivity {
    String mobileNumber, name_of_respondent, date_of_survey, village;
    private EditText editTextMobile;
    private Button buttonSearch, btnclose;
    private RecyclerView recyclerView;
    private List<BaselineModelGroupdetail> resultList = new ArrayList<>();
    private DataAdapterofflinedataaddmember offlinedataadapteraddmember;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addagridetils);
        mobileNumber = getIntent().getStringExtra("mobile_number");
        name_of_respondent = getIntent().getStringExtra("name_of_respondent");
        date_of_survey = getIntent().getStringExtra("date_of_survey");
        village = getIntent().getStringExtra("village");

        editTextMobile = findViewById(R.id.editTextMobile);
        buttonSearch = findViewById(R.id.buttonSearch);
        btnclose = findViewById(R.id.btnclose);
        recyclerView = findViewById(R.id.recyclerViewData);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DBHelper(this).getReadableDatabase();
        loaddefultvalue();

        buttonSearch.setOnClickListener(v -> fetchData());
        btnclose.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), Viewaddmemberdetialwithagridetilas.class);
            startActivity(intent);
        });
    }

    @SuppressLint("Range")
    private void loaddefultvalue() {
        resultList.clear();
        Cursor cursor = db.rawQuery(
                "SELECT name_of_beneficiary, category, mobile_number FROM water_user_groups WHERE mobile_number = ?",
                new String[]{mobileNumber});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                BaselineModelGroupdetail model = new BaselineModelGroupdetail();
                model.setMemberName(cursor.getString(cursor.getColumnIndexOrThrow("name_of_beneficiary")));
                model.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                model.setMobile(cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
                model.setNameOfRespondent(name_of_respondent);
                model.setDateOfSurvey(date_of_survey);
                model.setVillage(village);
                resultList.add(model);
            } while (cursor.moveToNext());
            cursor.close();
        }
        if (resultList.isEmpty()) {
            Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show();
        }
        offlinedataadapteraddmember =
                new DataAdapterofflinedataaddmember(this, mobileNumber, name_of_respondent, date_of_survey, village);
        offlinedataadapteraddmember.setItems(resultList);
        recyclerView.setAdapter(offlinedataadapteraddmember);
    }

    @SuppressLint("Range")
    private void fetchData() {
        resultList.clear();
        String searchText = editTextMobile.getText().toString().trim();
        Cursor cursor = db.rawQuery(
                "SELECT name_of_beneficiary, category, mobile_number FROM water_user_groups " +
                        "WHERE mobile_number LIKE ? OR name_of_beneficiary LIKE ?",
                new String[]{"%" + searchText + "%", "%" + searchText + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                BaselineModelGroupdetail model = new BaselineModelGroupdetail();
                model.setMemberName(cursor.getString(cursor.getColumnIndexOrThrow("name_of_beneficiary")));
                model.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                model.setMobile(cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
                model.setNameOfRespondent(name_of_respondent);
                model.setDateOfSurvey(date_of_survey);
                model.setVillage(village);
                resultList.add(model);
            } while (cursor.moveToNext());
            cursor.close();
        }
        if (resultList.isEmpty()) {
            Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show();
        }
        offlinedataadapteraddmember.setItems(resultList);
    }
}