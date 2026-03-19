package ui;

import main.CalculateListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

public class InputPanel extends JPanel {

    private JTextField radiusRField;
    private JTextField radiusRMinorField;
    private JButton    calculateButton;
    private JLabel     resultLabel;

    private CalculateListener listener;
    private static final DecimalFormat df = new DecimalFormat("0.00");

    public InputPanel(CalculateListener listener) {
        this.listener = listener;
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        add(new JLabel("Радиус R (1/4 круга, см):"));
        radiusRField = new JTextField("10", 5);
        add(radiusRField);

        add(new JLabel("Радиус r (полукруг, см):"));
        radiusRMinorField = new JTextField("3", 5);
        add(radiusRMinorField);

        calculateButton = new JButton("Вычислить площадь");
        add(calculateButton);

        add(new JLabel("Площадь:"));
        resultLabel = new JLabel("–");
        add(resultLabel);

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onCalculateAction();
            }
        });
    }

    public void setResult(double area) {
        resultLabel.setText(df.format(area) + " см²");
    }

    // ---------------------------------------------------------------
    // Приватные методы
    // ---------------------------------------------------------------

    private void onCalculateAction() {
        String rText      = radiusRField.getText().trim();
        String rMinorText = radiusRMinorField.getText().trim();

        double rVal, rMinorVal;

        try {
            rVal      = Double.parseDouble(rText);
            rMinorVal = Double.parseDouble(rMinorText);
        } catch (NumberFormatException ex) {
            showError("Некорректный ввод чисел.");
            if (listener != null) listener.onCalculationError();
            return;
        }

        if (rVal <= 0) {
            showError("Радиус R (четверти круга) должен быть > 0");
            if (listener != null) listener.onCalculationError();
            return;
        }

        if (rMinorVal <= 0) {
            showError("Радиус r (полукруга) должен быть > 0");
            if (listener != null) listener.onCalculationError();
            return;
        }

        // Геометрическое ограничение: диаметр полукруга ≤ R
        if (2 * rMinorVal > rVal) {
            showError("Геометрически некорректно: диаметр полукруга (2*r = "
                    + (2 * rMinorVal) + ") не может быть больше R = " + rVal
                    + ".\nУсловие: r ≤ R/2.");
            if (listener != null) listener.onCalculationError();
            return;
        }

        if (listener != null) {
            listener.onCalculate(rVal, rMinorVal);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}