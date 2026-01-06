package com.tatasteel.tsfwatershed.Postlabel;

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
import com.tatasteel.tsfwatershed.Adapter.WaterStructureDetailAdapterpost;
import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetail;
import com.tatasteel.tsfwatershed.Model.WaterHarvestingStructureDetailpost;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;

import java.util.List;

public class Listofpostlabelbenf extends AppCompatActivity {
    RecyclerView recyclerView;
    WaterStructureDetailAdapterpost adapter;
    List<WaterHarvestingStructureDetailpost> list;
    Button btnclose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listofpostlabelbenf);

        recyclerView = findViewById(R.id.recyclerpre);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnclose = findViewById(R.id.btnclose);
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        DBHelper dbHelper = new DBHelper(this);
        list = dbHelper.getUploadedBeneficiariespost();
        adapter = new WaterStructureDetailAdapterpost(this, list);
        recyclerView.setAdapter(adapter);
        btnclose.setOnClickListener(v -> finish());

    }
}