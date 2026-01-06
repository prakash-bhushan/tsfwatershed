package com.tatasteel.tsfwatershed.Adapter;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.agridetail.addagridetils;
import com.tatasteel.tsfwatershed.agridetail.agridetail;

import java.util.ArrayList;
import java.util.List;
public class DataAdapterofflinedata extends RecyclerView.Adapter<DataAdapterofflinedata.ViewHolder>  {
    private List<BaselineModel> baselineList;
    private DBHelper dbHelper;
    private SQLiteDatabase db;


    // ✅ Constructor now takes list, not context
    public DataAdapterofflinedata(List<BaselineModel> baselineList) {
        this.baselineList = baselineList;
    }

    public DataAdapterofflinedata(Context context) {
        dbHelper = new DBHelper(context);
        db = dbHelper.getReadableDatabase();
        baselineList = loadBaselineData(db);  // ✅ Always load here
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRespondent, tvMobile,tvUnit,tvDist,tvBlock,tvPanchayat,tvVillage,tvWhsCode,tvSurveyDate;
        Button btnaddmember, btnupload,btnview;

        public ViewHolder(View itemView) {
            super(itemView);
            tvRespondent = itemView.findViewById(R.id.tvRespondent);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            tvUnit = itemView.findViewById(R.id.tvUnit);
            tvDist = itemView.findViewById(R.id.tvDist);
            tvBlock = itemView.findViewById(R.id.tvBlock);
            tvPanchayat = itemView.findViewById(R.id.tvPanchayat);
            tvVillage = itemView.findViewById(R.id.tvVillage);
          //  tvWhsCode = itemView.findViewById(R.id.tvWhsCode);
            tvSurveyDate = itemView.findViewById(R.id.tvSurveyDate);
            btnview = itemView.findViewById(R.id.btnview);
            btnaddmember = itemView.findViewById(R.id.btnaddmember);
            btnupload = itemView.findViewById(R.id.btnupload);
        }
    }

    @Override
    public DataAdapterofflinedata.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_baselineofflinedataaddmore, parent, false);
        dbHelper = new DBHelper(view.getContext());
        db = dbHelper.getReadableDatabase();
        baselineList = loadBaselineData(db);
        return new ViewHolder(view);
    }

    public List<BaselineModel> loadBaselineData(SQLiteDatabase db) {
        List<BaselineModel> list = new ArrayList<>();

        String query = "SELECT b.id, b.name_of_respondent, b.mobile_number, b.date_of_survey, " +
                "u.name AS unit_name, " +
                "d.districtname AS district_name, " +
                "bl.blockname AS block_name, " +
                "p.panchayatsname AS panchayat_name, " +
                "v.villagename AS village_name " +
                "FROM baselines b " +
                "LEFT JOIN units u ON b.unit_id = u.id " +
                "LEFT JOIN districts d ON b.district_id = d.districtsid " +
                "LEFT JOIN blocks bl ON b.block_id = bl.blockid " +
                "LEFT JOIN panchayats p ON b.panchayat_id = p.panchayatsid " +
                "LEFT JOIN villages v ON b.village_id = v.villageid";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                BaselineModel model = new BaselineModel();
                model.setRespondent(cursor.getString(cursor.getColumnIndexOrThrow("name_of_respondent")));
                model.setMobile(cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
                model.setSurveyDate(cursor.getString(cursor.getColumnIndexOrThrow("date_of_survey")));
                model.setUnit(cursor.getString(cursor.getColumnIndexOrThrow("unit_name")));
                model.setDist(cursor.getString(cursor.getColumnIndexOrThrow("district_name")));
                model.setBlock(cursor.getString(cursor.getColumnIndexOrThrow("block_name")));
                model.setPanchayat(cursor.getString(cursor.getColumnIndexOrThrow("panchayat_name")));
                model.setVillage(cursor.getString(cursor.getColumnIndexOrThrow("village_name")));
                list.add(model);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return list;
    }




    @Override
    public void onBindViewHolder(DataAdapterofflinedata.ViewHolder holder, int position) {
        // Get model from list
        BaselineModel model = baselineList.get(position);
        // Bind values safely (avoid null issues)
        holder.tvRespondent.setText(Html.fromHtml("<b><font color='#3F51B5'>Beneficiary:</font></b> " + safeString(model.getRespondent())));
        holder.tvMobile.setText(Html.fromHtml("<b><font color='#3F51B5'>Mobile:</font></b> " + safeString(model.getMobile())));
        holder.tvUnit.setText(Html.fromHtml("<b><font color='#3F51B5'>Unit:</font></b> " + safeString(model.getUnit())));
        holder.tvDist.setText(Html.fromHtml("<b><font color='#3F51B5'>District:</font></b> " + safeString(model.getDist())));
        holder.tvBlock.setText(Html.fromHtml("<b><font color='#3F51B5'>Block:</font></b> " + safeString(model.getBlock())));
        holder.tvPanchayat.setText(Html.fromHtml("<b><font color='#3F51B5'>Panchayat:</font></b> " + safeString(model.getPanchayat())));
        holder.tvVillage.setText(Html.fromHtml("<b><font color='#3F51B5'>Village:</font></b> " + safeString(model.getVillage())));
        holder.tvSurveyDate.setText(Html.fromHtml("<b><font color='#3F51B5'>Survey Date:</font></b> " + safeString(model.getSurveyDate())));
        // Button action
        holder.btnaddmember.setOnClickListener(v -> {
            opennewactivity(v.getContext(), model.getRespondent(),model.getMobile(),model.getSurveyDate(),model.getVillage());
        });
    }

    // Utility function to avoid null text
    private String safeString(String value) {
        return value == null ? "" : value.trim();
    }


    private void opennewactivity(Context context, String name_of_respondent,String mobile,String date_of_survey,String village) {
        Intent intent = new Intent(context, addagridetils.class);
        intent.putExtra("mobile_number", mobile);
        intent.putExtra("name_of_respondent", name_of_respondent);
        intent.putExtra("date_of_survey", date_of_survey);
        intent.putExtra("village", village);


        context.startActivity(intent);
    }

    @Override
    public int getItemCount() {
        return baselineList.size(); // ✅ now correct
    }
}