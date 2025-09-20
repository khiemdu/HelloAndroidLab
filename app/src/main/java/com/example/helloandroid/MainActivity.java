package com.example.helloandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView textViewResultDisplay;
    private Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    private Button buttonAdd, buttonMinus, buttonMultiple, buttonDivide, buttonResult, buttonDelete;

    private StringBuilder currentInput;
    private String operand1 = "";
    private String pendingOperation = "";
    private boolean waitingForSecondOperand = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentInput = new StringBuilder();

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

        updateDisplay();
    }

    private void updateDisplay() {
        if (currentInput.length() == 0) {
            textViewResultDisplay.setText("0");
        } else {
            textViewResultDisplay.setText(currentInput.toString());
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.button0) {
            onNumberClick("0");
        } else if (id == R.id.button1) {
            onNumberClick("1");
        } else if (id == R.id.button2) {
            onNumberClick("2");
        } else if (id == R.id.button3) {
            onNumberClick("3");
        } else if (id == R.id.button4) {
            onNumberClick("4");
        } else if (id == R.id.button5) {
            onNumberClick("5");
        } else if (id == R.id.button6) {
            onNumberClick("6");
        } else if (id == R.id.button7) {
            onNumberClick("7");
        } else if (id == R.id.button8) {
            onNumberClick("8");
        } else if (id == R.id.button9) {
            onNumberClick("9");
        } else if (id == R.id.buttonAdd) {
            onOperatorClick("+");
        } else if (id == R.id.buttonMinus) {
            onOperatorClick("-");
        } else if (id == R.id.buttonMultiple) {
            onOperatorClick("*");
        } else if (id == R.id.buttonDivide) {
            onOperatorClick("/");
        } else if (id == R.id.buttonResult) {
            onEqualsClick();
        } else if (id == R.id.buttonDelete) {
            onDeleteClick();
        }
    }

    private void onNumberClick(String number) {
        if (waitingForSecondOperand) {
            currentInput.setLength(0); // Clear previous input if it was the result of an operation
            waitingForSecondOperand = false;
        }
        // Avoid leading zeros unless it's the only digit or after a decimal point (not implemented yet)
        if (currentInput.toString().equals("0") && !number.equals("0")) {
            currentInput.setLength(0);
        }
        // Prevent multiple zeros at the beginning
        if (!(currentInput.length() == 0 && number.equals("0"))) {
             currentInput.append(number);
        } else if (currentInput.length() == 0 && number.equals("0")) {
            // Allow a single zero if it's the first input
            currentInput.append(number);
        }
        updateDisplay();
    }

    private void onOperatorClick(String operator) {
        if (currentInput.length() == 0 && operand1.isEmpty()) {
            // No input and no first operand, do nothing or handle as error/ignore
            return;
        }

        if (!operand1.isEmpty() && !waitingForSecondOperand && currentInput.length() > 0) {
            // If there's already an operand1 and new input, perform previous operation
            performCalculation();
        }

        if (currentInput.length() > 0) {
            operand1 = currentInput.toString();
        }
        // if currentInput is empty, it means we are chaining operations using the previous result
        // which is now in operand1 (after performCalculation or if result was displayed)

        pendingOperation = operator;
        waitingForSecondOperand = true;
        // Display the first operand and the operator, or just update operator if chaining
        textViewResultDisplay.setText(operand1 + " " + pendingOperation);
        // currentInput is effectively cleared for the next number by waitingForSecondOperand logic in onNumberClick
    }

    private void onEqualsClick() {
        if (operand1.isEmpty() || pendingOperation.isEmpty() || currentInput.length() == 0) {
            // Not enough information to perform a calculation
            return;
        }
        performCalculation();
        pendingOperation = ""; // Reset operation after equals
        // The result is now in currentInput, operand1 can be cleared or kept for further operations
        // For basic calculator, we'll make the result the new operand1 if user hits an operator next
        operand1 = currentInput.toString();
        // currentInput will be cleared by onNumberClick if a new number is entered,
        // or used if an operator is clicked next.
        waitingForSecondOperand = true; // Allow chaining operations like 2 + 2 = 4, then + 3 = 7
    }

    private void onDeleteClick() {
        if (currentInput.length() > 0) {
            currentInput.deleteCharAt(currentInput.length() - 1);
        }
        if (currentInput.length() == 0 && !operand1.isEmpty() && waitingForSecondOperand) {
            // If we cleared the second operand and were waiting for it,
            // revert to showing the first operand and pending operation.
            textViewResultDisplay.setText(operand1 + " " + pendingOperation);
            return; // updateDisplay will be called below, but avoid double "0" if input becomes empty
        } else if (currentInput.length() == 0 && !operand1.isEmpty() && !pendingOperation.isEmpty() && !waitingForSecondOperand){
            // This case might happen if result is displayed (e.g. 5+5=10), then DEL is pressed.
            // We want to clear the result and reset.
            operand1 = "";
            pendingOperation = "";
        } else if (currentInput.length() == 0 && operand1.isEmpty()) {
            // Everything is clear, reset to "0"
        }
        updateDisplay();
    }

    private void performCalculation() {
        if (operand1.isEmpty() || pendingOperation.isEmpty() || (currentInput.length() == 0 && !waitingForSecondOperand) ) {
            // Cannot perform calculation if any part is missing,
            // or if currentInput is empty and we are not in a state where currentInput was just operand1
            // (e.g. 5 * = )
             if (currentInput.length() == 0 && waitingForSecondOperand && !operand1.isEmpty() && !pendingOperation.isEmpty()) {
                // Case like 5 * (waiting for second operand) then =. Use operand1 as second operand.
                // currentInput.append(operand1);
             } else {
                return;
             }
        }

        // if waitingForSecondOperand is true but currentInput is empty, it implies an operation like "5 * ="
        // In this case, the second operand should be the first operand itself.
        String secondOperandString = (waitingForSecondOperand && currentInput.length() == 0) ? operand1 : currentInput.toString();
        if (secondOperandString.isEmpty()) return;


        double num1 = Double.parseDouble(operand1);
        double num2 = Double.parseDouble(secondOperandString);
        double result = 0;

        switch (pendingOperation) {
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
                    textViewResultDisplay.setText("Error");
                    currentInput.setLength(0);
                    operand1 = "";
                    pendingOperation = "";
                    waitingForSecondOperand = false;
                    return;
                }
                result = num1 / num2;
                break;
        }

        // Check if the result is an integer
        if (result == (long) result) {
            currentInput.setLength(0);
            currentInput.append((long) result);
        } else {
            currentInput.setLength(0);
            currentInput.append(result);
        }

        updateDisplay();
        operand1 = currentInput.toString(); // The result becomes the new first operand for chained operations
        pendingOperation = ""; // Clear pending operation after calculation
        waitingForSecondOperand = true; // Set to true so if an operator is pressed next, it uses the result
                                        // And if a number is pressed, it starts a new input
    }
}
