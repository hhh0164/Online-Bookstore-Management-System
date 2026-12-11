package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

class InventoryPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JCheckBox lowOnly = new JCheckBox("仅低库存", false);

    InventoryPanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        model = new DefaultTableModel(new Object[] {"bookId", "ISBN", "书名", "库存", "安全库存"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = StaffUi.bar();
        var refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> reload());
        var scanBtn = new JButton("扫描低库存生成缺书");
        scanBtn.addActionListener(e -> Async.run(
                () -> {
                    api.scanLowStockShortages();
                    return api.listShortages("OPEN");
                },
                rows -> StaffClientApp.showInfo("已扫描，当前 OPEN 缺书 " + rows.size() + " 条")));
        top.add(lowOnly);
        top.add(refreshBtn);
        top.add(scanBtn);
        var qty = new JSpinner(new SpinnerNumberModel(1, -9999, 9999, 1));
        var adjustBtn = new JButton("对选中行调整库存");
        adjustBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请先选择一行");
                return;
            }
            long bookId = ((Number) model.getValueAt(row, 0)).longValue();
            int change = (Integer) qty.getValue();
            Async.run(
                    () -> {
                        api.adjustInventory(bookId, change);
                        return api.listInventory(lowOnly.isSelected());
                    },
                    this::fill);
        });
        top.add(new javax.swing.JLabel("调整量"));
        top.add(qty);
        top.add(adjustBtn);
        add(top, BorderLayout.NORTH);
        add(StaffUi.wrap(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        Async.run(() -> api.listInventory(lowOnly.isSelected()), this::fill);
    }

    private void fill(List<ApiClient.InventoryRow> rows) {
        model.setRowCount(0);
        for (ApiClient.InventoryRow r : rows) {
            model.addRow(new Object[] {r.bookId(), r.isbn(), r.title(), r.stockQty(), r.safetyStock()});
        }
    }
}