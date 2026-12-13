package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class MainFrame extends JFrame {
    private final Library library = new Library();
    private final JTextField searchField = new JTextField(22);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Title", "Author", "Year", "Genre", "Status", "Item"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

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

        // Keep the item in the model so a filtered row still points to the right item.
        table.removeColumn(table.getColumn("Item"));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBookButton = new JButton("Add book");
        JButton addMagazineButton = new JButton("Add magazine");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        JButton detailsButton = new JButton("Details");

        buttons.add(addBookButton);
        buttons.add(addMagazineButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(borrowButton);
        buttons.add(returnButton);
        buttons.add(detailsButton);
        add(buttons, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        addBookButton.addActionListener(e -> showItemForm(null, false));
        addMagazineButton.addActionListener(e -> showItemForm(null, true));

        editButton.addActionListener(e -> {
            LibraryItem item = getSelectedItem();
            if (item != null) {
                showItemForm(item, item instanceof Magazine);
            }
        });

        deleteButton.addActionListener(e -> deleteSelectedItem());
        borrowButton.addActionListener(e -> borrowSelectedItem());
        returnButton.addActionListener(e -> returnSelectedItem());
        detailsButton.addActionListener(e -> showDetails());

        refreshTable();
        setSize(800, 450);
        setLocationRelativeTo(null);
    }

    private LibraryItem getSelectedItem() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Click a row in the table first.");
            return null;
        }

        int modelRow = table.convertRowIndexToModel(row);
        return (LibraryItem) tableModel.getValueAt(modelRow, 5);
    }

    private void showItemForm(LibraryItem item, boolean isMagazine) {
        boolean adding = item == null;
        String heading = "Edit item";
        if (adding) {
            heading = isMagazine ? "Add magazine" : "Add book";
        }

        JTextField title = new JTextField(20);
        JTextField author = new JTextField(20);
        JTextField year = new JTextField(8);
        JTextField issue = new JTextField(8);
        JComboBox<String> genre = new JComboBox<>(new String[]{
                "Fiction", "Nonfiction", "Fantasy", "Mystery", "Biography", "Other"
        });

        if (!adding) {
            title.setText(item.getTitle());
            year.setText(String.valueOf(item.getYear()));

            if (item instanceof Book book) {
                author.setText(book.getAuthor());
                genre.setSelectedItem(book.getGenre());
            } else if (item instanceof Magazine magazine) {
                issue.setText(String.valueOf(magazine.getIssueNumber()));
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Title"));
        form.add(title);

        if (!isMagazine) {
            form.add(new JLabel("Author"));
            form.add(author);
        }

        form.add(new JLabel("Year"));
        form.add(year);

        if (isMagazine) {
            form.add(new JLabel("Issue number"));
            form.add(issue);
        } else {
            form.add(new JLabel("Genre"));
            form.add(genre);
        }

        while (JOptionPane.showConfirmDialog(this, form, heading,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                == JOptionPane.OK_OPTION) {
            try {
                int publicationYear = readNumber(year, "Year");

                if (isMagazine) {
                    int issueNumber = readNumber(issue, "Issue number");

                    if (adding) {
                        library.addMagazine(title.getText(), publicationYear, issueNumber);
                    } else {
                        Magazine edited = new Magazine(item.getId(), title.getText(),
                                publicationYear, issueNumber);
                        library.update(item.getId(), edited);
                    }
                } else {
                    String selectedGenre = (String) genre.getSelectedItem();

                    if (adding) {
                        library.addBook(title.getText(), publicationYear,
                                author.getText(), selectedGenre);
                    } else {
                        Book edited = new Book(item.getId(), title.getText(),
                                publicationYear, author.getText(), selectedGenre);
                        library.update(item.getId(), edited);
                    }
                }

                if (adding) {
                    searchField.setText("");
                }
                refreshTable();
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Check item details", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int readNumber(JTextField field, String label) {
        try {
            return Integer.parseInt(field.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    private void deleteSelectedItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete \"" + item.getTitle() + "\" from your library?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            library.remove(item.getId());
            refreshTable();
        }
    }

    private void borrowSelectedItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }

        if (item.isBorrowed()) {
            JOptionPane.showMessageDialog(this,
                    "This item is already borrowed by " + item.getBorrowerName() + ".");
            return;
        }

        String name = JOptionPane.showInputDialog(this,
                "Who is borrowing \"" + item.getTitle() + "\"?");
        if (name == null) {
            return;
        }

        try {
            library.borrow(item.getId(), name);
            refreshTable();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cannot borrow item", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnSelectedItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }

        try {
            library.returnItem(item.getId());
            refreshTable();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cannot return item", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }

        String status = item.isBorrowed()
                ? "Borrowed by " + item.getBorrowerName()
                : "Available";

        JOptionPane.showMessageDialog(this,
                item.getDetails() + "\nStatus: " + status,
                "Item details", JOptionPane.INFORMATION_MESSAGE);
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
                    item.isBorrowed() ? "Borrowed" : "Available", item
            });
        }
    }
}