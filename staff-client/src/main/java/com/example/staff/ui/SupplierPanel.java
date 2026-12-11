package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.List;

class SupplierPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel supplierModel;
    private final DefaultTableModel bookModel;
    private long selectedSupplierId = -1;
    private final JTextField nameField = new JTextField(16);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField bookIdField = new JTextField(6);
    private final JTextField priceField = new JTextField(8);

    SupplierPanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        supplierModel = new DefaultTableModel(new Object[] {"supplierId", "名称", "电话"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookModel = new DefaultTableModel(new Object[] {"bookId", "ISBN", "书名", "供货价"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var supplierTable = new JTable(supplierModel);
        var bookTable = new JTable(bookModel);
        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = supplierTable.getSelectedRow();
            if (row >= 0) {
                selectedSupplierId = ((Number) supplierModel.getValueAt(row, 0)).longValue();
                loadBooks(selectedSupplierId);
            }
        });

        var top = StaffUi.bar();
        top.add(nameField);
        top.add(phoneField);
        var addBtn = new JButton("新增供应商");
        addBtn.addActionListener(e -> Async.run(
                () -> {
                    api.createSupplier(nameField.getText().trim(), phoneField.getText().trim());
                    return api.listSuppliers();
                },
                this::fillSuppliers));
        var refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> reloadSuppliers());
        top.add(addBtn);
        top.add(refreshBtn);

        var bookBar = StaffUi.bar();
        bookBar.add(new javax.swing.JLabel("bookId"));
        bookBar.add(bookIdField);
        bookBar.add(new javax.swing.JLabel("供货价"));
        bookBar.add(priceField);
        var linkBtn = new JButton("维护供货书目");
        linkBtn.addActionListener(e -> {
            if (selectedSupplierId < 0) {
                StaffClientApp.showError("请先选择供应商");
                return;
            }
            try {
                long bookId = Long.parseLong(bookIdField.getText().trim());
                BigDecimal price = new BigDecimal(priceField.getText().trim());
                long sid = selectedSupplierId;
                Async.run(
                        () -> {
                            api.upsertSupplierBook(sid, bookId, price);
                            return api.listSupplierBooks(sid);
                        },
                        this::fillBooks);
            } catch (NumberFormatException ex) {
                StaffClientApp.showError("bookId/价格格式错误");
            }
        });
        bookBar.add(linkBtn);

        var split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT, StaffUi.wrap(supplierTable), StaffUi.wrap(bookTable));
        split.setResizeWeight(0.45);
        split.setBorder(null);
        split.setOpaque(false);

        var center = new JPanel(new BorderLayout());
        center.add(bookBar, BorderLayout.NORTH);
        center.add(split, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        reloadSuppliers();
    }

    private void reloadSuppliers() {
        Async.run(() -> api.listSuppliers(), this::fillSuppliers);
    }

    private void loadBooks(long supplierId) {
        Async.run(() -> api.listSupplierBooks(supplierId), this::fillBooks);
    }

    private void fillSuppliers(List<ApiClient.SupplierRow> rows) {
        supplierModel.setRowCount(0);
        bookModel.setRowCount(0);
        selectedSupplierId = -1;
        for (ApiClient.SupplierRow r : rows) {
            supplierModel.addRow(new Object[] {r.supplierId(), r.name(), r.phone()});
        }
    }

    private void fillBooks(List<ApiClient.SupplierBookRow> rows) {
        bookModel.setRowCount(0);
        for (ApiClient.SupplierBookRow r : rows) {
            bookModel.addRow(new Object[] {r.bookId(), r.isbn(), r.title(), r.supplyPrice()});
        }
    }
}