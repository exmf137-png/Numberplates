package com.acme.alpr.alpr;

public class PlateDetection {
    private final String plate;
    private final double confidence;

    public PlateDetection(String plate, double confidence) {
        this.plate = plate;
        this.confidence = confidence;
    }

    public String getPlate() {
        return plate;
    }

    public double getConfidence() {
        return confidence;
    }
}

