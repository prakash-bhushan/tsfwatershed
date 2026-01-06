package com.tatasteel.tsfwatershed.Model;

public class WaterHarvestingStructureDetail {
    private String beneficiaryName, village, panchayat, block, district, projectType, plotNo, measurementDate,mobile,onlineuploadstatus;
    private double length, width, depth, latitude, longitude;

    public WaterHarvestingStructureDetail(String beneficiaryName, String village, String panchayat, String block,
                                          String district, String projectType, String plotNo, String measurementDate,String mobile,
                                          double length, double width, double depth, double latitude, double longitude,String onlineuploadstatus) {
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
        this.onlineuploadstatus =onlineuploadstatus;

    }

    // Getters…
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

    public String getMobile() {
        return mobile;
    }
    public String getOnlineuploadstatus() {
        return onlineuploadstatus;
    }
}

