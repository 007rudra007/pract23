package com.example.pract23;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression;
    private TextView tvResult;
    private final StringBuilder currentExpression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        setupButtons();
    }

    private void setupButtons() {
        int[] numberBtnIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener numberClickListener = v -> {
            Button b = (Button) v;
            appendDigit(b.getText().toString());
        };

        for (int id : numberBtnIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> appendDot());

        findViewById(R.id.btnAdd).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> appendOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> appendOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> appendOperator("÷"));
        findViewById(R.id.btnPercent).setOnClickListener(v -> appendOperator("%"));

        findViewById(R.id.btnDelete).setOnClickListener(v -> deleteLastChar());
        findViewById(R.id.btnDelete).setOnLongClickListener(v -> {
            clearAll();
            return true;
        });

        findViewById(R.id.btnEqual).setOnClickListener(v -> calculateResult());
    }

    private void appendDigit(String digit) {
        currentExpression.append(digit);
        updateDisplay();
    }

    private void appendDot() {
        if (currentExpression.length() == 0) {
            currentExpression.append("0.");
            updateDisplay();
            return;
        }

        String expr = currentExpression.toString();
        int lastOperatorIndex = -1;
        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (isOperatorChar(c)) {
                lastOperatorIndex = i;
                break;
            }
        }

        String currentNumberSegment = expr.substring(lastOperatorIndex + 1);
        if (!currentNumberSegment.contains(".")) {
            currentExpression.append(".");
            updateDisplay();
        }
    }

    private void appendOperator(String op) {
        if (currentExpression.length() == 0) {
            if (op.equals("-")) {
                currentExpression.append("-");
                updateDisplay();
            }
            return;
        }

        char lastChar = currentExpression.charAt(currentExpression.length() - 1);
        if (isOperatorChar(lastChar)) {
            currentExpression.setCharAt(currentExpression.length() - 1, op.charAt(0));
        } else {
            currentExpression.append(op);
        }
        updateDisplay();
    }

    private void clearAll() {
        currentExpression.setLength(0);
        tvExpression.setText("");
        tvResult.setText(getString(R.string.default_result));
    }

    private void deleteLastChar() {
        if (currentExpression.length() > 0) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
            updateDisplay();
            if (currentExpression.length() == 0) {
                tvResult.setText(getString(R.string.default_result));
            }
        }
    }

    private void updateDisplay() {
        tvExpression.setText(currentExpression.toString());
    }

    private void calculateResult() {
        if (currentExpression.length() == 0) return;

        try {
            double result = evaluateExpression(currentExpression.toString());
            String formattedResult = formatResult(result);
            tvResult.setText(formattedResult);
        } catch (Exception e) {
            tvResult.setText(getString(R.string.error));
        }
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '%';
    }

    private double evaluateExpression(String expression) throws Exception {
        String expr = expression.replace("×", "*").replace("÷", "/");
        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (c == ' ') continue;

            if ((c >= '0' && c <= '9') || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && ((expr.charAt(i) >= '0' && expr.charAt(i) <= '9') || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                i--;
                values.push(Double.parseDouble(sb.toString()));
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%') {
                if (c == '-' && (i == 0 || isOperatorChar(expr.charAt(i - 1)) || expr.charAt(i - 1) == '*')) {
                    StringBuilder sb = new StringBuilder("-");
                    i++;
                    while (i < expr.length() && ((expr.charAt(i) >= '0' && expr.charAt(i) <= '9') || expr.charAt(i) == '.')) {
                        sb.append(expr.charAt(i++));
                    }
                    i--;
                    values.push(Double.parseDouble(sb.toString()));
                    continue;
                }

                while (!ops.empty() && hasPrecedence(c, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(c);
            }
        }

        while (!ops.empty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        if (values.isEmpty()) {
            throw new Exception("Invalid Expression");
        }

        return values.pop();
    }

    private boolean hasPrecedence(char op1, char op2) {
        if ((op1 == '*' || op1 == '/' || op1 == '%') && (op2 == '+' || op2 == '-')) {
            return false;
        }
        return true;
    }

    private double applyOp(char op, double b, double a) throws ArithmeticException {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Divide by zero");
                return a / b;
            case '%':
                if (b == 0) throw new ArithmeticException("Divide by zero");
                return a % b;
        }
        return 0;
    }

    private String formatResult(double value) {
        if (Double.isInfinite(value) || Double.isNaN(value)) {
            return getString(R.string.error);
        }
        if (value == (long) value) {
            return String.format(java.util.Locale.US, "%d", (long) value);
        } else {
            DecimalFormat df = new DecimalFormat("#.########");
            return df.format(value);
        }
    }
}
