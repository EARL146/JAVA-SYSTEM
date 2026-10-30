package com.streetfood.ui;

import com.streetfood.dao.AuditDao;
import com.streetfood.dao.CatalogDao;
import com.streetfood.dao.OrderDao;
import com.streetfood.dao.SalesReportDao;
import com.streetfood.dao.StudentDao;
import com.streetfood.model.*;
import com.streetfood.service.CartService;
import com.streetfood.service.OrderService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StudentPanel extends JPanel {

    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final CatalogDao catalogDao = new CatalogDao();
    private final OrderDao orderDao = new OrderDao();
    private final SalesReportDao salesReportDao = new SalesReportDao();
    private final AuditDao auditDao = new AuditDao();
    private final StudentDao studentDao = new StudentDao();

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);

    // Navigation Buttons
    private JButton navMenuBtn;
    private JButton navCartBtn;
    private JButton navOrdersBtn;
    private JButton navReportBtn;
    private JButton navUpdatesBtn;

    // Student identity
    private Student activeStudent = null;
    private final JComboBox<Student> studentSelector = new JComboBox<>();
    private final JLabel activeStudentBadge = new JLabel();
    private final JTextField studentIdField = new JTextField(10);
    private final JTextField studentNameField = new JTextField(14);
    private boolean isUpdatingStudentSelector = false;

    // Catalog state
    private final JPanel foodGrid = new JPanel();
    private final JTextField searchField = Theme.createTextField("Search menu items (e.g. BBQ, Fries, Juice)...");
    private Long selectedCategoryId = null;
    private final JPanel categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

    // Cart state
    private final DefaultTableModel cartTableModel = new DefaultTableModel(
            new String[]{"Item Name", "Price", "Qty", "Subtotal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartTableModel);
    private JLabel summarySubtotalLabel;
    private JLabel summaryTotalLabel;
    private JPanel stickyCartBar;
    private JLabel stickyCartText;

    // Orders state
    private final DefaultTableModel ordersTableModel = new DefaultTableModel(
            new String[]{"Order #", "Date & Time", "Student Account", "Items Ordered", "Total Amount", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersTableModel);
    private List<Order> currentOrdersList = new ArrayList<>();
    private final JTextField filterIdInput = new JTextField(14);

    // Sales Reports state
    private final DefaultTableModel salesReportTableModel = new DefaultTableModel(
            new String[]{"Report #", "Date & Time", "Title", "Items Sold", "Sales (₱)", "Status", "Admin Response"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable salesReportTable = new JTable(salesReportTableModel);
    private List<SalesReport> currentReportsList = new ArrayList<>();

    // Store Updates state
    private final DefaultTableModel updatesTableModel = new DefaultTableModel(
            new String[]{"Date & Time", "Action", "Item Name", "Changes Made By Admin"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable updatesTable = new JTable(updatesTableModel);

    public StudentPanel(Runnable onHome) {
        setLayout(new BorderLayout());
        setBackground(Theme.SLATE_50);

        // Top Container: Brand/Tabs + Student Identity Bar
        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.add(createTopBar(onHome));
        northContainer.add(createStudentIdentityBar());
        add(northContainer, BorderLayout.NORTH);

        // Content Area (Cards)
        contentPanel.add(createCatalogView(), "CATALOG");
        contentPanel.add(createCartView(), "CART");
        contentPanel.add(createOrdersView(), "ORDERS");
        contentPanel.add(createSalesReportView(), "SALES_REPORT");
        contentPanel.add(createStoreUpdatesView(), "UPDATES");

        add(contentPanel, BorderLayout.CENTER);

        // Sticky Bottom Cart Bar
        add(createStickyCartBar(), BorderLayout.SOUTH);

        // Initial Load
        loadStudentsList(null);
        loadCategories();
        refreshMenuCatalog();
        updateCartBadge();
    }

    private JPanel createTopBar(Runnable onHome) {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Theme.NAVY_900);
        bar.setBorder(new EmptyBorder(12, 24, 12, 24));

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel("🍢");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel title = new JLabel("STREETFOOD");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        brand.add(logo);
        brand.add(title);
        bar.add(brand, BorderLayout.WEST);

        // Navigation Tabs
        JPanel navTabs = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        navTabs.setOpaque(false);

        navMenuBtn = createNavButton("🍔 Food Menu", true);
        navCartBtn = createNavButton("🛒 Cart (0)", false);
        navOrdersBtn = createNavButton("📋 My Orders", false);
        navReportBtn = createNavButton("📊 Sales Report", false);
        navUpdatesBtn = createNavButton("📢 Store Updates", false);

        navMenuBtn.addActionListener(e -> switchView("CATALOG"));
        navCartBtn.addActionListener(e -> switchView("CART"));
        navOrdersBtn.addActionListener(e -> switchView("ORDERS"));
        navReportBtn.addActionListener(e -> switchView("SALES_REPORT"));
        navUpdatesBtn.addActionListener(e -> switchView("UPDATES"));

        navTabs.add(navMenuBtn);
        navTabs.add(navCartBtn);
        navTabs.add(navOrdersBtn);
        navTabs.add(navReportBtn);
        navTabs.add(navUpdatesBtn);
        bar.add(navTabs, BorderLayout.CENTER);

        // Right side: Exit Button
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JButton homeBtn = Theme.createOutlineButton("Exit to Home");
        homeBtn.addActionListener(e -> onHome.run());
        rightActions.add(homeBtn);

        bar.add(rightActions, BorderLayout.EAST);
        return bar;
    }

    private JPanel createStudentIdentityBar() {
        JPanel bar = new JPanel(new BorderLayout(14, 0));
        bar.setBackground(Theme.NAVY_800);
        bar.setBorder(new EmptyBorder(8, 24, 8, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel prompt = new JLabel("👤 Student Account:");
        prompt.setFont(Theme.FONT_BODY_BOLD);
        prompt.setForeground(Color.WHITE);

        studentSelector.setFont(Theme.FONT_BODY);
        studentSelector.setPreferredSize(new Dimension(280, 32));
        studentSelector.putClientProperty("FlatLaf.style", "arc: 6");
        studentSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student s) {
                    setText(s.fullName() + " (" + s.studentIdentifier() + ")");
                } else if (value == null) {
                    setText("— Select Student Account —");
                }
                return this;
            }
        });

        studentSelector.addActionListener(e -> {
            if (isUpdatingStudentSelector) return;
            Student selected = (Student) studentSelector.getSelectedItem();
            if (selected != null && (activeStudent == null || !selected.studentIdentifier().equals(activeStudent.studentIdentifier()))) {
                setActiveStudent(selected);
            }
        });

        JButton addBtn = Theme.createPrimaryButton("➕ Add / Register Student");
        addBtn.setFont(Theme.FONT_SMALL_BOLD);
        addBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        addBtn.addActionListener(e -> openStudentRegistrationDialog(null));

        JButton editBtn = Theme.createSecondaryButton("✏️ Edit Profile");
        editBtn.setFont(Theme.FONT_SMALL_BOLD);
        editBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        editBtn.setToolTipText("Change or edit active student ID, Name, Course, or Contact");
        editBtn.addActionListener(e -> {
            if (activeStudent != null) {
                openStudentRegistrationDialog(activeStudent);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a student account first.", "No Student Selected", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        left.add(prompt);
        left.add(studentSelector);
        left.add(addBtn);
        left.add(editBtn);
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        activeStudentBadge.setFont(Theme.FONT_BODY_BOLD);
        activeStudentBadge.setForeground(new Color(224, 231, 255));
        right.add(activeStudentBadge);

        // NOTE: "Database Auto-Save: Active" text is completely removed per user's request.

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void loadStudentsList(String selectIdentifier) {
        isUpdatingStudentSelector = true;
        studentSelector.removeAllItems();
        List<Student> students = studentDao.getAllStudents();
        Student toSelect = null;

        for (Student s : students) {
            studentSelector.addItem(s);
            if (selectIdentifier != null && s.studentIdentifier().equalsIgnoreCase(selectIdentifier.trim())) {
                toSelect = s;
            }
        }

        isUpdatingStudentSelector = false;

        if (toSelect != null) {
            studentSelector.setSelectedItem(toSelect);
            setActiveStudent(toSelect);
        } else if (!students.isEmpty()) {
            studentSelector.setSelectedIndex(0);
            setActiveStudent(students.get(0));
        } else {
            Student def = studentDao.registerOrUpdate("2024-00101", "Earlnis Willan A. Pajo", "BSIT 4-A", "09123456789");
            isUpdatingStudentSelector = true;
            studentSelector.addItem(def);
            studentSelector.setSelectedItem(def);
            isUpdatingStudentSelector = false;
            setActiveStudent(def);
        }
    }

    private void setActiveStudent(Student student) {
        if (student == null) return;
        this.activeStudent = student;
        activeStudentBadge.setText("👤 Active Profile: " + student.fullName() + " (" + student.studentIdentifier() + ")");
        studentIdField.setText(student.studentIdentifier());
        studentNameField.setText(student.fullName());
        filterIdInput.setText(student.studentIdentifier());

        // Update CartService to load persistent tray from database
        cartService.setStudent(student.studentIdentifier(), student.fullName());
        refreshCartTable();
        updateCartBadge();
        updateStickyCartBar();
    }

    private void openStudentRegistrationDialog(Student toEdit) {
        boolean isEdit = (toEdit != null);
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog((Frame) (parentWindow instanceof Frame ? parentWindow : null),
                isEdit ? "Edit Student Profile" : "Register Student Account", true);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 8));
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        form.setBackground(Color.WHITE);

        JLabel header = new JLabel(isEdit ? "Update Student Information" : "Register Student Account");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.NAVY_900);
        form.add(header);

        JLabel sub = new JLabel(isEdit ? "Modify your registered account details" : "Enter student ID and full name to create an account in the database");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.NAVY_700);
        form.add(sub);
        form.add(Box.createVerticalStrut(4));

        JTextField idInput = new JTextField(isEdit ? toEdit.studentIdentifier() : "");
        idInput.setFont(Theme.FONT_BODY);
        idInput.putClientProperty("FlatLaf.style", "arc: 6");

        JTextField nameInput = new JTextField(isEdit ? toEdit.fullName() : "");
        nameInput.setFont(Theme.FONT_BODY);
        nameInput.putClientProperty("FlatLaf.style", "arc: 6");

        JTextField courseInput = new JTextField(isEdit ? toEdit.courseYear() : "");
        courseInput.setFont(Theme.FONT_BODY);
        courseInput.putClientProperty("FlatLaf.style", "arc: 6");

        JTextField contactInput = new JTextField(isEdit ? toEdit.contactNumber() : "");
        contactInput.setFont(Theme.FONT_BODY);
        contactInput.putClientProperty("FlatLaf.style", "arc: 6");

        JLabel lblId = new JLabel("Student ID Number * (e.g. 2024-00123)");
        lblId.setFont(Theme.FONT_BODY_BOLD);
        form.add(lblId);
        form.add(idInput);

        JLabel lblName = new JLabel("Student Full Name * (e.g. Earlnis Willan A. Pajo)");
        lblName.setFont(Theme.FONT_BODY_BOLD);
        form.add(lblName);
        form.add(nameInput);

        JLabel lblCourse = new JLabel("Course & Year / Section (Optional, e.g. BSIT 3-A)");
        lblCourse.setFont(Theme.FONT_BODY_BOLD);
        form.add(lblCourse);
        form.add(courseInput);

        JLabel lblContact = new JLabel("Contact / Mobile Number (Optional)");
        lblContact.setFont(Theme.FONT_BODY_BOLD);
        form.add(lblContact);
        form.add(contactInput);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        actions.setBackground(Theme.SLATE_50);
        actions.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, false), new EmptyBorder(10, 16, 10, 16)));

        JButton cancelBtn = Theme.createOutlineButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = Theme.createPrimaryButton(isEdit ? "💾 Update & Save Profile" : "💾 Save & Register Student");
        saveBtn.addActionListener(e -> {
            String sid = idInput.getText().trim();
            String sname = nameInput.getText().trim();
            String scourse = courseInput.getText().trim();
            String scontact = contactInput.getText().trim();

            if (sid.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter your Student ID Number.", "Missing Field", JOptionPane.WARNING_MESSAGE);
                idInput.requestFocusInWindow();
                return;
            }
            if (sname.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter your Full Name.", "Missing Field", JOptionPane.WARNING_MESSAGE);
                nameInput.requestFocusInWindow();
                return;
            }

            try {
                Student saved;
                if (isEdit) {
                    studentDao.update(toEdit.id(), toEdit.studentIdentifier(), sid, sname, scourse, scontact);
                    saved = studentDao.findById(toEdit.id());
                    auditDao.logAction("STUDENT_UPDATED", sname, "Student updated their profile: " + sname + " (ID: " + sid + ")");
                } else {
                    saved = studentDao.registerOrUpdate(sid, sname, scourse, scontact);
                    auditDao.logAction("STUDENT_ADDED", sname, "New student registered: " + sname + " (ID: " + sid + ")");
                }

                loadStudentsList(saved.studentIdentifier());
                setActiveStudent(saved);
                dialog.dispose();

                JOptionPane.showMessageDialog(this,
                        (isEdit ? "Student profile updated successfully in database!\n\n" : "Student account registered successfully in database!\n\n") +
                        "Name: " + saved.fullName() + "\n" +
                        "Student ID: " + saved.studentIdentifier() + "\n" +
                        "Course: " + (saved.courseYear().isEmpty() ? "N/A" : saved.courseYear()) + "\n" +
                        "Contact: " + (saved.contactNumber().isEmpty() ? "N/A" : saved.contactNumber()),
                        isEdit ? "Profile Updated & Saved" : "Registration Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        actions.add(cancelBtn);
        actions.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setSize(480, Math.max(dialog.getHeight(), 460));
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    private JButton createNavButton(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BODY_BOLD);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.putClientProperty("FlatLaf.style", "arc: 8");

        if (active) {
            b.setBackground(Theme.ORANGE_PRIMARY);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(Theme.NAVY_800);
            b.setForeground(new Color(203, 213, 225));
        }
        return b;
    }

    private void switchView(String view) {
        contentLayout.show(contentPanel, view);

        navMenuBtn.setBackground("CATALOG".equals(view) ? Theme.ORANGE_PRIMARY : Theme.NAVY_800);
        navMenuBtn.setForeground("CATALOG".equals(view) ? Color.WHITE : new Color(203, 213, 225));

        navCartBtn.setBackground("CART".equals(view) ? Theme.ORANGE_PRIMARY : Theme.NAVY_800);
        navCartBtn.setForeground("CART".equals(view) ? Color.WHITE : new Color(203, 213, 225));

        navOrdersBtn.setBackground("ORDERS".equals(view) ? Theme.ORANGE_PRIMARY : Theme.NAVY_800);
        navOrdersBtn.setForeground("ORDERS".equals(view) ? Color.WHITE : new Color(203, 213, 225));

        navReportBtn.setBackground("SALES_REPORT".equals(view) ? Theme.ORANGE_PRIMARY : Theme.NAVY_800);
        navReportBtn.setForeground("SALES_REPORT".equals(view) ? Color.WHITE : new Color(203, 213, 225));

        navUpdatesBtn.setBackground("UPDATES".equals(view) ? Theme.ORANGE_PRIMARY : Theme.NAVY_800);
        navUpdatesBtn.setForeground("UPDATES".equals(view) ? Color.WHITE : new Color(203, 213, 225));

        if ("CART".equals(view)) {
            refreshCartTable();
            stickyCartBar.setVisible(false);
        } else if ("CATALOG".equals(view)) {
            refreshMenuCatalog();
            updateStickyCartBar();
        } else if ("ORDERS".equals(view)) {
            stickyCartBar.setVisible(false);
            if (activeStudent != null && filterIdInput.getText().trim().isEmpty()) {
                filterIdInput.setText(activeStudent.studentIdentifier());
            }
            loadStudentOrders();
        } else if ("SALES_REPORT".equals(view)) {
            stickyCartBar.setVisible(false);
            loadStudentSalesReports();
        } else if ("UPDATES".equals(view)) {
            stickyCartBar.setVisible(false);
            loadStoreUpdates();
        }
    }

    // ==========================================
    // CATALOG VIEW
    // ==========================================
    private JPanel createCatalogView() {
        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(16, 24, 16, 24));

        // Filter Header
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setOpaque(false);

        // Search Bar row
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);

        searchField.setFont(Theme.FONT_BODY);
        searchField.setPreferredSize(new Dimension(320, 38));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshMenuCatalog(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshMenuCatalog(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshMenuCatalog(); }
        });

        JButton clearSearch = Theme.createOutlineButton("Clear");
        clearSearch.addActionListener(e -> searchField.setText(""));

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(clearSearch, BorderLayout.EAST);
        filterPanel.add(searchRow);
        filterPanel.add(Box.createVerticalStrut(10));

        // Category pills bar
        categoryBar.setOpaque(false);
        filterPanel.add(categoryBar);

        view.add(filterPanel, BorderLayout.NORTH);

        // Food Grid
        foodGrid.setOpaque(false);
        foodGrid.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 16));

        JScrollPane scrollPane = new JScrollPane(foodGrid);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        view.add(scrollPane, BorderLayout.CENTER);
        return view;
    }

    private void loadCategories() {
        categoryBar.removeAll();

        JButton allBtn = createCategoryPill("All Items", null == selectedCategoryId);
        allBtn.addActionListener(e -> {
            selectedCategoryId = null;
            loadCategories();
            refreshMenuCatalog();
        });
        categoryBar.add(allBtn);

        try {
            List<Category> categories = catalogDao.categories(true);
            for (Category cat : categories) {
                boolean isSelected = selectedCategoryId != null && selectedCategoryId == cat.id();
                JButton catBtn = createCategoryPill(cat.name(), isSelected);
                catBtn.addActionListener(e -> {
                    selectedCategoryId = cat.id();
                    loadCategories();
                    refreshMenuCatalog();
                });
                categoryBar.add(catBtn);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load categories: " + ex.getMessage());
        }

        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private JButton createCategoryPill(String name, boolean active) {
        JButton b = new JButton(name);
        b.setFont(Theme.FONT_BODY_BOLD);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        b.putClientProperty("FlatLaf.style", "arc: 16");

        if (active) {
            b.setBackground(Theme.ORANGE_PRIMARY);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(Theme.NAVY_800);
            b.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(5, 13, 5, 13)));
        }
        return b;
    }

    private void refreshMenuCatalog() {
        foodGrid.removeAll();
        try {
            String term = searchField.getText().trim();
            List<Product> products = catalogDao.products(term, selectedCategoryId, true);

            if (products.isEmpty()) {
                JPanel empty = new JPanel(new GridBagLayout());
                empty.setOpaque(false);
                empty.setPreferredSize(new Dimension(800, 260));
                JLabel msg = new JLabel("No street food items match your criteria.");
                msg.setFont(Theme.FONT_SUBTITLE);
                msg.setForeground(Theme.NAVY_700);
                empty.add(msg);
                foodGrid.add(empty);
            } else {
                for (Product p : products) {
                    FoodCard card = new FoodCard(p, this::handleAddToCart);
                    foodGrid.add(card);
                }
            }
        } catch (Exception ex) {
            JLabel err = new JLabel("Failed to load products: " + ex.getMessage());
            err.setForeground(Theme.RED_TEXT);
            foodGrid.add(err);
        }
        foodGrid.revalidate();
        foodGrid.repaint();
    }

    private void handleAddToCart(Product product) {
        if (activeStudent == null || activeStudent.studentIdentifier().equalsIgnoreCase("GUEST")) {
            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "To save your tray in the database, please register or select your Student Account.\nWould you like to register or select a student account now?",
                    "Student Account Required",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (opt == JOptionPane.YES_OPTION) {
                openStudentRegistrationDialog(null);
            }
            if (activeStudent == null || activeStudent.studentIdentifier().equalsIgnoreCase("GUEST")) {
                return;
            }
        }

        try {
            cartService.add(product);
            updateCartBadge();
            updateStickyCartBar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Add Item", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateCartBadge() {
        int count = cartService.count();
        navCartBtn.setText("🛒 Cart (" + count + ")");
    }

    // ==========================================
    // STICKY BOTTOM CART BAR
    // ==========================================
    private JPanel createStickyCartBar() {
        stickyCartBar = new JPanel(new BorderLayout(16, 0));
        stickyCartBar.setBackground(Theme.NAVY_900);
        stickyCartBar.setBorder(new EmptyBorder(12, 24, 12, 24));
        stickyCartBar.setVisible(false);

        stickyCartText = new JLabel("Your cart is empty");
        stickyCartText.setFont(Theme.FONT_SUBTITLE);
        stickyCartText.setForeground(Color.WHITE);
        stickyCartBar.add(stickyCartText, BorderLayout.WEST);

        JButton viewCartBtn = Theme.createPrimaryButton("Review Cart & Checkout →");
        viewCartBtn.addActionListener(e -> switchView("CART"));
        stickyCartBar.add(viewCartBtn, BorderLayout.EAST);

        return stickyCartBar;
    }

    private void updateStickyCartBar() {
        int count = cartService.count();
        if (count > 0) {
            stickyCartText.setText("🛒 " + count + " items in your tray  •  Total: " + Theme.formatCurrency(cartService.total()));
            stickyCartBar.setVisible(true);
        } else {
            stickyCartBar.setVisible(false);
        }
        stickyCartBar.revalidate();
        stickyCartBar.repaint();
    }

    // ==========================================
    // CART VIEW
    // ==========================================
    private JPanel createCartView() {
        JPanel view = new JPanel(new BorderLayout(24, 0));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Left Panel: Items Table + Action Buttons
        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setOpaque(false);

        JLabel leftTitle = new JLabel("Your Selected Food Items (Recorded in Database)");
        leftTitle.setFont(Theme.FONT_TITLE);
        leftTitle.setForeground(Theme.NAVY_900);
        leftPanel.add(leftTitle, BorderLayout.NORTH);

        Theme.styleTable(cartTable);
        JScrollPane tableScroll = new JScrollPane(cartTable);
        tableScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        leftPanel.add(tableScroll, BorderLayout.CENTER);

        // Cart Actions (Increase, Decrease, Remove, Clear)
        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cartActions.setOpaque(false);

        JButton decBtn = Theme.createOutlineButton("− Decrease Qty");
        JButton incBtn = Theme.createOutlineButton("+ Increase Qty");
        JButton remBtn = Theme.createDangerButton("Remove Item");
        JButton clearBtn = Theme.createOutlineButton("Clear Cart");

        decBtn.addActionListener(e -> adjustSelectedQuantity(-1));
        incBtn.addActionListener(e -> adjustSelectedQuantity(1));
        remBtn.addActionListener(e -> removeSelectedCartItem());
        clearBtn.addActionListener(e -> {
            if (!cartService.isEmpty() && JOptionPane.showConfirmDialog(
                    this, "Clear all items from your cart?", "Confirm Clear",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                cartService.clear();
                refreshCartTable();
                updateCartBadge();
            }
        });

        cartActions.add(decBtn);
        cartActions.add(incBtn);
        cartActions.add(remBtn);
        cartActions.add(clearBtn);
        leftPanel.add(cartActions, BorderLayout.SOUTH);

        // Right Panel: Order Checkout Summary Card
        JPanel rightCard = Theme.createCard();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setPreferredSize(new Dimension(360, 500));

        JLabel summaryTitle = new JLabel("Order Summary");
        summaryTitle.setFont(Theme.FONT_TITLE);
        summaryTitle.setForeground(Theme.NAVY_900);
        summaryTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel summaryDesc = new JLabel("Confirm your student account details");
        summaryDesc.setFont(Theme.FONT_BODY);
        summaryDesc.setForeground(Theme.NAVY_700);
        summaryDesc.setAlignmentX(LEFT_ALIGNMENT);

        rightCard.add(summaryTitle);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(summaryDesc);
        rightCard.add(Box.createVerticalStrut(16));

        // Student Info Inputs
        JLabel nameLbl = new JLabel("Student Full Name *");
        nameLbl.setFont(Theme.FONT_BODY_BOLD);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        studentNameField.setFont(Theme.FONT_BODY);
        studentNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        studentNameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel idLbl = new JLabel("Student ID / Number *");
        idLbl.setFont(Theme.FONT_BODY_BOLD);
        idLbl.setAlignmentX(LEFT_ALIGNMENT);
        studentIdField.setFont(Theme.FONT_BODY);
        studentIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        studentIdField.setAlignmentX(LEFT_ALIGNMENT);

        JPanel accountButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        accountButtons.setOpaque(false);
        accountButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        accountButtons.setAlignmentX(LEFT_ALIGNMENT);

        JButton switchBtn = Theme.createOutlineButton("👤 Switch");
        switchBtn.setToolTipText("Select or register a different student account");
        switchBtn.addActionListener(e -> openStudentRegistrationDialog(null));

        JButton editBtn = Theme.createSecondaryButton("✏️ Edit Profile");
        editBtn.setToolTipText("Change active student name, ID, or course");
        editBtn.addActionListener(e -> {
            if (activeStudent != null) {
                openStudentRegistrationDialog(activeStudent);
            }
        });

        accountButtons.add(switchBtn);
        accountButtons.add(editBtn);

        rightCard.add(nameLbl);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(studentNameField);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(idLbl);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(studentIdField);
        rightCard.add(Box.createVerticalStrut(8));
        rightCard.add(accountButtons);
        rightCard.add(Box.createVerticalStrut(14));

        // Pricing Breakdown
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        rightCard.add(sep);
        rightCard.add(Box.createVerticalStrut(12));

        JPanel rowSubtotal = new JPanel(new BorderLayout());
        rowSubtotal.setOpaque(false);
        JLabel subLbl = new JLabel("Subtotal:");
        subLbl.setFont(Theme.FONT_BODY);
        summarySubtotalLabel = new JLabel("₱0.00");
        summarySubtotalLabel.setFont(Theme.FONT_BODY_BOLD);
        rowSubtotal.add(subLbl, BorderLayout.WEST);
        rowSubtotal.add(summarySubtotalLabel, BorderLayout.EAST);
        rowSubtotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        rightCard.add(rowSubtotal);

        JPanel rowFee = new JPanel(new BorderLayout());
        rowFee.setOpaque(false);
        JLabel feeLbl = new JLabel("Service Charge:");
        feeLbl.setFont(Theme.FONT_BODY);
        JLabel feeVal = new JLabel("₱0.00 (Free)");
        feeVal.setFont(Theme.FONT_BODY);
        feeVal.setForeground(Theme.GREEN_TEXT);
        rowFee.add(feeLbl, BorderLayout.WEST);
        rowFee.add(feeVal, BorderLayout.EAST);
        rowFee.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        rightCard.add(rowFee);
        rightCard.add(Box.createVerticalStrut(8));

        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        JLabel totLbl = new JLabel("Grand Total:");
        totLbl.setFont(Theme.FONT_TITLE);
        summaryTotalLabel = new JLabel("₱0.00");
        summaryTotalLabel.setFont(Theme.FONT_PRICE);
        summaryTotalLabel.setForeground(Theme.ORANGE_PRIMARY);
        rowTotal.add(totLbl, BorderLayout.WEST);
        rowTotal.add(summaryTotalLabel, BorderLayout.EAST);
        rowTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        rightCard.add(rowTotal);
        rightCard.add(Box.createVerticalStrut(18));

        // Checkout Button
        JButton checkoutBtn = Theme.createPrimaryButton("Confirm & Place Order");
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        checkoutBtn.addActionListener(e -> handleCheckout());
        rightCard.add(checkoutBtn);

        view.add(leftPanel, BorderLayout.CENTER);
        view.add(rightCard, BorderLayout.EAST);
        return view;
    }

    private List<CartItem> currentCartList = new ArrayList<>();

    private void refreshCartTable() {
        currentCartList = new ArrayList<>(cartService.items());
        cartTableModel.setRowCount(0);

        for (CartItem item : currentCartList) {
            cartTableModel.addRow(new Object[]{
                    item.product.name(),
                    Theme.formatCurrency(item.product.price()),
                    item.quantity(),
                    Theme.formatCurrency(item.subtotal())
            });
        }

        BigDecimal total = cartService.total();
        if (summarySubtotalLabel != null) {
            summarySubtotalLabel.setText(Theme.formatCurrency(total));
        }
        if (summaryTotalLabel != null) {
            summaryTotalLabel.setText(Theme.formatCurrency(total));
        }
    }

    private void adjustSelectedQuantity(int delta) {
        int row = cartTable.getSelectedRow();
        if (row < 0 || row >= currentCartList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item in the cart table.");
            return;
        }
        CartItem item = currentCartList.get(row);
        int newQty = item.quantity() + delta;
        try {
            cartService.setQuantity(item.product.id(), newQty);
            refreshCartTable();
            updateCartBadge();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Quantity Limit", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0 || row >= currentCartList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.");
            return;
        }
        CartItem item = currentCartList.get(row);
        cartService.remove(item.product.id());
        refreshCartTable();
        updateCartBadge();
    }

    private void handleCheckout() {
        String name = studentNameField.getText().trim();
        String id = studentIdField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Student Full Name.", "Missing Name", JOptionPane.WARNING_MESSAGE);
            studentNameField.requestFocusInWindow();
            return;
        }
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Student ID.", "Missing Student ID", JOptionPane.WARNING_MESSAGE);
            studentIdField.requestFocusInWindow();
            return;
        }
        if (cartService.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty! Add items from the menu first.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Place order for " + Theme.formatCurrency(cartService.total()) + "?\n\nStudent: " + name + " (" + id + ")",
                "Confirm Order Placement",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Ensure student is saved in students table
            studentDao.registerOrUpdate(id, name, activeStudent != null ? activeStudent.courseYear() : "", "");
            long orderId = orderService.checkout(name, id, cartService);
            loadStudentsList(id);
            refreshCartTable();
            updateCartBadge();

            JOptionPane.showMessageDialog(
                    this,
                    "Order #" + orderId + " placed successfully!\n\n" +
                    "All products are permanently saved in the database.\n" +
                    "Please proceed to the counter to pay and pick up your food once ready.",
                    "Order Confirmed & Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Automatically switch to orders tracking view
            switchView("ORDERS");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // ORDERS TRACKING VIEW
    // ==========================================
    private JPanel createOrdersView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Filter Bar
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftFilter.setOpaque(false);
        JLabel idPrompt = new JLabel("Filter by Student ID / Name:");
        idPrompt.setFont(Theme.FONT_BODY_BOLD);

        filterIdInput.setFont(Theme.FONT_BODY);
        filterIdInput.setText(activeStudent != null ? activeStudent.studentIdentifier() : "");

        JButton searchOrdersBtn = Theme.createPrimaryButton("🔍 Lookup Orders");
        searchOrdersBtn.addActionListener(e -> loadStudentOrders());

        JButton myOrdersBtn = Theme.createOutlineButton("My Orders");
        myOrdersBtn.addActionListener(e -> {
            if (activeStudent != null) {
                filterIdInput.setText(activeStudent.studentIdentifier());
            }
            loadStudentOrders();
        });

        JButton showAllBtn = Theme.createOutlineButton("Show All Orders");
        showAllBtn.addActionListener(e -> {
            filterIdInput.setText("");
            loadStudentOrders();
        });

        leftFilter.add(idPrompt);
        leftFilter.add(filterIdInput);
        leftFilter.add(searchOrdersBtn);
        leftFilter.add(myOrdersBtn);
        leftFilter.add(showAllBtn);
        top.add(leftFilter, BorderLayout.WEST);

        JButton viewDetailBtn = Theme.createSecondaryButton("📄 View Order Receipt");
        viewDetailBtn.addActionListener(e -> showSelectedOrderReceipt());
        top.add(viewDetailBtn, BorderLayout.EAST);

        view.add(top, BorderLayout.NORTH);

        // Table
        Theme.styleTable(ordersTable);
        ordersTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        ordersTable.getColumnModel().getColumn(0).setMaxWidth(70);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(110);

        JScrollPane tableScroll = new JScrollPane(ordersTable);
        tableScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(tableScroll, BorderLayout.CENTER);

        return view;
    }

    private void loadStudentOrders() {
        String filter = filterIdInput.getText().trim();
        ordersTableModel.setRowCount(0);

        try {
            currentOrdersList = orderDao.orders(filter.isEmpty() ? null : filter);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (Order o : currentOrdersList) {
                String studentDisplay = (o.studentName() != null && !o.studentName().isBlank())
                        ? o.studentName() + " (" + o.studentIdentifier() + ")"
                        : o.studentIdentifier();

                ordersTableModel.addRow(new Object[]{
                        "#" + o.id(),
                        o.createdAt().format(formatter),
                        studentDisplay,
                        o.itemsSummary() != null && !o.itemsSummary().isBlank() ? o.itemsSummary() : "—",
                        Theme.formatCurrency(o.totalAmount()),
                        o.status().label()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load orders: " + ex.getMessage());
        }
    }

    private void showSelectedOrderReceipt() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= currentOrdersList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order from the list.");
            return;
        }

        Order order = currentOrdersList.get(row);
        List<OrderItem> items = orderDao.items(order.id());

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("           STREETFOOD RECEIPT            \n");
        sb.append("=========================================\n");
        sb.append("Order Number : #").append(order.id()).append("\n");
        sb.append("Customer     : ").append(order.studentName()).append("\n");
        sb.append("Student ID   : ").append(order.studentIdentifier()).append("\n");
        sb.append("Date & Time  : ").append(order.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        sb.append("Status       : ").append(order.status().label()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-22s %-5s %-10s\n", "Item", "Qty", "Subtotal"));
        sb.append("-----------------------------------------\n");

        for (OrderItem it : items) {
            sb.append(String.format("%-22s %-5d %-10s\n",
                    it.productName(),
                    it.quantity(),
                    Theme.formatCurrency(it.subtotal())));
        }

        sb.append("-----------------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT DUE: %s\n", Theme.formatCurrency(order.totalAmount())));
        sb.append("=========================================\n");
        sb.append("   Thank you for ordering with us!\n");
        sb.append("=========================================\n");

        JTextArea area = new JTextArea(sb.toString(), 18, 36);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Official Order Receipt #" + order.id(), JOptionPane.PLAIN_MESSAGE);
    }

    // ==========================================
    // SALES REPORT VIEW
    // ==========================================
    private JPanel createSalesReportView() {
        JPanel view = new JPanel(new BorderLayout(24, 0));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Left Form: Submit New Sales Report
        JPanel leftCard = Theme.createCard();
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setPreferredSize(new Dimension(380, 520));

        JLabel titleLbl = new JLabel("Submit Sales Report");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.NAVY_900);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Report daily booth sales, events, or remittances to Admin");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.NAVY_700);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        leftCard.add(titleLbl);
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(subLbl);
        leftCard.add(Box.createVerticalStrut(18));

        JTextField reportTitleField = Theme.createTextField("e.g. Lunch Hour BBQ Sales, Booth 1");
        reportTitleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        reportTitleField.setAlignmentX(LEFT_ALIGNMENT);

        JTextField itemsSoldField = Theme.createTextField("e.g. Pork BBQ x10, Fries x5, Softdrinks x4");
        itemsSoldField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        itemsSoldField.setAlignmentX(LEFT_ALIGNMENT);

        JTextField totalAmountField = Theme.createTextField("e.g. 350.00");
        totalAmountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        totalAmountField.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> paymentMethodBox = new JComboBox<>(new String[]{"CASH", "GCASH", "COUNTER_REMITTANCE"});
        paymentMethodBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        paymentMethodBox.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea notesArea = new JTextArea(3, 20);
        notesArea.setFont(Theme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        notesScroll.setAlignmentX(LEFT_ALIGNMENT);

        leftCard.add(new JLabel("Report / Event Title *"));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(reportTitleField);
        leftCard.add(Box.createVerticalStrut(10));

        leftCard.add(new JLabel("Items Sold Breakdown *"));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(itemsSoldField);
        leftCard.add(Box.createVerticalStrut(10));

        leftCard.add(new JLabel("Total Sales Amount (₱) *"));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(totalAmountField);
        leftCard.add(Box.createVerticalStrut(10));

        leftCard.add(new JLabel("Payment / Remittance Method *"));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(paymentMethodBox);
        leftCard.add(Box.createVerticalStrut(10));

        leftCard.add(new JLabel("Additional Notes / Remarks"));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(notesScroll);
        leftCard.add(Box.createVerticalStrut(18));

        JButton submitReportBtn = Theme.createPrimaryButton("📤 Submit Sales Report to Admin");
        submitReportBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        submitReportBtn.setAlignmentX(LEFT_ALIGNMENT);

        submitReportBtn.addActionListener(e -> {
            String studentId = (activeStudent != null) ? activeStudent.studentIdentifier() : studentIdField.getText().trim();
            String studentName = (activeStudent != null) ? activeStudent.fullName() : studentNameField.getText().trim();

            if (studentId.isEmpty() || studentId.equalsIgnoreCase("GUEST")) {
                JOptionPane.showMessageDialog(this, "Please select or register your Student Account at the top before submitting a report.", "Student ID Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (studentName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your Student Full Name.", "Name Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String repTitle = reportTitleField.getText().trim();
            String itemsSold = itemsSoldField.getText().trim();
            String totalStr = totalAmountField.getText().trim();

            if (repTitle.isEmpty() || itemsSold.isEmpty() || totalStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all required fields.", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            BigDecimal total;
            try {
                total = new BigDecimal(totalStr);
                if (total.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Amount must be positive.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric sales amount (e.g. 250.00).", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                long reportId = salesReportDao.submitReport(
                        studentId,
                        studentName,
                        repTitle,
                        itemsSold,
                        total,
                        (String) paymentMethodBox.getSelectedItem(),
                        notesArea.getText().trim()
                );

                JOptionPane.showMessageDialog(this,
                        "Sales Report #" + reportId + " submitted successfully!\nAdmin will review your submission and reply with verification.",
                        "Report Submitted", JOptionPane.INFORMATION_MESSAGE);

                // Reset form
                reportTitleField.setText("");
                itemsSoldField.setText("");
                totalAmountField.setText("");
                notesArea.setText("");

                loadStudentSalesReports();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Submission failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        leftCard.add(submitReportBtn);
        view.add(leftCard, BorderLayout.WEST);

        // Right Panel: Reports History & Admin Responses Table
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setOpaque(false);

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setOpaque(false);
        JLabel rightTitle = new JLabel("Submitted Reports & Admin Response Status");
        rightTitle.setFont(Theme.FONT_TITLE);
        rightTitle.setForeground(Theme.NAVY_900);
        rightHeader.add(rightTitle, BorderLayout.WEST);

        JButton viewResponseBtn = Theme.createSecondaryButton("🔍 View Full Admin Response");
        viewResponseBtn.addActionListener(e -> showSelectedReportDetails());
        rightHeader.add(viewResponseBtn, BorderLayout.EAST);
        rightPanel.add(rightHeader, BorderLayout.NORTH);

        Theme.styleTable(salesReportTable);
        salesReportTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        salesReportTable.getColumnModel().getColumn(6).setPreferredWidth(200);

        JScrollPane scrollTable = new JScrollPane(salesReportTable);
        scrollTable.setBorder(new LineBorder(Theme.BORDER, 1, true));
        rightPanel.add(scrollTable, BorderLayout.CENTER);

        view.add(rightPanel, BorderLayout.CENTER);
        return view;
    }

    private void loadStudentSalesReports() {
        String studentId = (activeStudent != null) ? activeStudent.studentIdentifier() : studentIdField.getText().trim();
        salesReportTableModel.setRowCount(0);

        try {
            currentReportsList = salesReportDao.getReportsByStudent((studentId.isEmpty() || studentId.equalsIgnoreCase("GUEST")) ? null : studentId);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (SalesReport sr : currentReportsList) {
                salesReportTableModel.addRow(new Object[]{
                        "#" + sr.id(),
                        sr.createdAt() != null ? sr.createdAt().format(formatter) : "—",
                        sr.reportTitle(),
                        sr.itemsSold(),
                        Theme.formatCurrency(sr.totalSales()),
                        sr.status(),
                        (sr.adminResponse() != null && !sr.adminResponse().isBlank()) ? sr.adminResponse() : "Pending Admin Review..."
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load sales reports: " + ex.getMessage());
        }
    }

    private void showSelectedReportDetails() {
        int row = salesReportTable.getSelectedRow();
        if (row < 0 || row >= currentReportsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a sales report from the table to view details.");
            return;
        }

        SalesReport report = currentReportsList.get(row);
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("             STUDENT SALES REPORT #").append(report.id()).append("\n");
        sb.append("====================================================\n");
        sb.append("Report Title    : ").append(report.reportTitle()).append("\n");
        sb.append("Student Vendor  : ").append(report.studentName()).append(" (ID: ").append(report.studentIdentifier()).append(")\n");
        sb.append("Submitted Date  : ").append(report.createdAt() != null ? report.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "—").append("\n");
        sb.append("Items Sold      : ").append(report.itemsSold()).append("\n");
        sb.append("Total Sales     : ").append(Theme.formatCurrency(report.totalSales())).append("\n");
        sb.append("Payment Method  : ").append(report.paymentMethod()).append("\n");
        sb.append("Student Notes   : ").append(report.studentNotes() != null ? report.studentNotes() : "—").append("\n");
        sb.append("----------------------------------------------------\n");
        sb.append("STATUS          : ").append(report.status()).append("\n");
        sb.append("Responded By    : ").append(report.respondedBy() != null ? report.respondedBy() : "Pending review").append("\n");
        sb.append("Response Date   : ").append(report.respondedAt() != null ? report.respondedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "—").append("\n");
        sb.append("ADMIN FEEDBACK  :\n").append(report.adminResponse() != null && !report.adminResponse().isBlank() ? report.adminResponse() : "No response from Admin yet. Waiting for review.").append("\n");
        sb.append("====================================================\n");

        JTextArea area = new JTextArea(sb.toString(), 20, 44);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Sales Report #" + report.id() + " Details", JOptionPane.PLAIN_MESSAGE);
    }

    // ==========================================
    // STORE UPDATES VIEW (Admin Action Tracking)
    // ==========================================
    private JPanel createStoreUpdatesView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("📢 Live Store Updates & Menu Changes");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_900);
        JLabel sub = new JLabel("Stay informed with recent menu updates, newly added items, price changes, and restocked favorites.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.NAVY_700);

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(sub);
        header.add(headerText, BorderLayout.WEST);

        JButton refreshBtn = Theme.createOutlineButton("🔄 Refresh Updates");
        refreshBtn.addActionListener(e -> loadStoreUpdates());
        header.add(refreshBtn, BorderLayout.EAST);
        view.add(header, BorderLayout.NORTH);

        Theme.styleTable(updatesTable);
        updatesTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        updatesTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        updatesTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        updatesTable.getColumnModel().getColumn(3).setPreferredWidth(360);

        JScrollPane scroll = new JScrollPane(updatesTable);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scroll, BorderLayout.CENTER);

        return view;
    }

    private void loadStoreUpdates() {
        updatesTableModel.setRowCount(0);
        try {
            List<AuditLog> logs = auditDao.getRecentLogs(50);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (AuditLog log : logs) {
                String actionLabel = formatActionType(log.actionType());
                updatesTableModel.addRow(new Object[]{
                        log.createdAt() != null ? log.createdAt().format(formatter) : "—",
                        actionLabel,
                        log.productName() != null ? log.productName() : "—",
                        log.details()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load store updates: " + ex.getMessage());
        }
    }

    private String formatActionType(String actionType) {
        if (actionType == null) return "UPDATE";
        return switch (actionType) {
            case "PRODUCT_ADDED" -> "✨ NEW ITEM ADDED";
            case "PRODUCT_UPDATED" -> "✏️ ITEM UPDATED";
            case "PRODUCT_DELETED" -> "🗑️ ITEM REMOVED";
            case "STOCK_RESTOCKED" -> "📦 ITEM RESTOCKED";
            default -> actionType;
        };
    }
}
