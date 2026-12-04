package com.example.staff.ui;

import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

class BookPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JTextField keywordField = new JTextField(20);

    BookPanel(ApiClient api) {
        super(new BorderLayout(8, 8));
        this.api = api;
        model = new DefaultTableModel(new Object[] {"ID", "ISBN", "书名", "库存", "定价"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = new JPanel();
        top.add(keywordField);
        var searchBtn = new JButton("搜索");
        searchBtn.addActionListener(e -> reload());
        top.add(searchBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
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