package app;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import static javax.swing.WindowConstants.DISPOSE_ON_CLOSE;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EventForm extends JFrame
{
    private static final Color BACKGROUND = new Color(255, 240, 245);
    private static final Color ACCENT = new Color(156, 39, 99);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final String[] TYPES = {"Сватба", "Рожден ден", "Абитуриентски бал"};
    private static final String[] STATUSES = {"Запитване", "Потвърдено", "Отказано"};

    private final EventRepository repo = new EventRepository();
    private final ClientRepository clientRepo = new ClientRepository();
    private List<Event> events = new ArrayList<>();

    private final JComboBox<Client> clientBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
    private final JTextField honoree = new JTextField();
    private final JSpinner dateSpinner = new JSpinner(
            new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JTextField location = new JTextField();
    private final JSpinner guests = new JSpinner(new SpinnerNumberModel(50, 0, 5000, 1));
    private final JTextField budget = new JTextField();
    private final JComboBox<String> statusBox = new JComboBox<>(STATUSES);
    private final JSpinner age = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));
    private final JTextField school = new JTextField();

    private final JLabel honoreeLabel = new JLabel();
    private final JLabel ageLabel = new JLabel("Навършва години:");
    private final JLabel schoolLabel = new JLabel("Училище:");
    private final JLabel summary = new JLabel(" ");

    private final JTextField search = new JTextField(15);
    private final JComboBox<String> filterType = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Клиент", "Вид", "Честван/и", "Дата", "Място", "Гости",
                "Бюджет", "Статус", "Дни до събитието"}, 0)
    {
        @Override
        public boolean isCellEditable(int row, int column)
        {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public EventForm()
    {
        setTitle("MAM Celebrations Events - Събития");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(5, 5));

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy"));

        filterType.addItem("Всички видове");
        for (String t : TYPES)
        {
            filterType.addItem(t);
        }
        loadClients();

        JButton newClientButton = new JButton("+ Нов");
        newClientButton.addActionListener(e -> openClients());
        JPanel clientCell = new JPanel(new BorderLayout(5, 0));
        clientCell.setOpaque(false);
        clientCell.add(clientBox, BorderLayout.CENTER);
        clientCell.add(newClientButton, BorderLayout.EAST);

        
        JPanel fields = new JPanel(new GridLayout(5, 4, 10, 8));
        fields.setOpaque(false);
        fields.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        fields.add(new JLabel("Клиент:"));
        fields.add(clientCell);
        fields.add(new JLabel("Вид събитие:"));
        fields.add(typeBox);
        fields.add(honoreeLabel);
        fields.add(honoree);
        fields.add(new JLabel("Дата:"));
        fields.add(dateSpinner);
        fields.add(new JLabel("Място:"));
        fields.add(location);
        fields.add(new JLabel("Брой гости:"));
        fields.add(guests);
        fields.add(new JLabel("Бюджет (лв.):"));
        fields.add(budget);
        fields.add(new JLabel("Статус:"));
        fields.add(statusBox);
        fields.add(ageLabel);
        fields.add(age);
        fields.add(schoolLabel);
        fields.add(school);

        JButton addButton = createButton("Добави");
        JButton editButton = createButton("Редактирай");
        JButton deleteButton = createButton("Изтрий");
        JButton searchButton = createButton("Търси");
        JButton exportButton = createButton("Експорт в CSV");

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(new JLabel("Търсене по име:"));
        buttons.add(search);
        buttons.add(filterType);
        buttons.add(searchButton);
        buttons.add(exportButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.setOpaque(false);
        top.add(fields, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        summary.setBorder(BorderFactory.createEmptyBorder(4, 15, 6, 15));
        summary.setFont(new Font("Arial", Font.BOLD, 13));
        summary.setForeground(ACCENT);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());

        typeBox.addActionListener(e -> updateTypeFields());
        addButton.addActionListener(e -> save(0));
        editButton.addActionListener(e ->
        {
            Event ev = selected();
            if (ev != null)
            {
                save(ev.getId());
            }
        });
        deleteButton.addActionListener(e -> delete());
        searchButton.addActionListener(e -> load());
        exportButton.addActionListener(e -> exportCsv());
        table.getSelectionModel().addListSelectionListener(e -> showSelected());

        updateTypeFields();
        load();

        if (clientBox.getItemCount() == 0)
        {
            JOptionPane.showMessageDialog(this,
                    "Все още няма клиенти. Натиснете \"+ Нов\", за да добавите клиент.");
        }
    }

    private JButton createButton(String text)
    {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        return button;
    }

    private void loadClients()
    {
        try
        {
            for (Client c : clientRepo.findAll())
            {
                clientBox.addItem(c);
            }
        } catch (SQLException ex)
        {
            showError(ex.getMessage());
        }
    }

    
    private void openClients()
    {
        ClientForm form = new ClientForm();
        form.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent e)
            {
                clientBox.removeAllItems();
                loadClients();
            }
        });
        form.setVisible(true);
    }

    
    private void updateTypeFields()
    {
        String type = (String) typeBox.getSelectedItem();
        boolean birthday = "Рожден ден".equals(type);
        boolean prom = "Абитуриентски бал".equals(type);

        honoreeLabel.setText(birthday ? "Рожденик:" : prom ? "Абитуриент:" : "Младоженци:");
        age.setEnabled(birthday);
        ageLabel.setEnabled(birthday);
        school.setEnabled(prom);
        schoolLabel.setEnabled(prom);
        if (!birthday)
        {
            age.setValue(0);
        }
        if (!prom)
        {
            school.setText("");
        }
    }

    
    private String displayStatus(Event e)
    {
        if ("Потвърдено".equals(e.getStatus()) && e.getDate() != null
                && e.getDate().isBefore(LocalDate.now()))
        {
            return "Проведено";
        }
        return e.getStatus();
    }

    private void load()
    {
        try
        {
            String type = filterType.getSelectedIndex() <= 0 ? "" : (String) filterType.getSelectedItem();
            events = repo.search(search.getText().trim(), type);
            model.setRowCount(0);
            double total = 0;
            for (Event e : events)
            {
                String daysLeft = "";
                if (e.getDate() != null && !"Отказано".equals(e.getStatus()))
                {
                    long days = ChronoUnit.DAYS.between(LocalDate.now(), e.getDate());
                    daysLeft = days < 0 ? "минало" : String.valueOf(days);
                }
                total += e.getBudget();
                model.addRow(new Object[]{e.getClientName(), e.getType(), e.getHonoreeName(),
                    e.getDate() == null ? "" : e.getDate().format(DATE_FORMAT),
                    e.getLocation(), e.getGuests(),
                    String.format("%.2f", e.getBudget()), displayStatus(e), daysLeft});
            }
            summary.setText("Събития: " + events.size()
                    + "   |   Общ бюджет: " + String.format("%.2f", total) + " лв.");
        } catch (SQLException ex)
        {
            showError(ex.getMessage());
        }
    }

    
    private Event readForm(int id)
    {
        Client client = (Client) clientBox.getSelectedItem();
        if (client == null)
        {
            showError("Първо изберете или добавете клиент!");
            return null;
        }
        if (honoree.getText().isBlank())
        {
            showError("Въведете " + honoreeLabel.getText().replace(":", "").toLowerCase() + "!");
            return null;
        }
        double budgetValue = 0;
        if (!budget.getText().isBlank())
        {
            try
            {
                budgetValue = Double.parseDouble(budget.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex)
            {
                showError("Бюджетът трябва да е число.");
                return null;
            }
        }
        Integer ageValue = null;
        if (age.isEnabled())
        {
            if ((int) age.getValue() <= 0)
            {
                showError("Въведете на колко години става рожденикът.");
                return null;
            }
            ageValue = (int) age.getValue();
        }
        String schoolValue = "";
        if (school.isEnabled())
        {
            if (school.getText().isBlank())
            {
                showError("Въведете училище.");
                return null;
            }
            schoolValue = school.getText().trim();
        }
        LocalDate eventDate = ((Date) dateSpinner.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        return new Event(id, client.getId(), client.toString(),
                (String) typeBox.getSelectedItem(), honoree.getText().trim(), eventDate,
                location.getText().trim(), (int) guests.getValue(), budgetValue,
                (String) statusBox.getSelectedItem(), ageValue, schoolValue);
    }

    private void save(int id)
    {
        Event e = readForm(id);
        if (e == null)
        {
            return;
        }
        try
        {
            if (id == 0)
            {
                repo.insert(e);
            } else
            {
                repo.update(e);
            }
            load();
        } catch (SQLException ex)
        {
            showError(ex.getMessage());
        }
    }

    private void delete()
    {
        Event e = selected();
        if (e == null)
        {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Изтриване на " + e + "?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            try
            {
                repo.delete(e.getId());
                load();
            } catch (SQLException ex)
            {
                showError(ex.getMessage());
            }
        }
    }

    private Event selected()
    {
        int row = table.getSelectedRow();
        return row < 0 ? null : events.get(row);
    }

    private void showSelected()
    {
        Event e = selected();
        if (e == null)
        {
            return;
        }
        for (int i = 0; i < clientBox.getItemCount(); i++)
        {
            if (clientBox.getItemAt(i).getId() == e.getClientId())
            {
                clientBox.setSelectedIndex(i);
            }
        }
        typeBox.setSelectedItem(e.getType());   
        honoree.setText(e.getHonoreeName());
        if (e.getDate() != null)
        {
            dateSpinner.setValue(Date.from(e.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        location.setText(e.getLocation());
        guests.setValue(e.getGuests());
        budget.setText(String.valueOf(e.getBudget()));
        statusBox.setSelectedItem(e.getStatus());
        age.setValue(e.getAge() == null ? 0 : e.getAge());
        school.setText(e.getSchool() == null ? "" : e.getSchool());
    }

    
    private void exportCsv()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("events.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        StringBuilder sb = new StringBuilder("\uFEFF");
        for (int c = 0; c < model.getColumnCount(); c++)
        {
            sb.append(c == 0 ? "" : ";").append(model.getColumnName(c));
        }
        sb.append("\n");
        for (int r = 0; r < model.getRowCount(); r++)
        {
            for (int c = 0; c < model.getColumnCount(); c++)
            {
                Object value = model.getValueAt(r, c);
                String text = value == null ? "" : value.toString().replace("\"", "\"\"");
                sb.append(c == 0 ? "" : ";").append('"').append(text).append('"');
            }
            sb.append("\n");
        }
        try
        {
            Files.writeString(chooser.getSelectedFile().toPath(), sb.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Файлът е записан.");
        } catch (IOException ex)
        {
            showError(ex.getMessage());
        }
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, "Грешка: " + message);
    }

    
    private static class StatusRenderer extends DefaultTableCellRenderer
    {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected)
            {
                String s = value == null ? "" : value.toString();
                switch (s)
                {
                    case "Потвърдено" -> c.setForeground(new Color(30, 130, 60));
                    case "Отказано" -> c.setForeground(new Color(190, 40, 40));
                    case "Проведено" -> c.setForeground(Color.GRAY);
                    default -> c.setForeground(ACCENT);
                }
            }
            return c;
        }
    }
}
