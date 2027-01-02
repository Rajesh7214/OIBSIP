package com.oasis.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java calculator state & expression evaluator.
 * Supports +, −, ×, ÷ with standard operator precedence, decimal points,
 * backspace, clear, and safe division-by-zero handling.
 */
public class CalculatorEngine {

    private final StringBuilder expression = new StringBuilder();
    private String lastResult = "";
    private boolean justEvaluated = false;
    private boolean errorState = false;

    public String getExpression() {
        return expression.length() == 0 ? "0" : expression.toString();
    }

    public String getLastResult() {
        return lastResult;
    }

    public boolean isErrorState() {
        return errorState;
    }

    public void appendDigit(char digit) {
        if (errorState) {
            clear();
        }
        if (justEvaluated) {
            expression.setLength(0);
            lastResult = "";
            justEvaluated = false;
        }
        // Prevent redundant leading zero in current number token
        if (digit == '0' && getCurrentNumberToken().equals("0")) {
            return;
        }
        if (getCurrentNumberToken().equals("0") && digit != '0') {
            expression.deleteCharAt(expression.length() - 1);
        }
        expression.append(digit);
    }

    public void appendDecimal() {
        if (errorState) {
            clear();
        }
        if (justEvaluated) {
            expression.setLength(0);
            lastResult = "";
            justEvaluated = false;
        }
        String current = getCurrentNumberToken();
        if (current.contains(".")) {
            return;
        }
        if (current.isEmpty() || current.equals("-")) {
            expression.append("0");
        }
        expression.append('.');
    }

    public void appendOperator(char op) {
        if (errorState) {
            clear();
            return;
        }
        if (justEvaluated) {
            justEvaluated = false;
        }
        if (expression.length() == 0) {
            if (op == '−' || op == '-') {
                expression.append('−');
            }
            return;
        }
        char last = expression.charAt(expression.length() - 1);
        if (isOperator(last)) {
            // Avoid wiping unary minus if expression is just "−"
            if (expression.length() == 1) {
                return;
            }
            expression.setCharAt(expression.length() - 1, op);
            return;
        }
        if (last == '.') {
            expression.append('0');
        }
        expression.append(op);
    }

    public void backspace() {
        if (errorState) {
            clear();
            return;
        }
        if (justEvaluated) {
            lastResult = "";
            justEvaluated = false;
        }
        if (expression.length() > 0) {
            expression.deleteCharAt(expression.length() - 1);
        }
    }

    public void clear() {
        expression.setLength(0);
        lastResult = "";
        justEvaluated = false;
        errorState = false;
    }

    public String evaluate() {
        if (errorState) {
            clear();
            return "0";
        }
        if (expression.length() == 0) {
            return "0";
        }

        // Trim trailing operator or decimal point
        String expr = expression.toString();
        while (!expr.isEmpty() && isOperator(expr.charAt(expr.length() - 1))) {
            expr = expr.substring(0, expr.length() - 1);
        }
        if (expr.isEmpty()) {
            return "0";
        }

        try {
            double result = evaluateExpression(expr);
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new ArithmeticException("Error");
            }
            String formatted = formatResult(result);
            lastResult = expr + " =";
            expression.setLength(0);
            expression.append(formatted);
            justEvaluated = true;
            return formatted;
        } catch (ArithmeticException | IllegalArgumentException ex) {
            errorState = true;
            lastResult = expr;
            expression.setLength(0);
            expression.append("Error");
            justEvaluated = false;
            return "Error";
        }
    }

    public static double evaluateExpression(String expr) {
        List<String> tokens = tokenize(expr);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Empty expression");
        }
        Parser parser = new Parser(tokens);
        double value = parser.parseAddSub();
        if (parser.hasMore()) {
            throw new IllegalArgumentException("Unexpected token");
        }
        return value;
    }

    private static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        int n = expr.length();

        while (i < n) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (isOperator(c)) {
                char normalized = normalizeOperator(c);
                // Handle unary minus at start or right after another operator
                boolean isUnaryMinus = (normalized == '-') &&
                        (tokens.isEmpty() || isSingleOperatorToken(tokens.get(tokens.size() - 1)));
                if (isUnaryMinus) {
                    int start = i;
                    i++;
                    if (i >= n || (!Character.isDigit(expr.charAt(i)) && expr.charAt(i) != '.')) {
                        throw new IllegalArgumentException("Invalid unary minus");
                    }
                    while (i < n && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                        i++;
                    }
                    tokens.add("-" + expr.substring(start + 1, i));
                } else {
                    tokens.add(String.valueOf(normalized));
                    i++;
                }
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                int dots = 0;
                while (i < n && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    if (expr.charAt(i) == '.') {
                        dots++;
                        if (dots > 1) {
                            throw new IllegalArgumentException("Invalid number");
                        }
                    }
                    i++;
                }
                tokens.add(expr.substring(start, i));
            } else {
                throw new IllegalArgumentException("Invalid character: " + c);
            }
        }
        return tokens;
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '−' || c == '*' || c == '×' || c == '/' || c == '÷';
    }

    private static char normalizeOperator(char c) {
        switch (c) {
            case '−':
                return '-';
            case '×':
                return '*';
            case '÷':
                return '/';
            default:
                return c;
        }
    }

    private static boolean isSingleOperatorToken(String token) {
        return token.length() == 1 && isOperator(token.charAt(0));
    }

    private String getCurrentNumberToken() {
        int i = expression.length() - 1;
        while (i >= 0 && !isOperator(expression.charAt(i))) {
            i--;
        }
        return expression.substring(i + 1);
    }

    private static String formatResult(double value) {
        if (Math.abs(value) < 1e-12) {
            return "0";
        }
        BigDecimal bd = BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return bd.toPlainString();
    }

    private static class Parser {
        private final List<String> tokens;
        private int pos = 0;

        Parser(List<String> tokens) {
            this.tokens = tokens;
        }

        boolean hasMore() {
            return pos < tokens.size();
        }

        double parseAddSub() {
            double left = parseMulDiv();
            while (pos < tokens.size()) {
                String op = tokens.get(pos);
                if (op.equals("+") || op.equals("-")) {
                    pos++;
                    double right = parseMulDiv();
                    left = op.equals("+") ? left + right : left - right;
                } else {
                    break;
                }
            }
            return left;
        }

        double parseMulDiv() {
            double left = parseNumber();
            while (pos < tokens.size()) {
                String op = tokens.get(pos);
                if (op.equals("*") || op.equals("/")) {
                    pos++;
                    double right = parseNumber();
                    if (op.equals("/")) {
                        if (Math.abs(right) < 1e-15) {
                            throw new ArithmeticException("Division by zero");
                        }
                        left = left / right;
                    } else {
                        left = left * right;
                    }
                } else {
                    break;
                }
            }
            return left;
        }

        double parseNumber() {
            if (pos >= tokens.size()) {
                throw new IllegalArgumentException("Unexpected end of expression");
            }
            String token = tokens.get(pos++);
            return Double.parseDouble(token);
        }
    }
}
