package com.tatasteel.tsfwatershed.Adapter;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Model.BaselineModel;
import com.tatasteel.tsfwatershed.Model.BaselineModelGroupdetail;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Utility.DBHelper;
import com.tatasteel.tsfwatershed.agridetail.Viewandupdateagridetail;
import com.tatasteel.tsfwatershed.agridetail.agridetail;

import java.util.ArrayList;
import java.util.List;

public class DataAdapterofflinedataaddmember extends RecyclerView.Adapter<DataAdapterofflinedataaddmember.ViewHolder> {

    private List<BaselineModelGroupdetail> baselineModelGroupdetails = new ArrayList<>();
    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private String sessionRespondent, sessionSurveyDate, sessionVillage;

    // ✅ Constructor
    public DataAdapterofflinedataaddmember(Context context,
                                           String sessionMobile,
                                           String sessionRespondent,
                                           String sessionSurveyDate,
                                           String sessionVillage) {
        this.dbHelper = new DBHelper(context);
        this.db = dbHelper.getReadableDatabase();
        this.sessionRespondent = sessionRespondent;
        this.sessionSurveyDate = sessionSurveyDate;
        this.sessionVillage = sessionVillage;
        this.baselineModelGroupdetails = loadBaselineDatagroup(db, sessionMobile);
    }

    // ✅ Optional setter to refresh list
    public void setItems(List<BaselineModelGroupdetail> list) {
        this.baselineModelGroupdetails = list;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtVillage, textNameofRespondent, txtmembername, txtcategry, txtsurveydate;
        Button btnaddagridata;

        public ViewHolder(View itemView) {
            super(itemView);
            txtVillage = itemView.findViewById(R.id.txtVillage);
            textNameofRespondent = itemView.findViewById(R.id.textNameofRespondent);
            txtmembername = itemView.findViewById(R.id.txtmembername);
            txtcategry = itemView.findViewById(R.id.txtcategry);
            txtsurveydate = itemView.findViewById(R.id.txtsurveydate);
            btnaddagridata = itemView.findViewById(R.id.btnaddagridata);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_baselineofflinedataaddmorebygroup, parent, false);
        return new ViewHolder(view);
    }

    private List<BaselineModelGroupdetail> loadBaselineDatagroup(SQLiteDatabase db, String mobileNumber) {
        List<BaselineModelGroupdetail> list = new ArrayList<>();
        String query = "SELECT name_of_beneficiary, category, mobile_number FROM water_user_groups WHERE mobile_number = ?";
        Cursor cursor = db.rawQuery(query, new String[]{mobileNumber});
        if (cursor.moveToFirst()) {
            do {
                BaselineModelGroupdetail model = new BaselineModelGroupdetail();
                model.setMemberName(cursor.getString(cursor.getColumnIndexOrThrow("name_of_beneficiary")));
                model.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                model.setMobile(cursor.getString(cursor.getColumnIndexOrThrow("mobile_number")));
                model.setNameOfRespondent(sessionRespondent);
                model.setDateOfSurvey(sessionSurveyDate);
                model.setVillage(sessionVillage);
                list.add(model);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        BaselineModelGroupdetail model = baselineModelGroupdetails.get(position);
        holder.txtmembername.setText(Html.fromHtml("<b>Member:</b> " + safeString(model.getMemberName())));
        holder.txtcategry.setText(Html.fromHtml("<b>Category:</b> " + safeString(model.getCategory())));
        holder.textNameofRespondent.setText(Html.fromHtml("<b>Respondent:</b> " + safeString(model.getNameOfRespondent())));
        holder.txtsurveydate.setText(Html.fromHtml("<b>Survey Date:</b> " + safeString(model.getDateOfSurvey())));
        holder.txtVillage.setText(Html.fromHtml("<b>Village:</b> " + safeString(model.getVillage())));

        boolean hasAnyData = dbHelper.hasAnyDataForUser(model.getMobile(), model.getMemberName());
        if (hasAnyData) {
            holder.btnaddagridata.setText("Edit");
            holder.btnaddagridata.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#008000")));
        } else {
            holder.btnaddagridata.setText("Add");
            holder.btnaddagridata.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1976D2")));
        }

        holder.btnaddagridata.setOnClickListener(v -> {
            String buttonText = holder.btnaddagridata.getText().toString();
if("Edit".equals(buttonText)) {

//    Intent intent = new Intent(v.getContext(), agridetail.class);
//    intent.putExtra("mobile_number", model.getMobile());
//    intent.putExtra("name_of_respondent", model.getMemberName());
//    intent.putExtra("date_of_survey", model.getDateOfSurvey());
//    intent.putExtra("village", model.getVillage());
//    intent.putExtra("button_text", buttonText); // <-- new line
//    v.getContext().startActivity(intent);


//    Intent intent = new Intent(v.getContext(), Viewandupdateagridetail.class);
//    intent.putExtra("mobile_number", model.getMobile());
//    intent.putExtra("name_of_respondent", model.getMemberName());
//    intent.putExtra("date_of_survey", model.getDateOfSurvey());
//    intent.putExtra("village", model.getVillage());
//    intent.putExtra("button_text", buttonText); // <-- new line
//    v.getContext().startActivity(intent);
}
else {
    Intent intent = new Intent(v.getContext(), agridetail.class);
    intent.putExtra("mobile_number", model.getMobile());
    intent.putExtra("name_of_respondent", model.getMemberName());
    intent.putExtra("date_of_survey", model.getDateOfSurvey());
    intent.putExtra("village", model.getVillage());
    intent.putExtra("button_text", buttonText); // <-- new line
    v.getContext().startActivity(intent);
}
        });
    }

    private String safeString(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public int getItemCount() {
        return baselineModelGroupdetails.size();
    }
}