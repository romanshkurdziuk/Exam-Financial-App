import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FinancialApp extends JFrame {

    // 1. Хранилище данных (по заданию ArrayList)
    private ArrayList<Transaction> transactions = new ArrayList<>();

    // 2. Элементы интерфейса
    private DefaultTableModel tableModel; // Модель данных для таблицы
    private JLabel balanceLabel;          // Текст с балансом
    
    // Поля ввода
    private JTextField dateField, descField, amountField;
    private JComboBox<String> typeBox;

    public FinancialApp() 
    {
        setTitle("Финансовый калькулятор (Вариант 2)");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // По центру экрана
        setLayout(new BorderLayout());

        // --- ВЕРХНЯЯ ПАНЕЛЬ (ВВОД) ---
        JPanel inputPanel = new JPanel(new FlowLayout());
        
        dateField = new JTextField(10);
        dateField.setBorder(BorderFactory.createTitledBorder("Дата"));
        
        typeBox = new JComboBox<>(new String[]{"Доход", "Расход"});
        typeBox.setBorder(BorderFactory.createTitledBorder("Тип"));
        
        descField = new JTextField(15);
        descField.setBorder(BorderFactory.createTitledBorder("Описание"));
        
        amountField = new JTextField(10);
        amountField.setBorder(BorderFactory.createTitledBorder("Сумма"));

        inputPanel.add(dateField);
        inputPanel.add(typeBox);
        inputPanel.add(descField);
        inputPanel.add(amountField);

        add(inputPanel, BorderLayout.NORTH);

        // --- ЦЕНТРАЛЬНАЯ ПАНЕЛЬ (ТАБЛИЦА) ---
        // Заголовки столбцов
        String[] columns = {"Дата", "Тип", "Описание", "Сумма"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        
        // Добавляем таблицу в панель с прокруткой
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- НИЖНЯЯ ПАНЕЛЬ (КНОПКИ И БАЛАНС) ---
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new ButtonStyle("1. Добавить");
        JButton btnShowAll = new ButtonStyle("2. Показать все");
        JButton btnBalance = new ButtonStyle("3. Баланс");
        JButton btnFilter = new ButtonStyle("4. Фильтр");
        JButton btnExit = new ButtonStyle("5. Выход");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnShowAll);
        buttonPanel.add(btnBalance);
        buttonPanel.add(btnFilter);
        buttonPanel.add(btnExit);

        // Метка баланса
        balanceLabel = new JLabel("Текущий баланс: 0.0", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));

        bottomPanel.add(balanceLabel);
        bottomPanel.add(buttonPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // --- ЛОГИКА КНОПОК (ОБРАБОТЧИКИ СОБЫТИЙ) ---
        
        // 1. Добавить транзакцию
        btnAdd.addActionListener(e -> addTransaction());

        // 2. Показать все
        btnShowAll.addActionListener(e -> updateTable(transactions));

        // 3. Рассчитать баланс
        btnBalance.addActionListener(e -> calculateBalance());

        // 4. Фильтр
        btnFilter.addActionListener(e -> filterTransactions());

        // 5. Выход
        btnExit.addActionListener(e -> System.exit(0));
    }

    // --- МЕТОДЫ ЛОГИКИ ---

    private void addTransaction() {
        try {
            String dateRaw = dateField.getText().trim(); // .trim() убирает пробелы по краям
            String desc = descField.getText().trim();
            String amountStr = amountField.getText().trim();
            String type = (String) typeBox.getSelectedItem();

            // 1. Проверка на пустоту
            if (dateRaw.isEmpty() || desc.isEmpty() || amountStr.isEmpty()) {
                throw new IllegalArgumentException("Заполните все поля!");
            }

            // 2. ВАЛИДАЦИЯ ДАТЫ (НОВАЯ ЧАСТЬ)
            // Задаем формат: день.месяц.год
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            try {
                // Пытаемся превратить строку в дату. 
                // Если дата некорректна (например 30.02.2023), здесь вылетит ошибка.
                LocalDate.parse(dateRaw, formatter);
            } catch (DateTimeParseException e) {
                // Если ошибка случилась, кидаем свое сообщение
                throw new IllegalArgumentException("Неверный формат даты!\nИспользуйте формат: дд.мм.гггг\n(Например: 25.10.2023)");
            }

            // 3. Валидация числа
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть > 0");

            // 4. Всё ок - создаем и добавляем
            Transaction t = new Transaction(dateRaw, desc, amount, type);
            transactions.add(t);
            
            updateTable(transactions);
            
            // Очистка полей
            amountField.setText("");
            descField.setText("");
            // Дату можно не стирать, так удобнее вводить следующую
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: В поле 'Сумма' должно быть число!", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка данных", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateTable(ArrayList<Transaction> listToShow) {
        // Очищаем таблицу
        tableModel.setRowCount(0);
        // Заполняем заново
        for (Transaction t : listToShow) {
            tableModel.addRow(new Object[]{
                t.getDate(), t.getType(), t.getDescription(), t.getAmount()
            });
        }
    }

    private void calculateBalance() {
        double income = 0;
        double expense = 0;

        for (Transaction t : transactions) {
            if ("Доход".equals(t.getType())) income += t.getAmount();
            else expense += t.getAmount();
        }

        double total = income - expense;
        balanceLabel.setText("Доход: " + income + " | Расход: " + expense + " | ИТОГ: " + total);
        
        JOptionPane.showMessageDialog(this, "Текущий баланс: " + total, "Баланс", JOptionPane.INFORMATION_MESSAGE);
    }

    private void filterTransactions() {
        String[] options = {"Доход", "Расход"};
        int choice = JOptionPane.showOptionDialog(this, "Выберите тип операций:", "Фильтр",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice != -1) { // Если пользователь не закрыл окно крестиком
            String selectedType = options[choice];
            ArrayList<Transaction> filtered = new ArrayList<>();
            for (Transaction t : transactions) {
                if (t.getType().equals(selectedType)) {
                    filtered.add(t);
                }
            }
            updateTable(filtered);
        }
    }

    class ButtonStyle extends JButton {
        public ButtonStyle(String text) {
            super(text);
            setBackground(new Color(70, 130, 180)); // Синий цвет
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setFont(new Font("Arial", Font.BOLD, 12));
        }
    }

    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> {
            new FinancialApp().setVisible(true);
        });
    }
}