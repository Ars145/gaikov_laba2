import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;

/**
 * SenderPanel simulates the main applet. It sends data to ReceiverPanel:
 * - Selected color via radio buttons and a button "Send Color".
 * - An Image selected from disk.
 * - Current time (hh:mm:ss).
 * - A URL which the receiver opens in the browser.
 * - Arrow key codes: can draw lines or change circle radius depending on mode.
 */
public class SenderPanel extends JPanel implements KeyListener, ActionListener, MouseListener, FocusListener {
    private final ReceiverPanel receiver;

    private final JRadioButton rbRed = new JRadioButton("Red", true);
    private final JRadioButton rbBlue = new JRadioButton("Blue");
    private final JRadioButton rbYellow = new JRadioButton("Yellow");
    private final JButton btnSendColor = new JButton("Send Color");

    private final JButton btnLoadImg = new JButton("Load Image…");
    private final JButton btnSendImg = new JButton("Send Image");
    private final JLabel imgPreview = new JLabel("Нет изображения", SwingConstants.CENTER);
    private BufferedImage loadedImage;

    private final JButton btnSendTime = new JButton("Send Time");

    private final JTextField urlField = new JTextField("https://www.oracle.com/java/");
    private final JButton btnSendUrl = new JButton("Send URL (open)");

    private final JComboBox<String> arrowMode = new JComboBox<>(new String[]{
            "Линия (стрелки рисуют)",
            "Окружность (стрелки меняют размер)"
    });
    private final JButton btnClearLines = new JButton("Очистить линии");
    private final JButton btnResetCircle = new JButton("Сбросить окружность");

    private final JLabel status = new JLabel("Готово.");

    public SenderPanel(ReceiverPanel receiver) {
        this.receiver = receiver;
        setPreferredSize(new Dimension(520, 600));
        setLayout(new BorderLayout(10, 10));

        // make focusable to capture arrows
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addFocusListener(this);

        add(buildControls(), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(buildArrowControls(), BorderLayout.CENTER);
        south.add(status, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        // Tooltips
        btnSendColor.setToolTipText("Передать выбранный цвет во второй апплет");
        btnLoadImg.setToolTipText("Выбрать изображение с диска");
        btnSendImg.setToolTipText("Отправить выбранное изображение");
        btnSendTime.setToolTipText("Отправить текущее время во второй апплет");
        btnSendUrl.setToolTipText("Передать URL и открыть его из второго апплета");

        // Actions
        btnSendColor.addActionListener(this);
        btnLoadImg.addActionListener(this);
        btnSendImg.addActionListener(this);
        btnSendTime.addActionListener(this);
        btnSendUrl.addActionListener(this);
        btnClearLines.addActionListener(this);
        btnResetCircle.addActionListener(this);
    }

    private JComponent buildControls() {
        JPanel root = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        // Colors group
        JPanel colors = new JPanel(new GridBagLayout());
        colors.setBorder(new TitledBorder("Цвет фона"));
        ButtonGroup group = new ButtonGroup();
        group.add(rbRed); group.add(rbBlue); group.add(rbYellow);
        GridBagConstraints cgc = new GridBagConstraints();
        cgc.insets = new Insets(2,2,2,2);
        cgc.anchor = GridBagConstraints.WEST;
        colors.add(rbRed, cgc); cgc.gridy = 1; colors.add(rbBlue, cgc); cgc.gridy = 2; colors.add(rbYellow, cgc);
        cgc.gridy = 3; cgc.fill = GridBagConstraints.HORIZONTAL; cgc.weightx = 1; colors.add(btnSendColor, cgc);

        // Image group
        JPanel img = new JPanel(new BorderLayout(6,6));
        img.setBorder(new TitledBorder("Изображение (Image)"));
        JPanel imgBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        imgBtns.add(btnLoadImg);
        imgBtns.add(btnSendImg);
        img.add(imgBtns, BorderLayout.NORTH);
        imgPreview.setPreferredSize(new Dimension(200, 140));
        imgPreview.setOpaque(true);
        imgPreview.setBackground(new Color(245,245,245));
        imgPreview.setBorder(BorderFactory.createDashedBorder(new Color(180,180,180)));
        img.add(imgPreview, BorderLayout.CENTER);

        // Time group
        JPanel time = new JPanel(new FlowLayout(FlowLayout.LEFT));
        time.setBorder(new TitledBorder("Время (часы:минуты:секунды)"));
        time.add(btnSendTime);

        // URL group
        JPanel url = new JPanel(new GridBagLayout());
        url.setBorder(new TitledBorder("URL третьего апплета"));
        GridBagConstraints ugc = new GridBagConstraints();
        ugc.insets = new Insets(4,4,4,4);
        ugc.fill = GridBagConstraints.HORIZONTAL;
        ugc.weightx = 1;
        url.add(urlField, ugc);
        ugc.gridx = 1; ugc.weightx = 0; url.add(btnSendUrl, ugc);

        // layout
        gc.gridx = 0; gc.gridy = 0; root.add(colors, gc);
        gc.gridy = 1; root.add(img, gc);
        gc.gridy = 2; root.add(time, gc);
        gc.gridy = 3; root.add(url, gc);
        gc.gridy = 4; gc.weighty = 1; root.add(Box.createVerticalGlue(), gc);
        return root;
    }

    private JComponent buildArrowControls() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Управление стрелками"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        JLabel hint = new JLabel("Кликните сюда и используйте стрелки. Режим:");
        hint.setIcon(UIManager.getIcon("OptionPane.informationIcon"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(hint);
        top.add(arrowMode);

        gc.gridx = 0; gc.gridy = 0; p.add(top, gc);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnClearLines);
        buttons.add(btnResetCircle);
        gc.gridy = 1; p.add(buttons, gc);

        // Make this panel the focus catcher for key events
        p.setFocusable(true);
        p.addKeyListener(this);
        p.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { p.requestFocusInWindow(); highlightFocus(p, true); }
        });
        p.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { highlightFocus(p, true); }
            @Override public void focusLost(FocusEvent e) { highlightFocus(p, false); }
        });

        return p;
    }

    private void highlightFocus(JComponent c, boolean focused) {
        c.setBorder(new TitledBorder("Управление стрелками" + (focused ? " (фокус)" : "")));
    }

    private String selectedColorName() {
        if (rbRed.isSelected()) return "Red";
        if (rbBlue.isSelected()) return "Blue";
        return "Yellow";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnSendColor) {
            String color = selectedColorName();
            receiver.processColor(color);
            status.setText("Отправлен цвет: " + color);
        } else if (src == btnLoadImg) {
            chooseImage();
        } else if (src == btnSendImg) {
            if (loadedImage != null) {
                receiver.processImage(loadedImage);
                status.setText("Изображение отправлено");
            } else {
                status.setText("Сначала загрузите изображение");
            }
        } else if (src == btnSendTime) {
            Date now = new Date();
            receiver.processTime(now);
            status.setText("Отправлено время: " + now.getHours() + ":" + now.getMinutes() + ":" + now.getSeconds());
        } else if (src == btnSendUrl) {
            String txt = urlField.getText().trim();
            try {
                if (!txt.matches("^[a-zA-Z][a-zA-Z0-9+.-]*:.*$")) {
                    txt = "https://" + txt;
                }
                URL url = new URL(txt);
                receiver.processUrlAndOpen(url);
                status.setText("URL передан и открыт: " + url);
            } catch (MalformedURLException ex) {
                status.setText("Некорректный URL");
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(txt), null);
                JOptionPane.showMessageDialog(this, "Некорректный URL: " + ex.getMessage(), "Ошибка URL", JOptionPane.ERROR_MESSAGE);
            }
        } else if (src == btnClearLines) {
            receiver.clearLines();
            status.setText("Линии очищены");
        } else if (src == btnResetCircle) {
            receiver.resetCircle();
            status.setText("Окружность сброшена");
        }
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выбор изображения");
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                loadedImage = ImageIO.read(file);
                if (loadedImage != null) {
                    // preview scale
                    Image scaled = loadedImage.getScaledInstance(imgPreview.getWidth(), imgPreview.getHeight(), Image.SCALE_SMOOTH);
                    imgPreview.setText("");
                    imgPreview.setIcon(new ImageIcon(scaled));
                    status.setText("Загружено: " + file.getName());
                } else {
                    imgPreview.setIcon(null);
                    imgPreview.setText("Не удалось загрузить");
                }
            } catch (Exception ex) {
                imgPreview.setIcon(null);
                imgPreview.setText("Ошибка загрузки");
                JOptionPane.showMessageDialog(this, "Ошибка загрузки изображения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean isCircleMode() {
        return arrowMode.getSelectedIndex() == 1;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT) {
            receiver.processArrowKey(code, isCircleMode());
            status.setText("Код стрелки: " + code + (isCircleMode() ? " (окружность)" : " (линия)"));
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void mouseClicked(MouseEvent e) { requestFocusInWindow(); }
    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void focusGained(FocusEvent e) { setBorder(BorderFactory.createLineBorder(new Color(0,120,215))); }
    @Override
    public void focusLost(FocusEvent e) { setBorder(null); }
}
