package com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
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

import com.tatasteel.tsfwatershed.Adapter.DataAdapter;
import com.tatasteel.tsfwatershed.Home.Homedashbord;
import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Uploadbenfdetail extends AppCompatActivity {
    private EditText editTextMobile, editTextProjectId;
    private Button buttonSearch, buttonUpload,btnclose;
    private RecyclerView recyclerView;
    private List<BaselineModel> resultList = new ArrayList<>();
    private DataAdapter adapter;
    private SQLiteDatabase db;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_uploadbenfdetail);
        editTextMobile = findViewById(R.id.editTextMobile);
      //  editTextProjectId = findViewById(R.id.editTextProjectId);
        buttonSearch = findViewById(R.id.buttonSearch);
//        buttonUpload = findViewById(R.id.buttonUpload);
        btnclose =findViewById(R.id.btnclose);
        recyclerView = findViewById(R.id.recyclerViewData);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DBHelper(this).getReadableDatabase();
       loaddefultvalue();

        buttonSearch.setOnClickListener(v -> fetchData());
//        buttonUpload.setOnClickListener(v -> uploadData());

        btnclose.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), Homedashbord.class);
            startActivity(intent);
        });

    }



    @SuppressLint("Range")
    private void loaddefultvalue() {
        resultList.clear();
        Cursor cursor = db.rawQuery("SELECT * FROM baselines", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                BaselineModel model = new BaselineModel();
                model.setId(cursor.getInt(cursor.getColumnIndex("id")));
                model.setRespondent(cursor.getString(cursor.getColumnIndex("name_of_respondent")));
                model.setMobile(cursor.getString(cursor.getColumnIndex("mobile_number")));
                model.setOnlineuploadstatus(cursor.getString(cursor.getColumnIndex("onlineuploadstatus"))); // ✅ FIX
                resultList.add(model);
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (adapter == null) {
            adapter = new DataAdapter(resultList);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    @SuppressLint("Range")
    private void fetchData() {
        resultList.clear();
        String mobile = editTextMobile.getText().toString().trim();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM baselines WHERE mobile_number LIKE ? OR name_of_respondent LIKE ?",
                new String[]{"%" + mobile + "%", "%" + mobile + "%"}
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                BaselineModel model = new BaselineModel();
                model.setId(cursor.getInt(cursor.getColumnIndex("id")));
                model.setRespondent(cursor.getString(cursor.getColumnIndex("name_of_respondent")));
                model.setMobile(cursor.getString(cursor.getColumnIndex("mobile_number")));
                model.setOnlineuploadstatus(cursor.getString(cursor.getColumnIndex("onlineuploadstatus"))); // ✅ FIX
                resultList.add(model);
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (adapter == null) {
            adapter = new DataAdapter(resultList);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }




}
