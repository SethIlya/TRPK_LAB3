package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;

public class DrawPanel extends JPanel {

    private Double radiusR_param    = null;
    private Double radiusRMinor_param = null;

    private Shape finalShadedArea   = null;
    private Shape quarterCircleShape = null;
    private Shape semiCircleShape   = null;

    /** 1 см = 10 пикселей — фиксированный масштаб, не меняется */
    private static final double PIXELS_PER_CM = 10.0;
    private static final double PADDING       = 20.0;

    public DrawPanel() {
        setBackground(Color.WHITE);
        // Начальный preferred size; пересчитывается при каждом setRadii
        setPreferredSize(new Dimension(400, 400));
    }

    // ---------------------------------------------------------------
    // Публичный API
    // ---------------------------------------------------------------

    public void setRadii(double rOuter, double rInner) {
        this.radiusR_param      = rOuter;
        this.radiusRMinor_param = rInner;
        this.finalShadedArea    = null;
        this.quarterCircleShape = null;
        this.semiCircleShape    = null;

        // Сообщаем ScrollPane реальный размер фигуры, чтобы появились
        // полосы прокрутки при больших радиусах
        int w = (int) (rOuter * PIXELS_PER_CM + 2 * PADDING);
        int h = (int) (rOuter * PIXELS_PER_CM + 2 * PADDING);
        setPreferredSize(new Dimension(w, h));
        revalidate();   // обновляем layout / scrollpane
        repaint();
    }

    public void clearShapes() {
        this.radiusR_param      = null;
        this.radiusRMinor_param = null;
        this.finalShadedArea    = null;
        this.quarterCircleShape = null;
        this.semiCircleShape    = null;
        setPreferredSize(new Dimension(400, 400));
        revalidate();
        repaint();
    }

    // ---------------------------------------------------------------
    // Отрисовка
    // ---------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (radiusR_param == null || radiusRMinor_param == null
                || radiusR_param <= 0 || radiusRMinor_param <= 0) {
            return;
        }

        // Геометрическая ошибка — полукруг не помещается
        if (2 * radiusRMinor_param > radiusR_param) {
            g.setColor(Color.RED);
            String msg = "Ошибка: 2*r (" + String.format("%.2f", 2 * radiusRMinor_param)
                    + ") > R (" + String.format("%.2f", radiusR_param)
                    + "). Полукруг не помещается.";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        double rOuterPx = radiusR_param      * PIXELS_PER_CM;
        double rInnerPx = radiusRMinor_param * PIXELS_PER_CM;

        // Строим фигуры один раз (кэшируем)
        if (finalShadedArea == null) {
            // Четверть круга радиуса R (I квадрант: от 90° до 180°)
            quarterCircleShape = new Arc2D.Double(
                    0, 0,
                    2 * rOuterPx, 2 * rOuterPx,
                    90, 90,
                    Arc2D.PIE);

            // Полукруг радиуса r, касающийся правого края четверти круга снизу
            semiCircleShape = new Arc2D.Double(
                    rOuterPx - rInnerPx,
                    rOuterPx - 2 * rInnerPx,
                    2 * rInnerPx, 2 * rInnerPx,
                    270, -180,
                    Arc2D.PIE);

            Area area = new Area(quarterCircleShape);
            area.subtract(new Area(semiCircleShape));
            finalShadedArea = area;
        }

        // ── Масштабирование ОТСУТСТВУЕТ: 1 см = PIXELS_PER_CM px всегда ──
        g2d.translate(PADDING, PADDING);

        // Заливка заштрихованной области
        g2d.setColor(new Color(0, 0, 255, 180));
        g2d.fill(finalShadedArea);

        // Контуры обеих фигур
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.draw(quarterCircleShape);
        g2d.draw(semiCircleShape);

        g2d.dispose();
    }
}