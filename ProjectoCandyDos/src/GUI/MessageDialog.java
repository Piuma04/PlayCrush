package GUI;

import javax.swing.*;

import VisualPlayers.Resources;

import java.awt.*;
import java.awt.event.*;

@SuppressWarnings("serial")
public class MessageDialog extends JDialog {

    private static final String font = "SansSerif";
    protected static final String[] resources = { "bg_gamedata.png" };

    private ImageIcon backgroundImage;

    public MessageDialog(Frame parent, String message, String buttonMessage) {
        super(parent, "", ModalityType.DOCUMENT_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        backgroundImage = new ImageIcon(Resources.getBackgroundImage());
        JPanel contentPane = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                backgroundImage.paintIcon(this, g, 0, 0);
            }
        };

        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        //contentPane.setBackground();

        JLabel text = new JLabel(message, SwingConstants.CENTER);
        text.setFont(new Font(font, Font.PLAIN, 32));
        text.setForeground(Resources.getForegroundColor());

        JButton closeButton = new JButton(buttonMessage);
        closeButton.addActionListener(e -> dispose());
        closeButton.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    dispose();
                }
            }
        });

        closeButton.setForeground(Color.BLACK);
        closeButton.setFocusPainted(false);
        closeButton.setBackground(new Color(200, 200, 200));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);

        contentPane.add(text, BorderLayout.CENTER);
        contentPane.add(buttonPanel, BorderLayout.SOUTH);

        contentPane.setPreferredSize(new Dimension(300, 150));
        contentPane.setBorder(BorderFactory.createLineBorder(Color.WHITE));

        setUndecorated(true);
        getRootPane().setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setContentPane(contentPane);

        pack();
        setLocationRelativeTo(parent);
        setVisible(true);

        setFocusable(true);
        requestFocus();
    }
}