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

class SupplierPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JTextField nameField = new JTextField(16);
    private final JTextField phoneField = new JTextField(12);

    SupplierPanel(ApiClient api) {
        super(new BorderLayout(8, 8));
        this.api = api;
        model = new DefaultTableModel(new Object[] {"supplierId", "名称", "电话", "状态"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = new JPanel();
        top.add(nameField);
        top.add(phoneField);
        var addBtn = new JButton("新增供应商");
        addBtn.addActionListener(e -> Async.run(
                () -> {
                    api.createSupplier(nameField.getText().trim(), phoneField.getText().trim());
                    return api.listSuppliers();
                },
                this::fill));
        var refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> reload());
        top.add(addBtn);
        top.add(refreshBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        Async.run(() -> api.listSuppliers(), this::fill);
    }

    private void fill(List<ApiClient.SupplierRow> rows) {
        model.setRowCount(0);
        for (ApiClient.SupplierRow r : rows) {
            model.addRow(new Object[] {r.supplierId(), r.name(), r.phone(), r.status()});
        }
    }
}