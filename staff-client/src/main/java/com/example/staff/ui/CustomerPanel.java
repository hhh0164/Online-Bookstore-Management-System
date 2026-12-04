package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.List;

class CustomerPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;

    CustomerPanel(ApiClient api) {
        super(new BorderLayout(8, 8));
        this.api = api;
        model = new DefaultTableModel(new Object[] {"customerId", "登录ID", "姓名", "余额", "信用等级"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        var top = new JPanel();
        var rechargeSpinner = new JSpinner(new SpinnerNumberModel(100.0, 1.0, 100000.0, 50.0));
        var rechargeBtn = new JButton("为选中客户充值");
        rechargeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请选择客户");
                return;
            }
            long customerId = ((Number) model.getValueAt(row, 0)).longValue();
            BigDecimal amount = BigDecimal.valueOf((Double) rechargeSpinner.getValue());
            Async.run(
                    () -> api.rechargeCustomer(customerId, amount),
                    r -> StaffClientApp.showInfo("充值成功，余额 " + r.balance()));
        });
        var refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> reload());
        top.add(refreshBtn);
        top.add(rechargeSpinner);
        top.add(rechargeBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        Async.run(() -> api.listCustomers(), this::fill);
    }

    private void fill(List<ApiClient.CustomerRow> rows) {
        model.setRowCount(0);
        for (ApiClient.CustomerRow r : rows) {
            model.addRow(new Object[] {r.customerId(), r.loginId(), r.name(), r.balance(), r.creditLevelName()});
        }
    }
}