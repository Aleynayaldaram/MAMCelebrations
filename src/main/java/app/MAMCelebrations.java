/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author yaley
 */
public class MAMCelebrations 
{
    public static void main(String[] args) 
    {
        Connect.createTables();
        javax.swing.SwingUtilities.invokeLater(() -> new ClientForm().setVisible(true));
    }
}
