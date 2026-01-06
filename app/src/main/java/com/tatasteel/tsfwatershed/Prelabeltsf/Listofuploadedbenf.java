package com.tatasteel.tsfwatershed.Prelabeltsf;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Adapter.WaterStructureDetailAdapter;
import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetail;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class Listofuploadedbenf extends AppCompatActivity {
    RecyclerView recyclerView;
    WaterStructureDetailAdapter adapter;
    List<WaterHarvestingStructureDetail> list;
Button btnclose;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listofuploadedbenf);
        recyclerView = findViewById(R.id.recyclerViewBaselines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnclose = findViewById(R.id.btnclose);
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });


        DBHelper dbHelper = new DBHelper(this);
        list = dbHelper.getUploadedBeneficiariespre();
        adapter = new WaterStructureDetailAdapter(this, list);
        recyclerView.setAdapter(adapter);
        btnclose.setOnClickListener(v -> finish());

    }
}