import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;
import javax.swing.*;

class Task {
    private String title;
    private String description;
    private boolean isDone;

    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.isDone = false;
    }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public boolean isDone() { return isDone; }

    public void markDone() { this.isDone = true; }

    @Override
    public String toString() {
        return (isDone ? "[✓] " : "[ ] ") + title + " - " + description;
    }
}

class ReminderTask extends Task {
    private String reminderTime;

    public ReminderTask(String title, String description, String reminderTime) {
        super(title, description);
        this.reminderTime = reminderTime;
    }

    public String getReminderTime() {
        return reminderTime;
    }

    @Override
    public String toString() {
        return super.toString() + " (Reminder at: " + reminderTime + ")";
    }
}

class TaskManager {
    private List<Task> tasks = new ArrayList<>();

    public void addTask(Task task) {
        tasks.add(task);
    }

    public void removeTask(int index) {
        tasks.remove(index);
    }

    public List<Task> getTasks() {
        return tasks;
    }
}

class TaskAppGUI extends JFrame {
    private TaskManager manager = new TaskManager();
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> taskList = new JList<>(listModel);
    private JLabel clockLabel = new JLabel();

    public TaskAppGUI() {
        setTitle("To-Do List App");
        setSize(550, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color backgroundColor = new Color(248, 251, 255);
        Color inputColor = new Color(235, 240, 255);
        Color btnColor = new Color(70, 130, 180);

        getContentPane().setBackground(backgroundColor);

        // Welcome & clock panel
        JLabel welcomeLabel = new JLabel("Welcome to your To-Do List!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(30, 60, 150));
        startWelcomeColorChange(welcomeLabel);

        clockLabel.setHorizontalAlignment(JLabel.CENTER);
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clockLabel.setForeground(new Color(100, 100, 100));
        startClock();

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(backgroundColor);
        topPanel.add(welcomeLabel);
        topPanel.add(clockLabel);

        add(topPanel, BorderLayout.NORTH);

        // Inputs
        JTextField titleField = new JTextField(15);
        JTextField descField = new JTextField(15);
        JTextField reminderField = new JTextField(10);

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");

        addBtn.setBackground(btnColor); addBtn.setForeground(Color.WHITE);
        editBtn.setBackground(btnColor); editBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(btnColor); deleteBtn.setForeground(Color.WHITE);

        JPanel inputPanel = new JPanel(new GridLayout(5, 2));
        inputPanel.setBackground(inputColor);
        inputPanel.add(new JLabel("Title:")); inputPanel.add(titleField);
        inputPanel.add(new JLabel("Description:")); inputPanel.add(descField);
        inputPanel.add(new JLabel("Reminder (optional):")); inputPanel.add(reminderField);
        inputPanel.add(addBtn); inputPanel.add(editBtn); inputPanel.add(deleteBtn);

        add(new JScrollPane(taskList), BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        // Button Actions
        addBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descField.getText().trim();
            String rem = reminderField.getText().trim();

            if (title.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and Description are required.");
                return;
            }

            Task task;
            if (rem.isEmpty()) {
                task = new Task(title, desc);
            } else {
                task = new ReminderTask(title, desc, rem);
                new Timer().schedule(new TimerTask() {
                    public void run() {
                        JOptionPane.showMessageDialog(null, "Reminder: " + title);
                    }
                }, 5000);
            }

            manager.addTask(task);
            listModel.addElement(task.toString());
            titleField.setText(""); descField.setText(""); reminderField.setText("");
        });

        editBtn.addActionListener(e -> {
            int idx = taskList.getSelectedIndex();
            if (idx != -1) {
                String title = titleField.getText().trim();
                String desc = descField.getText().trim();
                String rem = reminderField.getText().trim();

                if (title.isEmpty() || desc.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Title and Description are required.");
                    return;
                }

                Task newTask = rem.isEmpty() ?
                        new Task(title, desc) :
                        new ReminderTask(title, desc, rem);

                manager.getTasks().set(idx, newTask);
                listModel.set(idx, newTask.toString());

                titleField.setText(""); descField.setText(""); reminderField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Select a task to edit.");
            }
        });

        deleteBtn.addActionListener(e -> {
            int idx = taskList.getSelectedIndex();
            if (idx != -1) {
                manager.removeTask(idx);
                listModel.remove(idx);
            } else {
                JOptionPane.showMessageDialog(this, "Select a task to delete.");
            }
        });

        taskList.addListSelectionListener(e -> {
            int idx = taskList.getSelectedIndex();
            if (idx != -1) {
                Task selectedTask = manager.getTasks().get(idx);
                titleField.setText(selectedTask.getTitle());
                descField.setText(selectedTask.getDescription());
                if (selectedTask instanceof ReminderTask) {
                    reminderField.setText(((ReminderTask) selectedTask).getReminderTime());
                } else {
                    reminderField.setText("");
                }
            }
        });
    }

    private void startClock() {
        Timer clockTimer = new Timer();
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    clockLabel.setText("Today is " +
                            new SimpleDateFormat("EEEE, dd MMM yyyy | HH:mm:ss").format(new Date()));
                });
            }
        }, 0, 1000);
    }

    private void startWelcomeColorChange(JLabel label) {
        Timer colorTimer = new Timer();
        Color[] colors = {
            Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, Color.MAGENTA, Color.CYAN, Color.PINK
        };
        colorTimer.scheduleAtFixedRate(new TimerTask() {
            int index = 0;
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    label.setForeground(colors[index]);
                    index = (index + 1) % colors.length;
                });
            }
        }, 0, 1000);
    }
}

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TaskAppGUI().setVisible(true);
        });
    }
}
