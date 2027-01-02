package com.oasis.unitconverter;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;

/**
 * Pure Java conversion engine for Length, Weight, Volume, and Temperature.
 * Kept independent of Android APIs so it can be unit-tested with standard JUnit/JDK.
 */
public class UnitConverterEngine {

    public enum Category {
        LENGTH("Length"),
        WEIGHT("Weight"),
        VOLUME("Volume"),
        TEMPERATURE("Temperature");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public static final double ABS_ZERO_CELSIUS = -273.15;

    private static final List<String> LENGTH_UNITS = Arrays.asList(
            "Millimetres (mm)",
            "Centimetres (cm)",
            "Metres (m)",
            "Kilometres (km)",
            "Inches (in)",
            "Feet (ft)",
            "Yards (yd)",
            "Miles (mi)"
    );

    private static final List<String> WEIGHT_UNITS = Arrays.asList(
            "Milligrams (mg)",
            "Grams (g)",
            "Kilograms (kg)",
            "Metric Tons (t)",
            "Ounces (oz)",
            "Pounds (lb)"
    );

    private static final List<String> VOLUME_UNITS = Arrays.asList(
            "Millilitres (mL)",
            "Litres (L)",
            "Cubic Metres (m³)",
            "Teaspoons (tsp)",
            "Tablespoons (tbsp)",
            "Cups (US)",
            "Gallons (US)"
    );

    private static final List<String> TEMPERATURE_UNITS = Arrays.asList(
            "Celsius (°C)",
            "Fahrenheit (°F)",
            "Kelvin (K)"
    );

    public static String[] getCategoryNames() {
        Category[] categories = Category.values();
        String[] names = new String[categories.length];
        for (int i = 0; i < categories.length; i++) {
            names[i] = categories[i].getDisplayName();
        }
        return names;
    }

    public static List<String> getUnits(Category category) {
        switch (category) {
            case LENGTH:
                return LENGTH_UNITS;
            case WEIGHT:
                return WEIGHT_UNITS;
            case VOLUME:
                return VOLUME_UNITS;
            case TEMPERATURE:
                return TEMPERATURE_UNITS;
            default:
                throw new IllegalArgumentException("Unsupported category: " + category);
        }
    }

    public static double convert(Category category, double value, String fromUnit, String toUnit) {
        if (fromUnit.equals(toUnit)) {
            if (category == Category.TEMPERATURE) {
                validateTemperature(value, fromUnit);
            }
            return value;
        }
        switch (category) {
            case LENGTH:
                return fromMetres(toMetres(value, fromUnit), toUnit);
            case WEIGHT:
                return fromKilograms(toKilograms(value, fromUnit), toUnit);
            case VOLUME:
                return fromLitres(toLitres(value, fromUnit), toUnit);
            case TEMPERATURE:
                return convertTemperature(value, fromUnit, toUnit);
            default:
                throw new IllegalArgumentException("Unsupported category: " + category);
        }
    }

    public static String extractShortUnit(String unitLabel) {
        int start = unitLabel.indexOf('(');
        int end = unitLabel.indexOf(')');
        if (start >= 0 && end > start) {
            return unitLabel.substring(start + 1, end);
        }
        return unitLabel;
    }

    public static String formatValue(double value) {
        if (value == 0.0) {
            return "0";
        }
        double abs = Math.abs(value);
        if (abs >= 1e9 || abs < 1e-6) {
            return new DecimalFormat("0.######E0").format(value);
        }
        return new DecimalFormat("#,##0.######").format(value);
    }

    private static double toMetres(double value, String unit) {
        switch (unit) {
            case "Millimetres (mm)":
                return value * 0.001;
            case "Centimetres (cm)":
                return value * 0.01;
            case "Metres (m)":
                return value;
            case "Kilometres (km)":
                return value * 1000.0;
            case "Inches (in)":
                return value * 0.0254;
            case "Feet (ft)":
                return value * 0.3048;
            case "Yards (yd)":
                return value * 0.9144;
            case "Miles (mi)":
                return value * 1609.344;
            default:
                throw new IllegalArgumentException("Unknown length unit: " + unit);
        }
    }

    private static double fromMetres(double metres, String unit) {
        switch (unit) {
            case "Millimetres (mm)":
                return metres / 0.001;
            case "Centimetres (cm)":
                return metres / 0.01;
            case "Metres (m)":
                return metres;
            case "Kilometres (km)":
                return metres / 1000.0;
            case "Inches (in)":
                return metres / 0.0254;
            case "Feet (ft)":
                return metres / 0.3048;
            case "Yards (yd)":
                return metres / 0.9144;
            case "Miles (mi)":
                return metres / 1609.344;
            default:
                throw new IllegalArgumentException("Unknown length unit: " + unit);
        }
    }

    private static double toKilograms(double value, String unit) {
        switch (unit) {
            case "Milligrams (mg)":
                return value * 1e-6;
            case "Grams (g)":
                return value * 0.001;
            case "Kilograms (kg)":
                return value;
            case "Metric Tons (t)":
                return value * 1000.0;
            case "Ounces (oz)":
                return value * 0.028349523125;
            case "Pounds (lb)":
                return value * 0.45359237;
            default:
                throw new IllegalArgumentException("Unknown weight unit: " + unit);
        }
    }

    private static double fromKilograms(double kg, String unit) {
        switch (unit) {
            case "Milligrams (mg)":
                return kg / 1e-6;
            case "Grams (g)":
                return kg / 0.001;
            case "Kilograms (kg)":
                return kg;
            case "Metric Tons (t)":
                return kg / 1000.0;
            case "Ounces (oz)":
                return kg / 0.028349523125;
            case "Pounds (lb)":
                return kg / 0.45359237;
            default:
                throw new IllegalArgumentException("Unknown weight unit: " + unit);
        }
    }

    private static double toLitres(double value, String unit) {
        switch (unit) {
            case "Millilitres (mL)":
                return value * 0.001;
            case "Litres (L)":
                return value;
            case "Cubic Metres (m³)":
                return value * 1000.0;
            case "Teaspoons (tsp)":
                return value * 0.00492892159375;
            case "Tablespoons (tbsp)":
                return value * 0.01478676478125;
            case "Cups (US)":
                return value * 0.2365882365;
            case "Gallons (US)":
                return value * 3.785411784;
            default:
                throw new IllegalArgumentException("Unknown volume unit: " + unit);
        }
    }

    private static double fromLitres(double litres, String unit) {
        switch (unit) {
            case "Millilitres (mL)":
                return litres / 0.001;
            case "Litres (L)":
                return litres;
            case "Cubic Metres (m³)":
                return litres / 1000.0;
            case "Teaspoons (tsp)":
                return litres / 0.00492892159375;
            case "Tablespoons (tbsp)":
                return litres / 0.01478676478125;
            case "Cups (US)":
                return litres / 0.2365882365;
            case "Gallons (US)":
                return litres / 3.785411784;
            default:
                throw new IllegalArgumentException("Unknown volume unit: " + unit);
        }
    }

    private static void validateTemperature(double value, String fromUnit) {
        double celsius = toCelsius(value, fromUnit);
        if (celsius < ABS_ZERO_CELSIUS - 1e-9) {
            throw new IllegalArgumentException(
                    "Value cannot be below absolute zero (-273.15 °C / -459.67 °F / 0 K)."
            );
        }
    }

    private static double toCelsius(double value, String unit) {
        switch (unit) {
            case "Celsius (°C)":
                return value;
            case "Fahrenheit (°F)":
                return (value - 32.0) * 5.0 / 9.0;
            case "Kelvin (K)":
                return value - 273.15;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + unit);
        }
    }

    private static double convertTemperature(double value, String fromUnit, String toUnit) {
        validateTemperature(value, fromUnit);
        double celsius = toCelsius(value, fromUnit);
        switch (toUnit) {
            case "Celsius (°C)":
                return celsius;
            case "Fahrenheit (°F)":
                return celsius * 9.0 / 5.0 + 32.0;
            case "Kelvin (K)":
                return celsius + 273.15;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + toUnit);
        }
    }
}
