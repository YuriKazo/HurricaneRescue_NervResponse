package com.location;

import java.util.regex.Pattern;

public final class GeocodingPolicy {
    private GeocodingPolicy() { }

    public static boolean isPreciseMatch(String query, String layer, String matchType,
            String accuracy, double confidence, String houseNumber, String postalCode, String region) {
        if (!"address".equals(layer) || !"exact".equals(matchType)
                || !"point".equals(accuracy) || !Double.isFinite(confidence) || confidence < 0.9) return false;
        var number = Pattern.compile("^\\s*(\\d+[A-Za-z]?(?:-\\d+)?)\\b").matcher(query);
        if (number.find() && !number.group(1).equalsIgnoreCase(houseNumber)) return false;
        var zip = Pattern.compile("\\b(\\d{5})(?:-\\d{4})?\\s*$").matcher(query);
        if (zip.find()) {
            if (postalCode == null || !postalCode.startsWith(zip.group(1))) return false;
            var state = Pattern.compile("\\b([A-Za-z]{2})[,\\s]+" + zip.group(1)).matcher(query);
            if (state.find() && !state.group(1).equalsIgnoreCase(region)) return false;
        }
        return true;
    }

    public static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double a = Math.pow(Math.sin(Math.toRadians(lat2 - lat1) / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(Math.toRadians(lon2 - lon1) / 2), 2);
        return 6371000 * 2 * Math.asin(Math.sqrt(Math.min(1, a)));
    }
}
