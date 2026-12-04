package com.example.staff.ui;

import com.example.staff.api.ApiClient;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {

    public MainFrame(ApiClient api, ApiClient.StaffUser user) {
        super("网上书店 · 店员端（供应链）");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);

        var header = new JLabel("当前用户：" + user.name() + "（" + user.role() + "）");
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));

        var tabs = new JTabbedPane();
        tabs.addTab("图书查询", new BookPanel(api));
        tabs.addTab("库存", new InventoryPanel(api));
        tabs.addTab("缺书登记", new ShortagePanel(api));
        tabs.addTab("采购到货", new PurchasePanel(api));
        tabs.addTab("供应商", new SupplierPanel(api));
        tabs.addTab("客户充值", new CustomerPanel(api));
        tabs.addTab("订单发货", new OrderPanel(api));

        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
    }
}