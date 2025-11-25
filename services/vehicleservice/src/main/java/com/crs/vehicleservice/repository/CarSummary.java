package com.crs.vehicleservice.repository;

import java.util.List;

public interface CarSummary {
    Long getId();
    String getBrand();
    String getColor();
    String getCategory();
    String getModel();
    int getYear();
    String getEngine();
    List<String> getFeatures();
    List<String> getImages();
}