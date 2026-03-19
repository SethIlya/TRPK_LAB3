package ui;

import main.CalculateListener;
import utils.GeometryUtils;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame implements CalculateListener {

    private InputPanel inputPanel;
    private DrawPanel  drawPanel;

    public MainWindow() {
        setTitle("Расчет площади фигуры (Вариант 13)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inputPanel = new InputPanel(this);
        drawPanel  = new DrawPanel();

        // Оборачиваем DrawPanel в ScrollPane.
        // При малых радиусах полосы прокрутки не появляются.
        // При больших (например R = 80 см → 800 px) — появляются,
        // и фигура видна в реальном масштабе без искажений.
        JScrollPane scrollPane = new JScrollPane(drawPanel);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    @Override
    public void onCalculate(double radiusR, double radiusRMinor) {
        double shadedArea = GeometryUtils.calculateShadedArea(radiusR, radiusRMinor);
        inputPanel.setResult(shadedArea);
        drawPanel.setRadii(radiusR, radiusRMinor);
    }

    @Override
    public void onCalculationError() {
        // Фигура и результат не меняются при ошибке ввода.
        // Раскомментировать строку ниже, если нужно очищать при ошибке:
        // drawPanel.clearShapes();
    }
}