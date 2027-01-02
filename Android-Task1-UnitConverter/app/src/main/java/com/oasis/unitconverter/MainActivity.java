package com.oasis.unitconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * MainActivity for the Unit Converter application.
 * Supports Length, Weight, Volume, and Temperature conversions with input validation.
 */
public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory;
    private Spinner spinnerFromUnit;
    private Spinner spinnerToUnit;
    private EditText editInputValue;
    private Button btnConvert;
    private Button btnClear;
    private ImageButton btnSwap;
    private TextView textResult;
    private TextView textResultFormula;

    private UnitConverterEngine.Category currentCategory = UnitConverterEngine.Category.LENGTH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupCategorySpinner();
        setupListeners();
    }

    private void bindViews() {
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFromUnit = findViewById(R.id.spinnerFromUnit);
        spinnerToUnit = findViewById(R.id.spinnerToUnit);
        editInputValue = findViewById(R.id.editInputValue);
        btnConvert = findViewById(R.id.btnConvert);
        btnClear = findViewById(R.id.btnClear);
        btnSwap = findViewById(R.id.btnSwap);
        textResult = findViewById(R.id.textResult);
        textResultFormula = findViewById(R.id.textResultFormula);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                UnitConverterEngine.getCategoryNames()
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = UnitConverterEngine.Category.values()[position];
                updateUnitSpinners(currentCategory);
                resetResultDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Keep current selection
            }
        });

        updateUnitSpinners(currentCategory);
    }

    private void updateUnitSpinners(UnitConverterEngine.Category category) {
        List<String> units = UnitConverterEngine.getUnits(category);
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                units
        );
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromUnit.setAdapter(unitAdapter);
        spinnerToUnit.setAdapter(unitAdapter);

        // Pick sensible distinct defaults
        if (category == UnitConverterEngine.Category.LENGTH && units.size() > 2) {
            spinnerFromUnit.setSelection(1); // Centimetres
            spinnerToUnit.setSelection(4);   // Inches
        } else if (units.size() > 1) {
            spinnerFromUnit.setSelection(0);
            spinnerToUnit.setSelection(1);
        }
    }

    private void setupListeners() {
        btnConvert.setOnClickListener(v -> performConversion());

        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFromUnit.getSelectedItemPosition();
            int toPos = spinnerToUnit.getSelectedItemPosition();
            spinnerFromUnit.setSelection(toPos);
            spinnerToUnit.setSelection(fromPos);

            if (!editInputValue.getText().toString().trim().isEmpty()) {
                performConversion();
            }
        });

        btnClear.setOnClickListener(v -> {
            editInputValue.setText("");
            resetResultDisplay();
        });
    }

    private void performConversion() {
        String rawInput = editInputValue.getText().toString().trim();

        if (rawInput.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_input, Toast.LENGTH_SHORT).show();
            editInputValue.setError(getString(R.string.error_empty_input));
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(rawInput);
        } catch (NumberFormatException ex) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            editInputValue.setError(getString(R.string.error_invalid_number));
            return;
        }

        if (Double.isNaN(inputValue) || Double.isInfinite(inputValue)) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentCategory != UnitConverterEngine.Category.TEMPERATURE && inputValue < 0) {
            Toast.makeText(this, R.string.error_negative_value, Toast.LENGTH_SHORT).show();
            editInputValue.setError(getString(R.string.error_negative_value));
            return;
        }

        String fromUnit = (String) spinnerFromUnit.getSelectedItem();
        String toUnit = (String) spinnerToUnit.getSelectedItem();

        try {
            double result = UnitConverterEngine.convert(currentCategory, inputValue, fromUnit, toUnit);
            String formattedInput = UnitConverterEngine.formatValue(inputValue);
            String formattedResult = UnitConverterEngine.formatValue(result);
            String fromShort = UnitConverterEngine.extractShortUnit(fromUnit);
            String toShort = UnitConverterEngine.extractShortUnit(toUnit);

            textResult.setText(formattedResult + " " + toShort);
            textResultFormula.setText(formattedInput + " " + fromShort + " = " + formattedResult + " " + toShort);
        } catch (IllegalArgumentException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_LONG).show();
            resetResultDisplay();
        }
    }

    private void resetResultDisplay() {
        textResult.setText(R.string.result_placeholder);
        textResultFormula.setText(R.string.result_formula_hint);
    }
}
