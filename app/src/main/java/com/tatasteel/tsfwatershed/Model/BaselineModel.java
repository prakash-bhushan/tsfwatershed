package com.tatasteel.tsfwatershed.Model;

public class BaselineModel {
    private int id;
    private String respondent;
    private String mobile;
    private String surveyDate;
    private String unit;
    private String dist;
    private String block;
    private String panchayat;
   // private String village;
   private String village;
    private String onlineuploadstatus; // ✅ new field

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRespondent() { return respondent; }
    public void setRespondent(String respondent) { this.respondent = respondent; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getSurveyDate() { return surveyDate; }
    public void setSurveyDate(String surveyDate) { this.surveyDate = surveyDate; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDist() { return dist; }
    public void setDist(String dist) { this.dist = dist; }

    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }

    public String getPanchayat() { return panchayat; }
    public void setPanchayat(String panchayat) { this.panchayat = panchayat; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    // constructor + getters/setters
    public String getOnlineuploadstatus() {
        return onlineuploadstatus;
    }

    public void setOnlineuploadstatus(String onlineuploadstatus) {
        this.onlineuploadstatus = onlineuploadstatus;
    }


}
