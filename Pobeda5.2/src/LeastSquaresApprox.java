import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.function.DoubleUnaryOperator;

public class LeastSquaresApprox extends JFrame {
    private static final double[] X = {5, 15, 25, 35, 45, 55};
    private static final double[] Y = {2.2, 2.4, 2.6, 2.7, 2.8, 2.9};
    private static final int N = X.length;
    private static final double X_MIN = 0;
    private static final double X_MAX = 60;
    private static final int PLOT_POINTS = 500;

    private final GraphPanel graphPanel;
    private final JTextArea resultArea;

    private static class Approximation {
        String name;
        DoubleUnaryOperator func;
        double[] params;
        double sse;
        Color color;
    }

    private final Approximation[] approximations;

    public LeastSquaresApprox() {
        setTitle("Аппроксимация методом наименьших квадратов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        approximations = new Approximation[]{
                linearApprox(),
                powerApprox(),
                exponentialApprox(),
                quadraticApprox()
        };

        graphPanel = new GraphPanel();
        graphPanel.setBackground(Color.WHITE);
        graphPanel.setPreferredSize(new Dimension(850, 500));

        resultArea = new JTextArea(12, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(850, 150));

        setLayout(new BorderLayout());
        add(graphPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        displayResults();
        pack();
        setVisible(true);
    }

    private Approximation linearApprox() {
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < N; i++) {
            sumX += X[i];
            sumY += Y[i];
            sumXY += X[i] * Y[i];
            sumX2 += X[i] * X[i];
        }
        double denominator = N * sumX2 - sumX * sumX;
        double a = (N * sumXY - sumX * sumY) / denominator;
        double b = (sumY * sumX2 - sumX * sumXY) / denominator;

        double sse = 0;
        for (int i = 0; i < N; i++) {
            double yCalc = a * X[i] + b;
            sse += (Y[i] - yCalc) * (Y[i] - yCalc);
        }

        Approximation app = new Approximation();
        app.name = "Линейная: y = a*x + b";
        app.params = new double[]{a, b};
        app.func = x -> a * x + b;
        app.sse = sse;
        app.color = Color.BLUE;
        return app;
    }

    private Approximation powerApprox() {
        double[] lnX = new double[N];
        double[] lnY = new double[N];
        for (int i = 0; i < N; i++) {
            lnX[i] = Math.log(X[i]);
            lnY[i] = Math.log(Y[i]);
        }
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < N; i++) {
            sumX += lnX[i];
            sumY += lnY[i];
            sumXY += lnX[i] * lnY[i];
            sumX2 += lnX[i] * lnX[i];
        }
        double denominator = N * sumX2 - sumX * sumX;
        double b = (N * sumXY - sumX * sumY) / denominator;
        double lnA = (sumY * sumX2 - sumX * sumXY) / denominator;
        double a = Math.exp(lnA);

        double sse = 0;
        for (int i = 0; i < N; i++) {
            double yCalc = a * Math.pow(X[i], b);
            sse += (Y[i] - yCalc) * (Y[i] - yCalc);
        }

        Approximation app = new Approximation();
        app.name = "Степенная: y = a * x^b";
        app.params = new double[]{a, b};
        app.func = x -> a * Math.pow(x, b);
        app.sse = sse;
        app.color = Color.RED;
        return app;
    }

    private Approximation exponentialApprox() {
        double[] lnY = new double[N];
        for (int i = 0; i < N; i++) {
            lnY[i] = Math.log(Y[i]);
        }
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < N; i++) {
            sumX += X[i];
            sumY += lnY[i];
            sumXY += X[i] * lnY[i];
            sumX2 += X[i] * X[i];
        }
        double denominator = N * sumX2 - sumX * sumX;
        double lnB = (N * sumXY - sumX * sumY) / denominator;
        double lnA = (sumY * sumX2 - sumX * sumXY) / denominator;
        double a = Math.exp(lnA);
        double b = Math.exp(lnB);

        double sse = 0;
        for (int i = 0; i < N; i++) {
            double yCalc = a * Math.pow(b, X[i]);
            sse += (Y[i] - yCalc) * (Y[i] - yCalc);
        }

        Approximation app = new Approximation();
        app.name = "Показательная: y = a * b^x";
        app.params = new double[]{a, b};
        app.func = x -> a * Math.pow(b, x);
        app.sse = sse;
        app.color = Color.GREEN;
        return app;
    }

    private Approximation quadraticApprox() {
        double sumX = 0, sumX2 = 0, sumX3 = 0, sumX4 = 0;
        double sumY = 0, sumXY = 0, sumX2Y = 0;
        for (int i = 0; i < N; i++) {
            double x = X[i];
            double y = Y[i];
            sumX += x;
            sumX2 += x * x;
            sumX3 += x * x * x;
            sumX4 += x * x * x * x;
            sumY += y;
            sumXY += x * y;
            sumX2Y += x * x * y;
        }

        double[][] A = {
                {sumX4, sumX3, sumX2},
                {sumX3, sumX2, sumX},
                {sumX2, sumX, N}
        };
        double[] B = {sumX2Y, sumXY, sumY};

        double det = det3(A);
        double a = det3(replaceCol(A, B, 0)) / det;
        double b = det3(replaceCol(A, B, 1)) / det;
        double c = det3(replaceCol(A, B, 2)) / det;

        double sse = 0;
        for (int i = 0; i < N; i++) {
            double yCalc = a * X[i] * X[i] + b * X[i] + c;
            sse += (Y[i] - yCalc) * (Y[i] - yCalc);
        }

        Approximation app = new Approximation();
        app.name = "Квадратичная: y = a*x^2 + b*x + c";
        app.params = new double[]{a, b, c};
        app.func = x -> a * x * x + b * x + c;
        app.sse = sse;
        app.color = Color.MAGENTA;
        return app;
    }

    private double det3(double[][] m) {
        return m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1])
                - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
                + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
    }

    private double[][] replaceCol(double[][] src, double[] col, int colIndex) {
        double[][] dst = new double[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(src[i], 0, dst[i], 0, 3);
            dst[i][colIndex] = col[i];
        }
        return dst;
    }

    private void displayResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("Результаты аппроксимации (параметры округлены до 0.01):\n");
        sb.append("----------------------------------------------------\n");
        for (Approximation app : approximations) {
            sb.append(app.name).append("\n");
            if (app.params.length == 2) {
                sb.append(String.format("  a = %.2f, b = %.2f\n", app.params[0], app.params[1]));
            } else {
                sb.append(String.format("  a = %.2f, b = %.2f, c = %.2f\n", app.params[0], app.params[1], app.params[2]));
            }
            sb.append(String.format("  Сумма квадратов отклонений: %.6f\n", app.sse));
            sb.append("\n");
        }
        int best = 0;
        for (int i = 1; i < approximations.length; i++) {
            if (approximations[i].sse < approximations[best].sse) best = i;
        }
        sb.append("Наименьшая сумма квадратов у функции: ").append(approximations[best].name);
        resultArea.setText(sb.toString());
    }

    private class GraphPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            final int w = getWidth(), h = getHeight();
            final int leftMargin = 70, rightMargin = 40, topMargin = 40, bottomMargin = 60;
            final int plotWidth = w - leftMargin - rightMargin;
            final int plotHeight = h - topMargin - bottomMargin;

            final double[] yBounds = computeYBounds();
            final double yMin = yBounds[0];
            final double yMax = yBounds[1];

            final DoubleUnaryOperator xToScreen = x -> leftMargin + (x - X_MIN) / (X_MAX - X_MIN) * plotWidth;
            final DoubleUnaryOperator yToScreen = y -> topMargin + plotHeight - (y - yMin) / (yMax - yMin) * plotHeight;

            // Оси
            g2.setColor(Color.BLACK);
            g2.drawLine(leftMargin, topMargin, leftMargin, topMargin + plotHeight);
            g2.drawLine(leftMargin, topMargin + plotHeight, leftMargin + plotWidth, topMargin + plotHeight);
            g2.drawString("x", w - rightMargin + 5, topMargin + plotHeight + 15);
            g2.drawString("y", leftMargin - 10, topMargin - 10);

            // Деления X
            final int numXTicks = 6;
            for (int i = 0; i <= numXTicks; i++) {
                double x = X_MIN + i * (X_MAX - X_MIN) / numXTicks;
                int sx = (int) xToScreen.applyAsDouble(x);
                g2.drawLine(sx, topMargin + plotHeight - 5, sx, topMargin + plotHeight + 5);
                g2.drawString(String.format("%.0f", x), sx - 10, topMargin + plotHeight + 20);
            }

            // Деления Y
            final int numYTicks = 5;
            for (int i = 0; i <= numYTicks; i++) {
                double y = yMin + i * (yMax - yMin) / numYTicks;
                int sy = (int) yToScreen.applyAsDouble(y);
                g2.drawLine(leftMargin - 5, sy, leftMargin + 5, sy);
                g2.drawString(String.format("%.2f", y), leftMargin - 35, sy + 5);
            }

            // Экспериментальные точки
            g2.setColor(Color.BLACK);
            for (int i = 0; i < N; i++) {
                int xc = (int) xToScreen.applyAsDouble(X[i]);
                int yc = (int) yToScreen.applyAsDouble(Y[i]);
                g2.fill(new Ellipse2D.Double(xc - 4, yc - 4, 8, 8));
            }

            // Аппроксимирующие кривые
            for (Approximation app : approximations) {
                g2.setColor(app.color);
                g2.setStroke(new BasicStroke(2.0f));
                double prevX = X_MIN;
                double prevY = app.func.applyAsDouble(prevX);
                for (int i = 1; i <= PLOT_POINTS; i++) {
                    double x = X_MIN + i * (X_MAX - X_MIN) / PLOT_POINTS;
                    double y = app.func.applyAsDouble(x);
                    if (Double.isFinite(prevY) && Double.isFinite(y)) {
                        int x1 = (int) xToScreen.applyAsDouble(prevX);
                        int y1 = (int) yToScreen.applyAsDouble(prevY);
                        int x2 = (int) xToScreen.applyAsDouble(x);
                        int y2 = (int) yToScreen.applyAsDouble(y);
                        g2.drawLine(x1, y1, x2, y2);
                    }
                    prevX = x;
                    prevY = y;
                }
            }

            // Легенда (перенесена в левый верхний угол)
            int legendX = leftMargin + 10;
            int legendY = topMargin + 20;
            for (Approximation app : approximations) {
                g2.setColor(app.color);
                g2.fillRect(legendX, legendY, 12, 12);
                g2.setColor(Color.BLACK);
                g2.drawString(app.name, legendX + 18, legendY + 10);
                legendY += 20;
            }
            g2.setColor(Color.BLACK);
            g2.fillRect(legendX, legendY, 12, 12);
            g2.drawString("Экспериментальные точки", legendX + 18, legendY + 10);
        }

        private double[] computeYBounds() {
            double yMin = Double.POSITIVE_INFINITY;
            double yMax = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < N; i++) {
                yMin = Math.min(yMin, Y[i]);
                yMax = Math.max(yMax, Y[i]);
            }
            for (Approximation app : approximations) {
                for (int i = 0; i <= PLOT_POINTS; i++) {
                    double x = X_MIN + i * (X_MAX - X_MIN) / PLOT_POINTS;
                    double y = app.func.applyAsDouble(x);
                    if (Double.isFinite(y)) {
                        yMin = Math.min(yMin, y);
                        yMax = Math.max(yMax, y);
                    }
                }
            }
            double padding = (yMax - yMin) * 0.1;
            yMin -= padding;
            yMax += padding;
            return new double[]{yMin, yMax};
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LeastSquaresApprox::new);
    }
}