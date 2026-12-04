package app;

public class MAMCelebrations 
{
    public static void main(String[] args) 
    {
        Connect.createTables();
        javax.swing.SwingUtilities.invokeLater(() -> new MainForm().setVisible(true));
    }
}