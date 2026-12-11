package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.math.BigDecimal;
import java.util.List;

class CustomerPanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel model;
    private final JComboBox<ApiClient.CreditLevelRow> creditLevelBox = new JComboBox<>();

    CustomerPanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        model = new DefaultTableModel(new Object[] {"customerId", "登录ID", "姓名", "余额", "信用等级"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var table = new JTable(model);
        creditLevelBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ApiClient.CreditLevelRow level) {
                    setText(level.levelId() + " - " + level.levelName()
                            + "（折扣 " + level.discountRate() + "）");
                }
                return this;
            }
        });

        var top = StaffUi.bar();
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
        var creditBtn = new JButton("调整信用等级");
        creditBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                StaffClientApp.showError("请选择客户");
                return;
            }
            if (creditLevelBox.getSelectedItem() == null) {
                StaffClientApp.showError("请先加载信用等级");
                return;
            }
            long customerId = ((Number) model.getValueAt(row, 0)).longValue();
            ApiClient.CreditLevelRow level =
                    (ApiClient.CreditLevelRow) creditLevelBox.getSelectedItem();
            Async.run(
                    () -> {
                        api.changeCustomerCreditLevel(customerId, level.levelId());
                        return api.listCustomers();
                    },
                    rows -> {
                        fill(rows);
                        StaffClientApp.showInfo("信用等级已调整为 " + level.levelName());
                    });
        });
        var refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> reload());
        top.add(refreshBtn);
        top.add(rechargeSpinner);
        top.add(rechargeBtn);
        top.add(new JLabel("信用等级"));
        top.add(creditLevelBox);
        top.add(creditBtn);
        add(top, BorderLayout.NORTH);
        add(StaffUi.wrap(table), BorderLayout.CENTER);
        loadCreditLevels();
        reload();
    }

    private void loadCreditLevels() {
        Async.run(api::listCreditLevels, levels -> {
            creditLevelBox.removeAllItems();
            for (ApiClient.CreditLevelRow level : levels) {
                creditLevelBox.addItem(level);
            }
        });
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