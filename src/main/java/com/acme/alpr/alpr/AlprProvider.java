package com.acme.alpr.alpr;

import java.util.List;

public interface AlprProvider {
    List<PlateDetection> recognize(byte[] imageBytes) throws Exception;
}

