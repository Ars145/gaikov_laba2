import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.awt.Desktop;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class ReceiverPanel extends JPanel {
    private String receivedMsg = "Red";
    private Color backgroundColor = Color.RED;
    private BufferedImage receivedImage;
    private String timeText = "";

    private final List<Line2D.Float> lines = new ArrayList<>();
    private Point currentPoint = null;
    private final int step = 18; // step for line drawing

    private int circleRadius = 40;
    private final int circleMin = 10;
    private final int circleMax = 250;

    public ReceiverPanel() {
        setPreferredSize(new Dimension(540, 600));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Receiver готов. Ждите данные…", SwingConstants.CENTER);
        header.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        header.setName("headerLabel");
        add(header, BorderLayout.NORTH);
    }

    private JLabel header() {
        for (Component c : getComponents()) {
            if (c instanceof JLabel && "headerLabel".equals(c.getName())) {
                return (JLabel) c;
            }
        }
        return null;
    }

    // 1) Получение цвета
    public void processColor(String colorName) {
        this.receivedMsg = colorName;
        switch (colorName.toLowerCase()) {
            case "red": backgroundColor = Color.RED; break;
            case "blue": backgroundColor = Color.BLUE; break;
            case "yellow": backgroundColor = Color.YELLOW; break;
            default: backgroundColor = Color.LIGHT_GRAY; break;
        }
        JLabel h = header();
        if (h != null) h.setText("Цвет получен: " + colorName);
        repaint();
    }

    // 1) Получение изображения (объект типа Image)
    public void processImage(Image image) {
        if (image instanceof BufferedImage) {
            this.receivedImage = (BufferedImage) image;
        } else {
            // преобразование в BufferedImage для удобства отрисовки
            BufferedImage buf = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = buf.createGraphics();
            g2.drawImage(image, 0, 0, null);
            g2.dispose();
            this.receivedImage = buf;
        }
        JLabel h = header();
        if (h != null) h.setText("Изображение получено: " + receivedImage.getWidth() + "x" + receivedImage.getHeight());
        repaint();
    }

    // 2) Получение и отображение времени
    public void processTime(Date now) {
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss");
        this.timeText = fmt.format(now);
        JLabel h = header();
        if (h != null) h.setText("Время получено: " + timeText);
        repaint();
    }

    // 3) Получение URL и его открытие (аналог showDocument)
    public void processUrlAndOpen(URL url) {
        JLabel h = header();
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url.toString()));
                if (h != null) h.setText("Открыл URL: " + url);
            } else {
                if (h != null) h.setText("Desktop не поддерживается. URL: " + url);
            }
        } catch (Exception ex) {
            if (h != null) h.setText("Ошибка открытия URL: " + ex.getMessage());
        }
    }

    // 4) Получение кода клавиши стрелки. Если circleMode=false — рисуем линии, иначе меняем радиус окружности
    public void processArrowKey(int keyCode, boolean circleMode) {
        if (!circleMode) {
            // рисуем линию
            if (currentPoint == null) {
                currentPoint = new Point(getWidth() / 2, getHeight() / 2);
            }
            Point next = new Point(currentPoint);
            if (keyCode == KeyEvent.VK_UP) next.y = Math.max(0, next.y - step);
            else if (keyCode == KeyEvent.VK_DOWN) next.y = Math.min(getHeight(), next.y + step);
            else if (keyCode == KeyEvent.VK_LEFT) next.x = Math.max(0, next.x - step);
            else if (keyCode == KeyEvent.VK_RIGHT) next.x = Math.min(getWidth(), next.x + step);
            if (!next.equals(currentPoint)) {
                lines.add(new Line2D.Float(currentPoint, next));
                currentPoint = next;
                JLabel h = header();
                if (h != null) h.setText("Линия до: (" + next.x + ", " + next.y + ")");
                repaint();
            }
        } else {
            // управляем окружностью
            int delta = 0;
            if (keyCode == KeyEvent.VK_UP) delta = 8;
            else if (keyCode == KeyEvent.VK_RIGHT) delta = 4;
            else if (keyCode == KeyEvent.VK_DOWN) delta = -8;
            else if (keyCode == KeyEvent.VK_LEFT) delta = -4;
            if (delta != 0) {
                circleRadius = Math.max(circleMin, Math.min(circleMax, circleRadius + delta));
                JLabel h = header();
                if (h != null) h.setText("Радиус окружности: " + circleRadius);
                repaint();
            }
        }
    }

    public void clearLines() {
        lines.clear();
        currentPoint = null;
        repaint();
    }

    public void resetCircle() {
        circleRadius = 40;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Заливка фона заданным цветом
        g2.setColor(backgroundColor);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Отрисовка изображения (если есть) центрировано и вписано с сохранением пропорций
        if (receivedImage != null) {
            int pw = getWidth();
            int ph = getHeight();
            int iw = receivedImage.getWidth();
            int ih = receivedImage.getHeight();
            double s = Math.min((double) pw / iw, (double) ph / ih) * 0.9; // 90% панели
            int dw = (int) Math.max(1, Math.round(iw * s));
            int dh = (int) Math.max(1, Math.round(ih * s));
            int dx = (pw - dw) / 2;
            int dy = (ph - dh) / 2;
            g2.drawImage(receivedImage, dx, dy, dw, dh, null);
        }

        // Линии
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(Color.BLACK);
        for (Line2D.Float line : lines) {
            g2.draw(line);
        }

        // Окружность по центру
        g2.setColor(new Color(0, 0, 0, 180));
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int d = circleRadius * 2;
        g2.drawOval(cx - circleRadius, cy - circleRadius, d, d);

        // Текст времени (если есть)
        if (timeText != null && !timeText.isEmpty()) {
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24f));
            g2.setColor(Color.DARK_GRAY);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(timeText);
            g2.drawString(timeText, getWidth() - tw - 16, getHeight() - fm.getDescent() - 12);
        }

        g2.dispose();
    }
}
