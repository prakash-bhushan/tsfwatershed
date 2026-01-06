package com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Adapter.DataAdapter;
import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class ViewOfflineCollectedDataActivity extends  AppCompatActivity {

    private EditText editTextMobile, editTextProjectId;
    private Button buttonSearch, buttonUpload;
    private RecyclerView recyclerView;
    private List<BaselineModel> resultList = new ArrayList<>();
    private DataAdapter adapter;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewofflinecollecteddata); // Your XML layout file

        editTextMobile = findViewById(R.id.editTextMobile);
        editTextProjectId = findViewById(R.id.editTextProjectId);
        buttonSearch = findViewById(R.id.buttonSearch);
        buttonUpload = findViewById(R.id.buttonUpload);
        recyclerView = findViewById(R.id.recyclerViewData);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DBHelper(this).getReadableDatabase();

        buttonSearch.setOnClickListener(v -> fetchData());
        buttonUpload.setOnClickListener(v -> uploadData());
    }

    @SuppressLint("Range")
    private void fetchData() {
        resultList.clear();
        String mobile = editTextMobile.getText().toString().trim();
        String projectId = editTextProjectId.getText().toString().trim();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM baselines WHERE mobile_number=? AND project_id=?",
                new String[]{mobile, projectId}
        );

        while (cursor.moveToNext()) {
            BaselineModel model = new BaselineModel();
            model.setId(cursor.getInt(cursor.getColumnIndex("id")));
            model.setRespondent(cursor.getString(cursor.getColumnIndex("name_of_respondent")));
            model.setMobile(cursor.getString(cursor.getColumnIndex("mobile_number")));
            resultList.add(model);
        }
        cursor.close();

        if (resultList.isEmpty()) {
            Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show();
        }

        adapter = new DataAdapter(resultList);
        recyclerView.setAdapter(adapter);
        buttonUpload.setEnabled(!resultList.isEmpty());
    }

    private void uploadData() {
        for (BaselineModel model : resultList) {
            Log.d("UPLOAD", "Uploading data for ID: " + model.getId());
            // TODO: Add upload logic here using Retrofit/Volley/etc.
        }
        Toast.makeText(this, "Upload triggered", Toast.LENGTH_SHORT).show();
    }
}
