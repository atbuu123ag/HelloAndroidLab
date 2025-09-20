package com.example.helloandroidlab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView textViewResultDisplay;
    private Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    private Button buttonAdd, buttonMinus, buttonMultiple, buttonDivide, buttonResult, buttonDelete;

    private StringBuilder currentNumber = new StringBuilder();
    private String firstOperand = "";
    private String operator = "";
    private boolean operatorClicked = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this); // Consider if EdgeToEdge is desired for the calculator layout
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewResultDisplay = findViewById(R.id.textViewResultDisplay);

        button0 = findViewById(R.id.button0);
        button1 = findViewById(R.id.button1);
        button2 = findViewById(R.id.button2);
        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button5 = findViewById(R.id.button5);
        button6 = findViewById(R.id.button6);
        button7 = findViewById(R.id.button7);
        button8 = findViewById(R.id.button8);
        button9 = findViewById(R.id.button9);

        buttonAdd = findViewById(R.id.buttonAdd);
        buttonMinus = findViewById(R.id.buttonMinus);
        buttonMultiple = findViewById(R.id.buttonMultiple);
        buttonDivide = findViewById(R.id.buttonDivide);
        buttonResult = findViewById(R.id.buttonResult);
        buttonDelete = findViewById(R.id.buttonDelete);

        button0.setOnClickListener(this);
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
        button3.setOnClickListener(this);
        button4.setOnClickListener(this);
        button5.setOnClickListener(this);
        button6.setOnClickListener(this);
        button7.setOnClickListener(this);
        button8.setOnClickListener(this);
        button9.setOnClickListener(this);

        buttonAdd.setOnClickListener(this);
        buttonMinus.setOnClickListener(this);
        buttonMultiple.setOnClickListener(this);
        buttonDivide.setOnClickListener(this);
        buttonResult.setOnClickListener(this);
        buttonDelete.setOnClickListener(this);

        updateDisplay("0");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.button0 || id == R.id.button1 || id == R.id.button2 || id == R.id.button3 || id == R.id.button4 || id == R.id.button5 || id == R.id.button6 || id == R.id.button7 || id == R.id.button8 || id == R.id.button9) {
            handleNumberClick(((Button) v).getText().toString());
        } else if (id == R.id.buttonAdd || id == R.id.buttonMinus || id == R.id.buttonMultiple || id == R.id.buttonDivide) {
            handleOperatorClick(((Button) v).getText().toString());
        } else if (id == R.id.buttonResult) {
            handleEqualsClick();
        } else if (id == R.id.buttonDelete) {
            handleDeleteClick();
        }
    }

    private void handleNumberClick(String number) {
        if (operatorClicked) {
            currentNumber.setLength(0); // Clear current number if an operator was just clicked
            operatorClicked = false;
        }
        if (currentNumber.toString().equals("0") && !number.equals(".")) { // Avoid multiple leading zeros unless it's for a decimal
             if (!number.equals("0")) { // Allow "0." but not "00"
                currentNumber.setLength(0);
            } else if (currentNumber.length() > 0) { // If it's already "0", don't append another "0"
                 return;
            }
        }
        // Basic check for decimal point to avoid multiple decimals
        if (number.equals(".") && currentNumber.toString().contains(".")) {
            return;
        }
        currentNumber.append(number);
        updateDisplay(currentNumber.toString());
    }

    private void handleOperatorClick(String op) {
        if (currentNumber.length() > 0 && !firstOperand.isEmpty() && !operator.isEmpty()) {
            calculateResult(); // Calculate if there's a pending operation
        }

        if (currentNumber.length() > 0) {
            firstOperand = currentNumber.toString();
            currentNumber.setLength(0); // Clear for next input
        } else if (!firstOperand.isEmpty()) {
            // Allows changing operator if firstOperand is already set
        } else {
             // No first operand yet, and currentNumber is empty. Do nothing or show error?
            // For now, if currentNumber is empty and firstOperand is empty, we set display to 0 and take 0 as firstOperand.
            firstOperand = "0";
        }

        operator = op;
        operatorClicked = true;
        // Optionally, update display to show operator or first operand + operator
        updateDisplay(firstOperand + " " + operator);
    }

    private void handleEqualsClick() {
        if (firstOperand.isEmpty() || operator.isEmpty() || currentNumber.length() == 0) {
            // Not enough info to calculate
            if (firstOperand.isEmpty() && currentNumber.length() > 0) {
                // If only one number is entered and = is pressed, show that number.
                updateDisplay(currentNumber.toString());
            } else if (!firstOperand.isEmpty() && operator.isEmpty() && currentNumber.length() == 0) {
                 updateDisplay(firstOperand); // if first operand and = is pressed show that number
            }
            // else do nothing or show an error
            return;
        }
        calculateResult();
        operator = ""; // Clear operator after calculation
        operatorClicked = false;
    }

    private void calculateResult() {
        if (firstOperand.isEmpty() || operator.isEmpty() || (currentNumber.length() == 0 && !operatorClicked) ) {
            // If currentNumber is empty AND an operator was NOT just clicked, means no second operand
            return;
        }
        
        // If currentNumber is empty because an operator was just clicked, use firstOperand as secondOperand
        String secondOperandString = (currentNumber.length() == 0 && operatorClicked) ? firstOperand : currentNumber.toString();
        if (secondOperandString.isEmpty()) return;


        double num1 = Double.parseDouble(firstOperand);
        double num2 = Double.parseDouble(secondOperandString);
        double result = 0;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "*":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0) {
                    updateDisplay("Error");
                    clearCalculatorState();
                    return;
                }
                result = num1 / num2;
                break;
        }

        String resultStr;
        if (result == (long) result) {
            resultStr = String.format("%d", (long) result);
        } else {
            resultStr = String.format("%s", result);
        }
        
        updateDisplay(resultStr);
        firstOperand = resultStr; // Result becomes the new first operand for chained calculations
        currentNumber.setLength(0); // Ready for new number input
        // operator remains for chained calculations like 5 + 2 = 7, then + 3 = should be 7+3
        // operator = ""; // Or clear operator if you don't want chained ops like 5+2 = + 3 =
    }

    private void handleDeleteClick() {
        if (currentNumber.length() > 0) {
            currentNumber.deleteCharAt(currentNumber.length() - 1);
            if (currentNumber.length() == 0) {
                updateDisplay("0");
            } else {
                updateDisplay(currentNumber.toString());
            }
        } else if (!operator.isEmpty()){ // If current number is empty, clear operator
             operator = "";
             operatorClicked = false;
             updateDisplay(firstOperand.isEmpty() ? "0" : firstOperand); // Show first operand or 0
        } else if (!firstOperand.isEmpty()){ // If no operator, clear first operand
            clearCalculatorState();
            updateDisplay("0");
        } else {
             updateDisplay("0");
        }
    }
    
    private void clearCalculatorState() {
        currentNumber.setLength(0);
        firstOperand = "";
        operator = "";
        operatorClicked = false;
    }

    private void updateDisplay(String text) {
        if (text == null || text.isEmpty()) {
            textViewResultDisplay.setText("0");
        } else {
            textViewResultDisplay.setText(text);
        }
    }
}
