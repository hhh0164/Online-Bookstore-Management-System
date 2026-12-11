package com.example.staff.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

public final class StaffUi {

    static final Color INK = new Color(0x1F3A34);
    static final Color ACCENT = new Color(0x2F6F5E);
    static final Color PAPER = new Color(0xF6F3EE);
    static final Color CARD = Color.WHITE;
    static final Color LINE = new Color(0xE4DDD4);
    static final Color MUTED = new Color(0x5E6A66);

    private StaffUi() {
    }

    public static void install() {
        UIManager.put("defaultFont", new Font("Microsoft YaHei UI", Font.PLAIN, 14));
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.hoverBackground", new Color(0x3B8270));
        UIManager.put("Button.pressedBackground", new Color(0x24584A));
        UIManager.put("Button.focusedBackground", ACCENT);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", new Color(0xDCEAE4));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("Table.alternateRowColor", new Color(0xF8F6F2));
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("TableHeader.background", new Color(0xE7F0EC));
        UIManager.put("TableHeader.foreground", INK);
        UIManager.put("TabbedPane.selectedBackground", CARD);
        UIManager.put("TabbedPane.hoverColor", new Color(0xE7F0EC));
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.focusColor", ACCENT);
        UIManager.put("OptionPane.okButtonText", "确定");
        UIManager.put("OptionPane.cancelButtonText", "取消");
    }

    static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFont(table.getFont().deriveFont(14f));
        JTableHeader header = table.getTableHeader();
        header.setFont(header.getFont().deriveFont(Font.BOLD, 13f));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new java.awt.Dimension(0, 36));
        if (table.getParent() instanceof JScrollPane pane) {
            pane.setBorder(BorderFactory.createLineBorder(LINE));
            pane.getViewport().setBackground(CARD);
        }
    }

    static JScrollPane wrap(JTable table) {
        styleTable(table);
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(CARD);
        return pane;
    }

    static JPanel bar(JComponent... items) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setOpaque(false);
        for (JComponent item : items) {
            bar.add(item);
        }
        return bar;
    }

    static void page(JPanel panel) {
        panel.setBackground(PAPER);
        panel.setBorder(new EmptyBorder(8, 12, 12, 12));
    }

    static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    static void title(JLabel label) {
        label.putClientProperty(FlatClientProperties.STYLE, "font: bold +6");
        label.setForeground(INK);
    }
}