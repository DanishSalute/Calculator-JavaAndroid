package com.calculator.ioslike; // Replace with your actual package name

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private TextView resultTextView;
    private TextView historyTextView;

    // Calculator State
    private String currentNumber = "0";
    private Double previousNumber = null;
    private String currentOperation = null;
    private boolean waitingForNewNumber = true;
    private boolean calculated = false;

    // Formatter to handle large numbers and floating points cleanly
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        resultTextView = findViewById(R.id.resultTextView);
        historyTextView = findViewById(R.id.historyTextView);

        // Initial display update
        updateDisplay();
    }

    /**
     * Common handler for all button clicks defined in XML using android:onClick="onButtonClick".
     */
    public void onButtonClick(View v) {
        Button b = (Button) v;
        String buttonText = b.getText().toString();

        // Check if the current result is an error state
        if (currentNumber.equals("Error")) {
            if (buttonText.equals("AC")) {
                clearAll();
            }
            return; // Ignore other inputs until AC is pressed
        }

        switch (buttonText) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                inputDigit(buttonText);
                break;
            case ".":
                inputDecimal();
                break;
            case "AC":
                clearAll();
                break;
            case "±":
                toggleSign();
                break;
            case "%":
                calculatePercentage();
                break;
            case "+":
            case "−": // Note the subtraction symbol is U+2212
            case "×": // Note the multiplication symbol is U+00D7
            case "÷": // Note the division symbol is U+00F7
                performOperation(buttonText);
                break;
            case "=":
                performOperation("=");
                break;
        }

        updateDisplay();
    }

    /**
     * Updates the text views based on the current state.
     */
    private void updateDisplay() {
        // Format the current number for display
        if (currentNumber.equals("Error")) {
            resultTextView.setText("Error");
        } else {
            try {
                // Use the formatter to clean up scientific notation or excessive decimals
                resultTextView.setText(formatNumber(Double.parseDouble(currentNumber)));
            } catch (NumberFormatException e) {
                // Fallback if parsing fails (shouldn't happen in normal use)
                resultTextView.setText(currentNumber);
            }
        }

        // Update history view
        if (previousNumber != null && currentOperation != null) {
            historyTextView.setText(formatNumber(previousNumber) + " " + currentOperation);
        } else if (calculated) {
            historyTextView.setText("");
            calculated = false;
        } else {
            historyTextView.setText("");
        }
    }

    /**
     * Formats a Double to a clean String representation.
     */
    private String formatNumber(double number) {
        // Return integers without .0
        if (number == Math.floor(number) && !Double.isInfinite(number)) {
            return String.valueOf((long) number);
        }
        // Use formatter for other cases
        return DECIMAL_FORMAT.format(number);
    }

    /**
     * Appends a digit to the current number string.
     */
    private void inputDigit(String digit) {
        if (waitingForNewNumber) {
            currentNumber = digit;
            waitingForNewNumber = false;
        } else {
            if (currentNumber.length() < 16) { // Limit number length
                currentNumber = currentNumber.equals("0") ? digit : currentNumber + digit;
            }
        }
    }

    /**
     * Adds a decimal point if one doesn't exist.
     */
    private void inputDecimal() {
        if (waitingForNewNumber) {
            currentNumber = "0.";
            waitingForNewNumber = false;
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }
    }

    /**
     * Toggles the sign of the current number.
     */
    private void toggleSign() {
        if (!currentNumber.equals("0")) {
            try {
                double value = Double.parseDouble(currentNumber) * -1;
                currentNumber = formatNumber(value);
            } catch (NumberFormatException e) {
                currentNumber = "Error";
            }
        }
    }

    /**
     * Calculates the percentage.
     */
    private void calculatePercentage() {
        try {
            double value = Double.parseDouble(currentNumber) / 100.0;
            currentNumber = formatNumber(value);
        } catch (NumberFormatException e) {
            currentNumber = "Error";
        }
        waitingForNewNumber = true;
    }

    /**
     * Clears all state and resets the calculator.
     */
    private void clearAll() {
        currentNumber = "0";
        previousNumber = null;
        currentOperation = null;
        waitingForNewNumber = true;
    }

    /**
     * Performs the arithmetic calculation based on the current operation.
     */
    private void performOperation(String nextOperation) {
        if (currentNumber.equals("Error")) return;

        try {
            double inputValue = Double.parseDouble(currentNumber);

            if (previousNumber == null) {
                previousNumber = inputValue;
            } else if (currentOperation != null) {
                double result = calculate(previousNumber, inputValue, currentOperation);

                if (Double.isNaN(result) || Double.isInfinite(result)) {
                    currentNumber = "Error";
                    previousNumber = null;
                    currentOperation = null;
                } else {
                    currentNumber = formatNumber(result);
                    previousNumber = result; // Chain calculation
                }
            }

            waitingForNewNumber = true;

            if (nextOperation.equals("=")) {
                currentOperation = null;
                previousNumber = null;
                calculated = true;
            } else {
                currentOperation = nextOperation;
                // Update previous number if chaining operations
                if (previousNumber == null) {
                    previousNumber = Double.parseDouble(currentNumber);
                }
            }

        } catch (NumberFormatException e) {
            currentNumber = "Error";
        }
    }

    /**
     * Executes the arithmetic calculation.
     */
    private double calculate(double operand1, double operand2, String operation) {
        switch (operation) {
            case "+":
                return operand1 + operand2;
            case "−": // Subtraction
                return operand1 - operand2;
            case "×": // Multiplication
                return operand1 * operand2;
            case "÷": // Division
                if (operand2 == 0) return Double.NaN; // Indicate error for division by zero
                return operand1 / operand2;
            default:
                return operand2;
        }
    }
}
