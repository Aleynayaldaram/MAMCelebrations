  package app;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ClientForm extends JFrame 
{

    private final ClientRepository repo = new ClientRepository();
    private List<Client> clients = new ArrayList<>();

    private final JTextField firstName = new JTextField();
    private final JTextField lastName = new JTextField();
    private final JTextField phone = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField address = new JTextField();
    private final JTextField search = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Име", "Фамилия", "Телефон", "Имейл", "Адрес"}, 0) 
    {
        @Override
        public boolean isCellEditable(int row, int column)
        {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public ClientForm() 
    {
        setTitle("MAM Celebrations Events - Клиенти");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel fields = new JPanel(new GridLayout(5, 2, 5, 5));
        fields.add(new JLabel("Име:"));
        fields.add(firstName);
        fields.add(new JLabel("Фамилия:"));
        fields.add(lastName);
        fields.add(new JLabel("Телефон:"));
        fields.add(phone);
        fields.add(new JLabel("Имейл:"));
        fields.add(email);
        fields.add(new JLabel("Адрес:"));
        fields.add(address);

        JButton addButton = new JButton("Добави");
        JButton editButton = new JButton("Редактирай");
        JButton deleteButton = new JButton("Изтрий");
        JButton searchButton = new JButton("Търси");

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(search);
        buttons.add(searchButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(fields, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addButton.addActionListener(e -> save(0));
        editButton.addActionListener(e -> 
        {
            Client c = selected();
            if (c != null) {
                save(c.getId());
            }
        });
        deleteButton.addActionListener(e -> delete());
        searchButton.addActionListener(e -> load());
        table.getSelectionModel().addListSelectionListener(e -> showSelected());

        load();
    }

    private void load() 
    {
        try 
        {
            clients = repo.searchByName(search.getText().trim());
            model.setRowCount(0);
            for (Client c : clients)
            {
                model.addRow(new Object[]{c.getFirstName(), c.getLastName(),
                    c.getPhone(), c.getEmail(), c.getAddress()});
            }
        } catch (SQLException ex)
        {
            showError(ex);
        }
    }

    private void save(int id) 
    {
        if (firstName.getText().isBlank() || lastName.getText().isBlank()) 
        {
            JOptionPane.showMessageDialog(this, "Въведете име и фамилия!");
            return;
        }
        Client c = new Client(id, firstName.getText().trim(), lastName.getText().trim(),
                phone.getText().trim(), email.getText().trim(), address.getText().trim());
        try 
        {
            if (id == 0) 
            {
                repo.insert(c);
            } else 
            {
                repo.update(c);
            }
            load();
        } catch (SQLException ex)
        {
            showError(ex);
        }
    }

    private void delete() 
    {
        Client c = selected();
        if (c == null)
        {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Изтриване на " + c + "?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            try 
            {
                repo.delete(c.getId());
                load();
            } catch (SQLException ex) 
            {
                showError(ex);
            }
        }
    }

    private Client selected()
    {
        int row = table.getSelectedRow();
        return row < 0 ? null : clients.get(row);
    }

    private void showSelected() 
    {
        Client c = selected();
        if (c != null) 
        {
            firstName.setText(c.getFirstName());
            lastName.setText(c.getLastName());
            phone.setText(c.getPhone());
            email.setText(c.getEmail());
            address.setText(c.getAddress());
        }
    }

    private void showError(SQLException ex)
    {
        JOptionPane.showMessageDialog(this, "Грешка: " + ex.getMessage());
    }
}