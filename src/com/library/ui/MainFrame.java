package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class MainFrame extends JFrame {
    private final Library library = new Library();
    private final JTextField searchField = new JTextField(22);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Title", "Author", "Year", "Genre", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MainFrame() {
        super("Personal Library Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        searchPanel.add(new JLabel("Title or author:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        add(searchPanel, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        refreshTable();
        setSize(800, 450);
        setLocationRelativeTo(null);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        for (LibraryItem item : library.search(searchField.getText())) {
            String author = "";
            String genre = "Magazine";

            if (item instanceof Book book) {
                author = book.getAuthor();
                genre = book.getGenre();
            }

            tableModel.addRow(new Object[]{
                    item.getTitle(), author, item.getYear(), genre,
                    item.isBorrowed() ? "Borrowed" : "Available"
            });
        }
    }
}