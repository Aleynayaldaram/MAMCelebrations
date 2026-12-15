package app;

import java.awt.*;
import java.net.URL;
import javax.swing.*;

public class MainForm extends JFrame 
{

    private static final Color BACKGROUND = new Color(255, 240, 245);
    private static final Color ACCENT = new Color(156, 39, 99);

    public MainForm() 
    {
        setTitle("MAM Celebrations");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(10, 10));

        JLabel picture = new JLabel("", SwingConstants.CENTER);
        URL url = getClass().getResource("/logo.png");
        if (url != null) 
        {
            Image image = new ImageIcon(url).getImage()
                    .getScaledInstance(-1, 340, Image.SCALE_SMOOTH);
            picture.setIcon(new ImageIcon(image));
        }
        add(picture, BorderLayout.CENTER);

        JPanel menu = new JPanel(new GridLayout(1, 3, 10, 0));
        menu.setBackground(BACKGROUND);
        menu.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JButton clientsButton = createButton("Клиенти");
        JButton eventsButton = createButton("Събития");
        JButton servicesButton = createButton("Услуги");

        clientsButton.addActionListener(e -> new ClientForm().setVisible(true));
        eventsButton.addActionListener(e -> new EventForm().setVisible(true));
        servicesButton.addActionListener(e -> new ServiceForm().setVisible(true));

        menu.add(clientsButton);
        menu.add(eventsButton);
        menu.add(servicesButton);
        add(menu, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) 
    {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(150, 45));
        return button;
    }

    private void showSoon() 
    {
        JOptionPane.showMessageDialog(this, "Модулът е в разработка.");
    }
}
