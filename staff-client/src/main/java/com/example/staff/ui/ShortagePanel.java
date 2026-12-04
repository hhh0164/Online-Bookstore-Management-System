package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

class ShortagePanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JComboBox<ApiClient.SupplierRow> supplierBox = new JComboBox<>();
    private List<ApiClient.SupplierRow> suppliers = List.of();

    ShortagePanel(ApiClient api) {
        super(new BorderLayout(8, 8));
        this.api = api;
        supplierBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ApiClient.SupplierRow row) {
                    setText(row.name());
                }
                return this;
            }
        });
        model = new DefaultTableModel(
                new Object[] {"缺书ID", "bookId", "ISBN", "书名", "数量", "状态", "顾客"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);

        var form = new JPanel(new GridLayout(2, 4, 6, 6));
        var bookIdField = new JTextField(6);
        var qtyField = new JSpinner(new SpinnerNumberModel(5, 1, 9999, 1));
        var noteField = new JTextField(12);
        var registerBtn = new JButton("登记缺书");
        registerBtn.addActionListener(e -> {
            try {
                long bookId = Long.parseLong(bookIdField.getText().trim());
                int qty = (Integer) qtyField.getValue();
                Async.run(
                        () -> {
                            api.registerShortage(bookId, qty, noteField.getText());
                            return api.listShortages("OPEN");
                        },
                        this::fill);
            } catch (NumberFormatException ex) {
                StaffClientApp.showError("bookId 必须是数字");
            }
        });
        form.add(new JLabel("bookId"));
        form.add(bookIdField);
        form.add(new JLabel("数量"));
        form.add(qtyField);
        form.add(new JLabel("备注"));
        form.add(noteField);
        form.add(registerBtn);
        form.add(new JLabel(""));

        var actions = new JPanel();
        var refreshBtn = new JButton("刷新 OPEN");
        refreshBtn.addActionListener(e -> reload());
        actions.add(refreshBtn);
        actions.add(new JLabel("供应商"));
        actions.add(supplierBox);
        var poBtn = new JButton("为选中缺书生成采购单");
        poBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请选择缺书记录");
                return;
            }
            if (supplierBox.getSelectedItem() == null) {
                StaffClientApp.showError("请先加载供应商");
                return;
            }
            long shortageId = ((Number) model.getValueAt(row, 0)).longValue();
            ApiClient.SupplierRow sup = (ApiClient.SupplierRow) supplierBox.getSelectedItem();
            Async.run(
                    () -> api.purchaseFromShortage(shortageId, sup.supplierId(), null),
                    created -> {
                        StaffClientApp.showInfo("已创建采购单 " + created.poNo());
                        reload();
                    });
        });
        actions.add(poBtn);

        var north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadSuppliers();
        reload();
    }

    private void loadSuppliers() {
        Async.run(
                () -> api.listSuppliers(),
                list -> {
                    suppliers = list;
                    supplierBox.removeAllItems();
                    for (ApiClient.SupplierRow s : list) {
                        supplierBox.addItem(s);
                    }
                });
    }

    private void reload() {
        Async.run(() -> api.listShortages("OPEN"), this::fill);
    }

    private void fill(List<ApiClient.ShortageRow> rows) {
        model.setRowCount(0);
        for (ApiClient.ShortageRow r : rows) {
            model.addRow(new Object[] {
                r.shortageId(),
                r.bookId(),
                r.isbn(),
                r.title(),
                r.quantity(),
                r.status(),
                r.customerName()
            });
        }
    }
}