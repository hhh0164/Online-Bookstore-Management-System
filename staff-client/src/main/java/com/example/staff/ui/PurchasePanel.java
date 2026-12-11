package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

class PurchasePanel extends JPanel {

    private final ApiClient api;
    private final DefaultTableModel headerModel;
    private final DefaultTableModel itemModel;
    private long selectedPoId = -1;

    PurchasePanel(ApiClient api) {
        super(new BorderLayout(0, 0));
        StaffUi.page(this);
        this.api = api;
        headerModel = new DefaultTableModel(new Object[] {"poId", "单号", "供应商", "状态", "金额"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemModel = new DefaultTableModel(new Object[] {"poItemId", "bookId", "ISBN", "书名", "订购", "已收", "单价"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        var headerTable = new JTable(headerModel);
        var itemTable = new JTable(itemModel);
        headerTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = headerTable.getSelectedRow();
            if (row >= 0) {
                selectedPoId = ((Number) headerModel.getValueAt(row, 0)).longValue();
                loadDetail(selectedPoId);
            }
        });

        var top = StaffUi.bar();
        var refreshBtn = new JButton("刷新采购单");
        refreshBtn.addActionListener(e -> reloadHeaders());
        var receiveBtn = new JButton("整单到货（未收部分一次收完）");
        receiveBtn.addActionListener(e -> receiveAll());
        top.add(refreshBtn);
        top.add(receiveBtn);
        add(top, BorderLayout.NORTH);

        var split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, StaffUi.wrap(headerTable), StaffUi.wrap(itemTable));
        split.setResizeWeight(0.4);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        reloadHeaders();
    }

    private void reloadHeaders() {
        Async.run(
                () -> api.listPurchaseOrders(),
                list -> {
                    headerModel.setRowCount(0);
                    for (ApiClient.PoRow r : list) {
                        headerModel.addRow(new Object[] {
                            r.poId(), r.poNo(), r.supplierName(), r.status(), r.totalAmount()
                        });
                    }
                    itemModel.setRowCount(0);
                    selectedPoId = -1;
                });
    }

    private void loadDetail(long poId) {
        Async.run(() -> api.getPurchaseOrderDetail(poId), this::fillItems);
    }

    private void fillItems(JsonNode detail) {
        itemModel.setRowCount(0);
        for (JsonNode n : detail.get("items")) {
            itemModel.addRow(new Object[] {
                n.get("poItemId").asLong(),
                n.get("bookId").asLong(),
                n.get("isbn").asText(),
                n.get("title").asText(),
                n.get("quantity").asInt(),
                n.get("receivedQty").asInt(),
                n.get("unitPrice").decimalValue()
            });
        }
    }

    private void receiveAll() {
        if (selectedPoId < 0) {
            StaffClientApp.showError("请先选择采购单");
            return;
        }
        List<ApiClient.ReceiveLine> lines = new ArrayList<>();
        for (int i = 0; i < itemModel.getRowCount(); i++) {
            long poItemId = ((Number) itemModel.getValueAt(i, 0)).longValue();
            int orderQty = ((Number) itemModel.getValueAt(i, 4)).intValue();
            int received = ((Number) itemModel.getValueAt(i, 5)).intValue();
            int remain = orderQty - received;
            if (remain > 0) {
                lines.add(new ApiClient.ReceiveLine(poItemId, remain));
            }
        }
        if (lines.isEmpty()) {
            StaffClientApp.showError("没有待收货数量");
            return;
        }
        long poId = selectedPoId;
        Async.run(
                () -> api.receivePurchase(poId, lines),
                result -> {
                    StaffClientApp.showInfo("到货单 " + result.receiptNo() + "，状态 " + result.poStatus());
                    reloadHeaders();
                    loadDetail(poId);
                });
    }
}