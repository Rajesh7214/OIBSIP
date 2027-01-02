package com.oasis.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity for the Calculator app.
 * Uses GridLayout for the keypad and delegates all arithmetic to CalculatorEngine.
 */
public class MainActivity extends AppCompatActivity {

    private final CalculatorEngine engine = new CalculatorEngine();
    private TextView textHistory;
    private TextView textDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textHistory = findViewById(R.id.textHistory);
        textDisplay = findViewById(R.id.textDisplay);

        bindDigitButtons();
        bindOperatorButtons();
        bindActionButtons();
        updateDisplay();
    }

    private void bindDigitButtons() {
        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };
        for (int id : digitIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                char digit = btn.getText().charAt(0);
                engine.appendDigit(digit);
                updateDisplay();
            });
        }
    }

    private void bindOperatorButtons() {
        int[] opIds = {R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide};
        for (int id : opIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                char op = btn.getText().charAt(0);
                engine.appendOperator(op);
                updateDisplay();
            });
        }
    }

    private void bindActionButtons() {
        findViewById(R.id.btnDecimal).setOnClickListener(v -> {
            engine.appendDecimal();
            updateDisplay();
        });

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            engine.clear();
            updateDisplay();
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            engine.backspace();
            updateDisplay();
        });

        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            engine.evaluate();
            updateDisplay();
        });
    }

    private void updateDisplay() {
        textHistory.setText(engine.getLastResult());
        textDisplay.setText(engine.getExpression());
    }
}
