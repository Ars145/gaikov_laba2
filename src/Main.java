import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Апплеты: взаимодействие (эмуляция на Swing)");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(1100, 700);
            frame.setLocationRelativeTo(null);

            ReceiverPanel receiver = new ReceiverPanel();
            SenderPanel sender = new SenderPanel(receiver);

            JPanel content = new JPanel(new BorderLayout(12, 12));
            content.setBorder(new EmptyBorder(12, 12, 12, 12));

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                    wrapWithTitled(sender, "Главный апплет (Sender)"),
                    wrapWithTitled(receiver, "Второй апплет (Receiver)"));
            split.setResizeWeight(0.45);
            content.add(split, BorderLayout.CENTER);

            JLabel hint = new JLabel("Подсказка: кликните в левую панель, чтобы она приняла фокус и ловила стрелки.");
            hint.setBorder(new EmptyBorder(6,0,0,0));
            content.add(hint, BorderLayout.SOUTH);

            frame.setContentPane(content);
            frame.setVisible(true);
        });
    }

    private static JComponent wrapWithTitled(JComponent comp, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(comp, BorderLayout.CENTER);
        return panel;
    }
}