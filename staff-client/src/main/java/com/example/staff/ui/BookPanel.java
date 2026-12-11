package com.example.staff.ui;

import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.List;

class BookPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JTextField keywordField = new JTextField(20);
    private final JTextField isbnField = new JTextField(14);
    private final JTextField titleField = new JTextField(18);
    private final JTextField publisherField = new JTextField(4);
    private final JTextField priceField = new JTextField(6);

    BookPanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        model = new DefaultTableModel(new Object[] {"ID", "ISBN", "书名", "库存", "定价"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = StaffUi.bar();
        top.add(keywordField);
        var searchBtn = new JButton("搜索");
        searchBtn.addActionListener(e -> reload());
        top.add(searchBtn);
        var createBar = StaffUi.bar();
        createBar.add(new javax.swing.JLabel("ISBN"));
        createBar.add(isbnField);
        createBar.add(new javax.swing.JLabel("书名"));
        createBar.add(titleField);
        createBar.add(new javax.swing.JLabel("出版社ID"));
        createBar.add(publisherField);
        publisherField.setText("1");
        createBar.add(new javax.swing.JLabel("定价"));
        createBar.add(priceField);
        var addBtn = new JButton("新增书目");
        addBtn.addActionListener(e -> {
            try {
                String isbn = isbnField.getText().trim();
                String title = titleField.getText().trim();
                long publisherId = Long.parseLong(publisherField.getText().trim());
                BigDecimal price = new BigDecimal(priceField.getText().trim());
                if (isbn.isEmpty() || title.isEmpty()) {
                    com.example.staff.StaffClientApp.showError("ISBN 与书名不能为空");
                    return;
                }
                Async.run(
                        () -> api.createBook(isbn, title, publisherId, price),
                        id -> {
                            com.example.staff.StaffClientApp.showInfo("已创建 bookId=" + id);
                            reload();
                        });
            } catch (NumberFormatException ex) {
                com.example.staff.StaffClientApp.showError("出版社ID或定价格式错误");
            }
        });
        createBar.add(addBtn);
        var north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(createBar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(StaffUi.wrap(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        Async.run(() -> api.listBooks(keywordField.getText()), this::fill);
    }

    private void fill(List<ApiClient.BookRow> rows) {
        model.setRowCount(0);
        for (ApiClient.BookRow r : rows) {
            model.addRow(new Object[] {r.bookId(), r.isbn(), r.title(), r.stockQty(), r.price()});
        }
    }
}