package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

class OrderPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JTextField carrierField = new JTextField("顺丰", 8);
    private final JTextField trackingField = new JTextField(12);

    OrderPanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        model = new DefaultTableModel(
                new Object[] {"orderId", "单号", "顾客", "状态", "付款", "应付"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = StaffUi.bar();
        var refreshBtn = new JButton("刷新待发货");
        refreshBtn.addActionListener(e -> reload());
        var shipBtn = new JButton("整单发货");
        shipBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请选择订单");
                return;
            }
            long orderId = ((Number) model.getValueAt(row, 0)).longValue();
            Async.run(
                    () -> api.shipOrder(orderId, carrierField.getText(), trackingField.getText()),
                    r -> {
                        StaffClientApp.showInfo("发货成功 shipmentId=" + r.shipmentId());
                        reload();
                    });
        });
        var cancelBtn = new JButton("取消订单");
        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请选择订单");
                return;
            }
            long orderId = ((Number) model.getValueAt(row, 0)).longValue();
            int choice = JOptionPane.showConfirmDialog(
                    this, "确认取消订单 " + orderId + "？", "取消订单",
                    JOptionPane.OK_CANCEL_OPTION);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            Async.run(
                    () -> {
                        api.cancelOrder(orderId);
                        return api.listOrders("CREATED", null);
                    },
                    this::fill);
        });
        top.add(refreshBtn);
        top.add(carrierField);
        top.add(trackingField);
        top.add(shipBtn);
        top.add(cancelBtn);
        add(top, BorderLayout.NORTH);
        add(StaffUi.wrap(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        Async.run(() -> api.listOrders("CREATED", null), this::fill);
    }

    private void fill(List<ApiClient.OrderRow> rows) {
        model.setRowCount(0);
        for (ApiClient.OrderRow r : rows) {
            model.addRow(new Object[] {
                r.orderId(), r.orderNo(), r.customerName(), r.status(), r.paymentStatus(), r.payableAmount()
            });
        }
    }
}