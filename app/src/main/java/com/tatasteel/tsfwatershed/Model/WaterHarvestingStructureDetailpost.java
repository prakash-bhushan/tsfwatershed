package com.tatasteel.tsfwatershed.Model;

public class WaterHarvestingStructureDetailpost {

    private String beneficiaryName;
    private String village;
    private String panchayat;
    private String block;
    private String district;
    private String projectType;
    private String plotNo;
    private String measurementDate;
    private String mobile;
    private String onlineuploadstatus;

    private double length;
    private double width;
    private double depth;
    private double latitude;
    private double longitude;

    private String preLat;
    private String preLong;
    private String tbmRemarks;
    private String avgLevel;

    // ✅ Correct Constructor (removed unused "level" parameter)
    public WaterHarvestingStructureDetailpost(String beneficiaryName, String village, String panchayat, String block,
                                              String district, String projectType, String plotNo, String measurementDate, String mobile,
                                              double length, double width, double depth, double latitude, double longitude,
                                              String onlineuploadstatus, String preLat, String preLong,
                                              String tbmRemarks, String avgLevel, String level) {
        this.beneficiaryName = beneficiaryName;
        this.village = village;
        this.panchayat = panchayat;
        this.block = block;
        this.district = district;
        this.projectType = projectType;
        this.plotNo = plotNo;
        this.measurementDate = measurementDate;
        this.mobile = mobile;
        this.length = length;
        this.width = width;
        this.depth = depth;
        this.latitude = latitude;
        this.longitude = longitude;
        this.onlineuploadstatus = onlineuploadstatus;
        this.preLat = preLat;
        this.preLong = preLong;
        this.tbmRemarks = tbmRemarks;
        this.avgLevel = avgLevel;
    }

    // ✅ Getters
    public String getBeneficiaryName() { return beneficiaryName; }
    public String getVillage() { return village; }
    public String getPanchayat() { return panchayat; }
    public String getBlock() { return block; }
    public String getDistrict() { return district; }
    public String getProjectType() { return projectType; }
    public String getPlotNo() { return plotNo; }
    public String getMeasurementDate() { return measurementDate; }
    public double getLength() { return length; }
    public double getWidth() { return width; }
    public double getDepth() { return depth; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getMobile() { return mobile; }
    public String getOnlineuploadstatus() { return onlineuploadstatus; }
    public String getPreLat() { return preLat; }
    public String getPreLong() { return preLong; }
    public String getTbmRemarks() { return tbmRemarks; }
    public String getAvgLevel() { return avgLevel; }

    // ✅ Setters
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }
    public void setVillage(String village) { this.village = village; }
    public void setPanchayat(String panchayat) { this.panchayat = panchayat; }
    public void setBlock(String block) { this.block = block; }
    public void setDistrict(String district) { this.district = district; }
    public void setProjectType(String projectType) { this.projectType = projectType; }
    public void setPlotNo(String plotNo) { this.plotNo = plotNo; }
    public void setMeasurementDate(String measurementDate) { this.measurementDate = measurementDate; }
    public void setLength(double length) { this.length = length; }
    public void setWidth(double width) { this.width = width; }
    public void setDepth(double depth) { this.depth = depth; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public void setOnlineuploadstatus(String onlineuploadstatus) { this.onlineuploadstatus = onlineuploadstatus; }
    public void setPreLat(String preLat) { this.preLat = preLat; }
    public void setPreLong(String preLong) { this.preLong = preLong; }
    public void setTbmRemarks(String tbmRemarks) { this.tbmRemarks = tbmRemarks; }
    public void setAvgLevel(String avgLevel) { this.avgLevel = avgLevel; }
}
