package com.streetfood.ui;

import com.streetfood.dao.AdminDao;
import com.streetfood.dao.AuditDao;
import com.streetfood.dao.CatalogDao;
import com.streetfood.dao.DashboardDao;
import com.streetfood.dao.OrderDao;
import com.streetfood.dao.SalesReportDao;
import com.streetfood.dao.StudentDao;
import com.streetfood.model.*;
import com.streetfood.service.OrderService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {

    private final String username;
    private final Runnable onLogout;

    private final CatalogDao catalogDao = new CatalogDao();
    private final OrderDao orderDao = new OrderDao();
    private final DashboardDao dashboardDao = new DashboardDao();
    private final SalesReportDao salesReportDao = new SalesReportDao();
    private final AuditDao auditDao = new AuditDao();
    private final StudentDao studentDao = new StudentDao();
    private final OrderService orderService = new OrderService();

    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewsPanel = new JPanel(viewCards);

    // Sidebar buttons
    private final List<JButton> sidebarButtons = new ArrayList<>();
    private JLabel unreadBadge;
    private JLabel pendingReportsBadge;

    public AdminPanel(String username, Runnable onLogout) {
        this.username = username;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());
        setBackground(Theme.SLATE_50);

        // Sidebar Navigation
        add(createSidebar(), BorderLayout.WEST);

        // Views Container
        viewsPanel.add(createDashboardView(), "DASHBOARD");
        viewsPanel.add(createProductsView(), "PRODUCTS");
        viewsPanel.add(createCategoriesView(), "CATEGORIES");
        viewsPanel.add(createInventoryView(), "INVENTORY");
        viewsPanel.add(createOrdersView(), "ORDERS");
        viewsPanel.add(createStudentsDirectoryView(), "STUDENTS");
        viewsPanel.add(createStudentSalesReportsView(), "SALES_REPORTS");
        viewsPanel.add(createAuditLogView(), "AUDIT_LOG");
        viewsPanel.add(createNotificationsView(), "NOTIFICATIONS");
        viewsPanel.add(createReportsView(), "REPORTS");
        viewsPanel.add(createProfileView(), "PROFILE");

        add(viewsPanel, BorderLayout.CENTER);

        // Open Dashboard initially
        switchView("DASHBOARD");
    }

    // ==========================================
    // SIDEBAR
    // ==========================================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.NAVY_900);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 22, 16));

        // Brand Banner
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel("🍢");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("STREETFOOD");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        brand.add(logo);
        brand.add(title);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel portalLbl = new JLabel("  Admin Management Portal");
        portalLbl.setFont(Theme.FONT_SMALL);
        portalLbl.setForeground(new Color(148, 163, 184));
        portalLbl.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(portalLbl);
        sidebar.add(Box.createVerticalStrut(18));

        // User badge
        JPanel userCard = new JPanel(new BorderLayout(8, 0));
        userCard.setBackground(Theme.NAVY_800);
        userCard.setBorder(new CompoundBorder(new LineBorder(Theme.NAVY_700, 1, true), new EmptyBorder(8, 12, 8, 12)));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        userCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        JLabel userLbl = new JLabel(username);
        userLbl.setFont(Theme.FONT_BODY_BOLD);
        userLbl.setForeground(Color.WHITE);
        userCard.add(userIcon, BorderLayout.WEST);
        userCard.add(userLbl, BorderLayout.CENTER);
        sidebar.add(userCard);
        sidebar.add(Box.createVerticalStrut(20));

        // Nav Buttons
        sidebar.add(createNavButton("📊 Dashboard", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("🍔 Products", "PRODUCTS"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("🏷️ Categories", "CATEGORIES"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("📦 Stock & Restock", "INVENTORY"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("📋 Orders", "ORDERS"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("👥 Students Directory", "STUDENTS"));
        sidebar.add(Box.createVerticalStrut(5));

        // Student Sales Reports with badge
        JPanel reportRow = new JPanel(new BorderLayout());
        reportRow.setOpaque(false);
        JButton repBtn = createNavButton("📈 Student Sales Reports", "SALES_REPORTS");
        pendingReportsBadge = Theme.createBadge("0", "WARNING");
        pendingReportsBadge.setVisible(false);
        reportRow.add(repBtn, BorderLayout.CENTER);
        reportRow.add(pendingReportsBadge, BorderLayout.EAST);
        reportRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        reportRow.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(reportRow);
        sidebar.add(Box.createVerticalStrut(5));

        sidebar.add(createNavButton("📜 Activity & Audit Log", "AUDIT_LOG"));
        sidebar.add(Box.createVerticalStrut(5));

        // Notifications with badge
        JPanel notifRow = new JPanel(new BorderLayout());
        notifRow.setOpaque(false);
        JButton notifBtn = createNavButton("🔔 Notifications", "NOTIFICATIONS");
        unreadBadge = Theme.createBadge("0", "DANGER");
        unreadBadge.setVisible(false);
        notifRow.add(notifBtn, BorderLayout.CENTER);
        notifRow.add(unreadBadge, BorderLayout.EAST);
        notifRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        notifRow.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(notifRow);

        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("📈 Business Analytics", "REPORTS"));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavButton("👤 Profile & Security", "PROFILE"));

        sidebar.add(Box.createVerticalGlue());

        // Logout Button
        JButton logoutBtn = Theme.createDangerButton("Sign Out");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> onLogout.run());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JButton createNavButton(String text, String viewKey) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BODY_BOLD);
        b.setForeground(new Color(203, 213, 225));
        b.setBackground(Theme.NAVY_900);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.putClientProperty("viewKey", viewKey);
        b.putClientProperty("FlatLaf.style", "arc: 8");

        b.addActionListener(e -> switchView(viewKey));
        sidebarButtons.add(b);
        return b;
    }

    private void switchView(String viewKey) {
        viewCards.show(viewsPanel, viewKey);

        for (JButton btn : sidebarButtons) {
            boolean active = viewKey.equals(btn.getClientProperty("viewKey"));
            if (active) {
                btn.setBackground(Theme.ORANGE_PRIMARY);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(Theme.NAVY_900);
                btn.setForeground(new Color(203, 213, 225));
            }
        }

        updateBadges();

        switch (viewKey) {
            case "DASHBOARD" -> refreshDashboardMetrics();
            case "PRODUCTS" -> loadAdminProducts();
            case "CATEGORIES" -> loadAdminCategories();
            case "INVENTORY" -> loadAdminInventory();
            case "ORDERS" -> loadAdminOrders();
            case "STUDENTS" -> loadAdminStudents();
            case "SALES_REPORTS" -> loadAdminSalesReports();
            case "AUDIT_LOG" -> loadAdminAuditLogs();
            case "NOTIFICATIONS" -> loadAdminNotifications();
            case "REPORTS" -> loadAdminReport();
        }
    }

    private void updateBadges() {
        try {
            int notifCount = dashboardDao.unread();
            if (notifCount > 0) {
                unreadBadge.setText(String.valueOf(notifCount));
                unreadBadge.setVisible(true);
            } else {
                unreadBadge.setVisible(false);
            }

            int repCount = salesReportDao.getPendingReportsCount();
            if (repCount > 0) {
                pendingReportsBadge.setText(String.valueOf(repCount));
                pendingReportsBadge.setVisible(true);
            } else {
                pendingReportsBadge.setVisible(false);
            }
        } catch (Exception ignored) {}
    }

    // ==========================================
    // 1. DASHBOARD OVERVIEW VIEW
    // ==========================================
    private JPanel metricsGrid;

    private JPanel createDashboardView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Dashboard Overview", "Real-time key business indicators, revenue aggregation, and live operational status"), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        metricsGrid = new JPanel(new GridLayout(2, 4, 14, 14));
        metricsGrid.setOpaque(false);
        metricsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        metricsGrid.setAlignmentX(LEFT_ALIGNMENT);
        center.add(metricsGrid);
        center.add(Box.createVerticalStrut(20));

        // Quick Actions Row
        JPanel quickActionsCard = Theme.createCard();
        quickActionsCard.setLayout(new BorderLayout(0, 10));
        quickActionsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        quickActionsCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel qaTitle = new JLabel("Quick Management Shortcuts");
        qaTitle.setFont(Theme.FONT_SUBTITLE);
        qaTitle.setForeground(Theme.NAVY_900);
        quickActionsCard.add(qaTitle, BorderLayout.NORTH);

        JPanel qaButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        qaButtons.setOpaque(false);

        JButton qAddProduct = Theme.createPrimaryButton("+ Add Food Item");
        JButton qOrders = Theme.createSecondaryButton("📋 Manage Orders");
        JButton qReports = Theme.createPrimaryButton("📈 Respond to Student Reports");
        JButton qRestock = Theme.createOutlineButton("📦 Restock Inventory");
        JButton qAnalytics = Theme.createOutlineButton("📊 Full Financial Audit");

        qAddProduct.addActionListener(e -> {
            switchView("PRODUCTS");
            openProductDialog(null);
        });
        qOrders.addActionListener(e -> switchView("ORDERS"));
        qReports.addActionListener(e -> switchView("SALES_REPORTS"));
        qRestock.addActionListener(e -> switchView("INVENTORY"));
        qAnalytics.addActionListener(e -> switchView("REPORTS"));

        qaButtons.add(qAddProduct);
        qaButtons.add(qOrders);
        qaButtons.add(qReports);
        qaButtons.add(qRestock);
        qaButtons.add(qAnalytics);
        quickActionsCard.add(qaButtons, BorderLayout.CENTER);

        center.add(quickActionsCard);
        view.add(center, BorderLayout.CENTER);
        return view;
    }

    private void refreshDashboardMetrics() {
        if (metricsGrid == null) return;
        metricsGrid.removeAll();

        try {
            Map<String, String> map = dashboardDao.metrics();
            for (Map.Entry<String, String> entry : map.entrySet()) {
                metricsGrid.add(createMetricCard(entry.getKey(), entry.getValue()));
            }
        } catch (Exception ex) {
            metricsGrid.add(new JLabel("Could not load metrics: " + ex.getMessage()));
        }

        metricsGrid.revalidate();
        metricsGrid.repaint();
    }

    private JPanel createMetricCard(String label, String value) {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 6));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(Theme.FONT_TITLE);
        if (label.contains("Sales") || label.contains("Revenue")) {
            valLbl.setForeground(Theme.ORANGE_PRIMARY);
        } else if (label.contains("Low Stock") || label.contains("Pending")) {
            valLbl.setForeground(Theme.AMBER_TEXT);
        } else if (label.contains("Out of Stock")) {
            valLbl.setForeground(Theme.RED_TEXT);
        } else {
            valLbl.setForeground(Theme.NAVY_900);
        }

        JLabel keyLbl = new JLabel(label);
        keyLbl.setFont(Theme.FONT_BODY);
        keyLbl.setForeground(Theme.NAVY_700);

        card.add(valLbl, BorderLayout.CENTER);
        card.add(keyLbl, BorderLayout.SOUTH);
        return card;
    }

    // ==========================================
    // 2. PRODUCTS VIEW
    // ==========================================
    private final DefaultTableModel productModel = new DefaultTableModel(
            new String[]{"ID", "Product Name", "Category", "Price", "Stock", "Threshold", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable productTable = new JTable(productModel);
    private List<Product> adminProductList = new ArrayList<>();
    private final JTextField adminProductSearch = Theme.createTextField("Filter by name...");
    private final JComboBox<Category> adminProductCategory = new JComboBox<>();

    private JPanel createProductsView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Products Catalog", "Manage food items, prices, and stock allocations (All actions recorded in database)"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftFilters.setOpaque(false);

        adminProductSearch.setPreferredSize(new Dimension(200, 36));
        adminProductSearch.addActionListener(e -> loadAdminProducts());

        adminProductCategory.setPreferredSize(new Dimension(160, 36));
        adminProductCategory.addActionListener(e -> loadAdminProducts());

        JButton searchBtn = Theme.createOutlineButton("Filter");
        searchBtn.addActionListener(e -> loadAdminProducts());

        leftFilters.add(new JLabel("Search:"));
        leftFilters.add(adminProductSearch);
        leftFilters.add(new JLabel("Category:"));
        leftFilters.add(adminProductCategory);
        leftFilters.add(searchBtn);
        topBar.add(leftFilters, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JButton addBtn = Theme.createPrimaryButton("+ Add Product");
        JButton editBtn = Theme.createOutlineButton("Edit Selected");
        JButton delBtn = Theme.createDangerButton("Delete Selected");

        addBtn.addActionListener(e -> openProductDialog(null));
        editBtn.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row >= 0 && row < adminProductList.size()) {
                openProductDialog(adminProductList.get(row));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product to edit.");
            }
        });
        delBtn.addActionListener(e -> handleDeleteProduct());

        rightActions.add(addBtn);
        rightActions.add(editBtn);
        rightActions.add(delBtn);
        topBar.add(rightActions, BorderLayout.EAST);

        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(productTable);
        productTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminProducts() {
        productModel.setRowCount(0);
        try {
            Category selectedCat = (Category) adminProductCategory.getSelectedItem();
            Long catId = (selectedCat == null || selectedCat.id() == 0) ? null : selectedCat.id();
            adminProductList = catalogDao.products(adminProductSearch.getText().trim(), catId, false);

            for (Product p : adminProductList) {
                productModel.addRow(new Object[]{
                        p.id(),
                        p.name(),
                        p.categoryName(),
                        Theme.formatCurrency(p.price()),
                        p.stockQuantity(),
                        p.lowStockThreshold(),
                        p.status()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load products: " + ex.getMessage());
        }
    }

    private void openProductDialog(Product existing) {
        JTextField nameField = new JTextField(existing == null ? "" : existing.name());
        JTextField descField = new JTextField(existing == null ? "" : existing.description());
        JTextField priceField = new JTextField(existing == null ? "15.00" : existing.price().toPlainString());
        JTextField stockField = new JTextField(existing == null ? "20" : String.valueOf(existing.stockQuantity()));
        JTextField threshField = new JTextField(existing == null ? "5" : String.valueOf(existing.lowStockThreshold()));
        JTextField imgField = new JTextField(existing == null ? "" : (existing.imagePath() == null ? "" : existing.imagePath()));

        JComboBox<Category> catBox = new JComboBox<>();
        List<Category> allCats = catalogDao.categories(false);
        for (Category c : allCats) {
            catBox.addItem(c);
            if (existing != null && c.id() == existing.categoryId()) {
                catBox.setSelectedItem(c);
            }
        }

        JComboBox<String> statusBox = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        if (existing != null) statusBox.setSelectedItem(existing.status());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Product Name *"));
        form.add(nameField);
        form.add(new JLabel("Category *"));
        form.add(catBox);
        form.add(new JLabel("Description"));
        form.add(descField);
        form.add(new JLabel("Price (₱) *"));
        form.add(priceField);
        form.add(new JLabel("Initial Stock *"));
        form.add(stockField);
        form.add(new JLabel("Low Stock Threshold *"));
        form.add(threshField);
        form.add(new JLabel("Image Path (optional)"));
        form.add(imgField);
        form.add(new JLabel("Status *"));
        form.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                this, form, existing == null ? "Add New Product" : "Edit Product #" + existing.id(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Product name is required.");

            BigDecimal price;
            try {
                price = new BigDecimal(priceField.getText().trim());
                if (price.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Price must be positive.");
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid price value.");
            }

            int stock;
            int threshold;
            try {
                stock = Integer.parseInt(stockField.getText().trim());
                threshold = Integer.parseInt(threshField.getText().trim());
                if (stock < 0 || threshold < 0) throw new IllegalArgumentException("Stock and threshold cannot be negative.");
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Stock and threshold must be whole numbers.");
            }

            Category cat = (Category) catBox.getSelectedItem();
            if (cat == null) throw new IllegalArgumentException("Please select a category.");

            catalogDao.saveProduct(
                    existing == null ? 0 : existing.id(),
                    cat.id(),
                    name,
                    descField.getText().trim(),
                    price,
                    stock,
                    threshold,
                    imgField.getText().trim(),
                    (String) statusBox.getSelectedItem(),
                    username
            );

            loadAdminProducts();
            JOptionPane.showMessageDialog(this, "Product successfully saved and logged to database!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0 || row >= adminProductList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.");
            return;
        }

        Product p = adminProductList.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete '" + p.name() + "'?\n\nNote: If orders already exist for this product, it cannot be deleted.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                catalogDao.deleteProduct(p.id(), username);
                loadAdminProducts();
                JOptionPane.showMessageDialog(this, "Product deleted and logged to database.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 3. CATEGORIES VIEW
    // ==========================================
    private final DefaultTableModel categoryModel = new DefaultTableModel(
            new String[]{"ID", "Category Name", "Description", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable categoryTable = new JTable(categoryModel);
    private List<Category> adminCategoryList = new ArrayList<>();

    private JPanel createCategoriesView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Categories Management", "Group products into street food categories"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JButton addBtn = Theme.createPrimaryButton("+ Add Category");
        JButton editBtn = Theme.createOutlineButton("Edit Selected");
        JButton delBtn = Theme.createDangerButton("Delete Selected");

        addBtn.addActionListener(e -> openCategoryDialog(null));
        editBtn.addActionListener(e -> {
            int row = categoryTable.getSelectedRow();
            if (row >= 0 && row < adminCategoryList.size()) {
                openCategoryDialog(adminCategoryList.get(row));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a category to edit.");
            }
        });
        delBtn.addActionListener(e -> handleDeleteCategory());

        topBar.add(addBtn);
        topBar.add(editBtn);
        topBar.add(delBtn);
        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(categoryTable);
        categoryTable.getColumnModel().getColumn(3).setCellRenderer(new BadgeRenderer());
        JScrollPane scrollPane = new JScrollPane(categoryTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminCategories() {
        categoryModel.setRowCount(0);
        try {
            adminCategoryList = catalogDao.categories(false);

            adminProductCategory.removeAllItems();
            adminProductCategory.addItem(new Category(0, "All Categories", "", "ACTIVE"));

            for (Category c : adminCategoryList) {
                adminProductCategory.addItem(c);
                categoryModel.addRow(new Object[]{
                        c.id(),
                        c.name(),
                        c.description(),
                        c.status()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load categories: " + ex.getMessage());
        }
    }

    private void openCategoryDialog(Category existing) {
        JTextField nameField = new JTextField(existing == null ? "" : existing.name());
        JTextField descField = new JTextField(existing == null ? "" : existing.description());
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        if (existing != null) statusBox.setSelectedItem(existing.status());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Category Name *"));
        form.add(nameField);
        form.add(new JLabel("Description"));
        form.add(descField);
        form.add(new JLabel("Status *"));
        form.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                this, form, existing == null ? "Add Category" : "Edit Category #" + existing.id(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Category name is required.");

            catalogDao.saveCategory(
                    existing == null ? 0 : existing.id(),
                    name,
                    descField.getText().trim(),
                    (String) statusBox.getSelectedItem()
            );

            loadAdminCategories();
            JOptionPane.showMessageDialog(this, "Category saved successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteCategory() {
        int row = categoryTable.getSelectedRow();
        if (row < 0 || row >= adminCategoryList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.");
            return;
        }

        Category c = adminCategoryList.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete category '" + c.name() + "'?\n\nCannot be deleted if items still belong to it.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                catalogDao.deleteCategory(c.id());
                loadAdminCategories();
                JOptionPane.showMessageDialog(this, "Category deleted.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 4. INVENTORY & RESTOCK VIEW
    // ==========================================
    private final DefaultTableModel inventoryModel = new DefaultTableModel(
            new String[]{"Product Name", "Current Stock", "Threshold", "Inventory Health"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable inventoryTable = new JTable(inventoryModel);
    private List<Product> inventoryProductList = new ArrayList<>();

    private JPanel createInventoryView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Stock & Restock Management", "Monitor inventory levels and restock supplies (Logged to database)"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JButton restockBtn = Theme.createPrimaryButton("📦 Quick Restock Selected Item");
        JButton refreshBtn = Theme.createOutlineButton("Refresh Stock Levels");

        restockBtn.addActionListener(e -> handleQuickRestock());
        refreshBtn.addActionListener(e -> loadAdminInventory());

        topBar.add(restockBtn);
        topBar.add(refreshBtn);
        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(inventoryTable);
        inventoryTable.getColumnModel().getColumn(3).setCellRenderer(new BadgeRenderer());
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminInventory() {
        inventoryModel.setRowCount(0);
        try {
            inventoryProductList = catalogDao.products("", null, false);
            for (Product p : inventoryProductList) {
                inventoryModel.addRow(new Object[]{
                        p.name(),
                        p.stockQuantity(),
                        p.lowStockThreshold(),
                        p.inventoryStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load inventory: " + ex.getMessage());
        }
    }

    private void handleQuickRestock() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0 || row >= inventoryProductList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table to restock.");
            return;
        }

        Product p = inventoryProductList.get(row);
        String input = JOptionPane.showInputDialog(
                this,
                "Enter additional units to add to '" + p.name() + "' (Currently: " + p.stockQuantity() + "):",
                "Restock Product",
                JOptionPane.QUESTION_MESSAGE
        );

        if (input == null || input.trim().isEmpty()) return;

        try {
            int units = Integer.parseInt(input.trim());
            if (units <= 0) throw new IllegalArgumentException("Restock amount must be greater than 0.");

            catalogDao.restock(p.id(), units, username);
            loadAdminInventory();
            JOptionPane.showMessageDialog(this, "Successfully added " + units + " units to " + p.name() + " and logged to database!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 5. ORDERS MANAGEMENT VIEW
    // ==========================================
    private final DefaultTableModel orderModel = new DefaultTableModel(
            new String[]{"Order #", "Student Name", "Student ID", "Items Ordered", "Total Amount", "Date & Time", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable orderTable = new JTable(orderModel);
    private List<Order> adminOrderList = new ArrayList<>();

    private JPanel createOrdersView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Orders Management", "Track and update campus orders in real time"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JButton viewReceiptBtn = Theme.createSecondaryButton("View Order Receipt");
        JButton updateStatusBtn = Theme.createPrimaryButton("Update Order Status");
        JButton refreshBtn = Theme.createOutlineButton("Refresh");

        viewReceiptBtn.addActionListener(e -> showAdminOrderReceipt());
        updateStatusBtn.addActionListener(e -> handleUpdateOrderStatus());
        refreshBtn.addActionListener(e -> loadAdminOrders());

        topBar.add(viewReceiptBtn);
        topBar.add(updateStatusBtn);
        topBar.add(refreshBtn);
        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(orderTable);
        orderTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(220);
        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminOrders() {
        orderModel.setRowCount(0);
        try {
            adminOrderList = orderDao.orders(null);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (Order o : adminOrderList) {
                orderModel.addRow(new Object[]{
                        "#" + o.id(),
                        o.studentName(),
                        o.studentIdentifier(),
                        o.itemsSummary() != null && !o.itemsSummary().isBlank() ? o.itemsSummary() : "—",
                        Theme.formatCurrency(o.totalAmount()),
                        o.createdAt().format(formatter),
                        o.status().label()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load orders: " + ex.getMessage());
        }
    }

    private void handleUpdateOrderStatus() {
        int row = orderTable.getSelectedRow();
        if (row < 0 || row >= adminOrderList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order to update.");
            return;
        }

        Order order = adminOrderList.get(row);
        OrderStatus[] statuses = OrderStatus.values();

        OrderStatus next = (OrderStatus) JOptionPane.showInputDialog(
                this,
                "Select new status for Order #" + order.id() + " (Current: " + order.status().label() + "):",
                "Update Order Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                order.status()
        );

        if (next == null || next == order.status()) return;

        try {
            orderService.update(order.id(), order.status(), next);
            loadAdminOrders();
            JOptionPane.showMessageDialog(this, "Order #" + order.id() + " status updated to " + next.label() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Status Transition", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAdminOrderReceipt() {
        int row = orderTable.getSelectedRow();
        if (row < 0 || row >= adminOrderList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table.");
            return;
        }

        Order order = adminOrderList.get(row);
        List<OrderItem> items = orderDao.items(order.id());

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("         OFFICIAL ORDER BREAKDOWN        \n");
        sb.append("=========================================\n");
        sb.append("Order #      : #").append(order.id()).append("\n");
        sb.append("Customer     : ").append(order.studentName()).append("\n");
        sb.append("Student ID   : ").append(order.studentIdentifier()).append("\n");
        sb.append("Created At   : ").append(order.createdAt()).append("\n");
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

        sb.append("=========================================\n");
        sb.append(String.format("TOTAL AMOUNT : %26s\n", Theme.formatCurrency(order.totalAmount())));
        sb.append("=========================================\n");

        JTextArea text = new JTextArea(sb.toString());
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        text.setEditable(false);
        text.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(text);
        scroll.setPreferredSize(new Dimension(380, 360));
        JOptionPane.showMessageDialog(this, scroll, "Order #" + order.id() + " Details", JOptionPane.PLAIN_MESSAGE);
    }

    // ==========================================
    // 5B. STUDENTS DIRECTORY VIEW
    // ==========================================
    private final DefaultTableModel studentsTableModel = new DefaultTableModel(
            new String[]{"ID", "Student ID #", "Full Name", "Course & Year", "Contact #", "Date Registered", "Orders Count", "Total Purchases"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable studentsTable = new JTable(studentsTableModel);
    private List<Student> currentStudentsList = new ArrayList<>();
    private JTextField studentSearchField;
    private JLabel totalStudentsStatLbl;
    private JLabel totalStudentBuyersStatLbl;

    private JPanel createStudentsDirectoryView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        // Header + Stats
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        headerPanel.add(Theme.createHeader("Students Directory", "Manage registered student accounts, track purchasing history and student engagement in MySQL"));
        headerPanel.add(Box.createVerticalStrut(14));

        JPanel statsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        statsRow.setOpaque(false);
        totalStudentsStatLbl = new JLabel("0");
        totalStudentBuyersStatLbl = new JLabel("0");
        statsRow.add(Theme.createStatCard("Total Registered Students", totalStudentsStatLbl, "Student accounts in MySQL database", Theme.ORANGE_PRIMARY));
        statsRow.add(Theme.createStatCard("Active Student Buyers", totalStudentBuyersStatLbl, "Students who placed orders", Theme.GREEN_TEXT));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsRow.setAlignmentX(LEFT_ALIGNMENT);
        headerPanel.add(statsRow);

        view.add(headerPanel, BorderLayout.NORTH);

        // Center Panel: Toolbar + Table
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);

        studentSearchField = Theme.createTextField("Search by Student ID, Name, or Course...");
        studentSearchField.setPreferredSize(new Dimension(280, 36));

        JButton searchBtn = Theme.createPrimaryButton("🔍 Search");
        searchBtn.addActionListener(e -> loadAdminStudents());

        JButton clearBtn = Theme.createOutlineButton("Clear");
        clearBtn.addActionListener(e -> {
            studentSearchField.setText("");
            loadAdminStudents();
        });

        JButton refreshBtn = Theme.createOutlineButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> loadAdminStudents());

        leftTools.add(studentSearchField);
        leftTools.add(searchBtn);
        leftTools.add(clearBtn);
        leftTools.add(refreshBtn);
        toolbar.add(leftTools, BorderLayout.WEST);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);

        JButton addBtn = Theme.createPrimaryButton("➕ Add Student");
        addBtn.addActionListener(e -> openAdminStudentDialog(null));

        JButton editBtn = Theme.createSecondaryButton("✏️ Edit Student");
        editBtn.addActionListener(e -> {
            int row = studentsTable.getSelectedRow();
            if (row < 0 || row >= currentStudentsList.size()) {
                JOptionPane.showMessageDialog(this, "Please select a student from the table to edit.");
                return;
            }
            openAdminStudentDialog(currentStudentsList.get(row));
        });

        JButton delBtn = Theme.createDangerButton("🗑️ Delete Student");
        delBtn.addActionListener(e -> deleteSelectedAdminStudent());

        rightTools.add(addBtn);
        rightTools.add(editBtn);
        rightTools.add(delBtn);
        toolbar.add(rightTools, BorderLayout.EAST);

        center.add(toolbar, BorderLayout.NORTH);

        Theme.styleTable(studentsTable);
        studentsTable.getColumnModel().getColumn(0).setMaxWidth(60);
        studentsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        studentsTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        studentsTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        studentsTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        studentsTable.getColumnModel().getColumn(5).setPreferredWidth(140);
        studentsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        studentsTable.getColumnModel().getColumn(7).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(studentsTable);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        center.add(scroll, BorderLayout.CENTER);

        view.add(center, BorderLayout.CENTER);
        return view;
    }

    private void loadAdminStudents() {
        String query = studentSearchField != null ? studentSearchField.getText().trim() : "";
        studentsTableModel.setRowCount(0);

        try {
            currentStudentsList = query.isEmpty() ? studentDao.getAllStudents() : studentDao.searchStudents(query);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd, yyyy");

            int activeBuyersCount = 0;
            for (Student s : currentStudentsList) {
                if (s.totalOrders() > 0) activeBuyersCount++;
                studentsTableModel.addRow(new Object[]{
                        "#" + s.id(),
                        s.studentIdentifier(),
                        s.fullName(),
                        (s.courseYear() != null && !s.courseYear().isBlank()) ? s.courseYear() : "—",
                        (s.contactNumber() != null && !s.contactNumber().isBlank()) ? s.contactNumber() : "—",
                        s.createdAt() != null ? s.createdAt().format(dtf) : "—",
                        s.totalOrders() + " order(s)",
                        Theme.formatCurrency(s.totalSpent())
                });
            }

            if (totalStudentsStatLbl != null) {
                totalStudentsStatLbl.setText(String.valueOf(currentStudentsList.size()));
            }
            if (totalStudentBuyersStatLbl != null) {
                totalStudentBuyersStatLbl.setText(String.valueOf(activeBuyersCount));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage());
        }
    }

    private void openAdminStudentDialog(Student existing) {
        boolean isEdit = (existing != null);
        JTextField idField = new JTextField(isEdit ? existing.studentIdentifier() : "");
        JTextField nameField = new JTextField(isEdit ? existing.fullName() : "");
        JTextField courseField = new JTextField(isEdit ? existing.courseYear() : "");
        JTextField contactField = new JTextField(isEdit ? existing.contactNumber() : "");

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Student ID Number * (e.g. 2024-00123)"));
        form.add(idField);
        form.add(new JLabel("Student Full Name * (e.g. Earlnis Willan A. Pajo)"));
        form.add(nameField);
        form.add(new JLabel("Course & Year / Section (Optional, e.g. BSIT 3-A)"));
        form.add(courseField);
        form.add(new JLabel("Contact / Mobile Number (Optional)"));
        form.add(contactField);

        int result = JOptionPane.showConfirmDialog(
                this, form, isEdit ? "Edit Student #" + existing.id() : "Add New Student Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        String sid = idField.getText().trim();
        String sname = nameField.getText().trim();
        String scourse = courseField.getText().trim();
        String scontact = contactField.getText().trim();

        if (sid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (sname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student Full Name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (isEdit) {
                studentDao.update(existing.id(), existing.studentIdentifier(), sid, sname, scourse, scontact);
                auditDao.logAction("STUDENT_UPDATED", username, "Updated student profile for " + sname + " (ID: " + sid + ")");
            } else {
                studentDao.registerOrUpdate(sid, sname, scourse, scontact);
                auditDao.logAction("STUDENT_ADDED", username, "Added new student account: " + sname + " (ID: " + sid + ")");
            }
            loadAdminStudents();
            JOptionPane.showMessageDialog(this, "Student account successfully saved into database!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving student: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedAdminStudent() {
        int row = studentsTable.getSelectedRow();
        if (row < 0 || row >= currentStudentsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table to delete.");
            return;
        }

        Student s = currentStudentsList.get(row);
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student '" + s.fullName() + "' (" + s.studentIdentifier() + ") from the database?\n" +
                "This cannot be undone.",
                "Confirm Student Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {
            studentDao.delete(s.id());
            auditDao.logAction("STUDENT_DELETED", username, "Deleted student account: " + s.fullName() + " (ID: " + s.studentIdentifier() + ")");
            loadAdminStudents();
            JOptionPane.showMessageDialog(this, "Student account removed from database.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 6. STUDENT SALES REPORTS VIEW (ADMIN RESPONSE)
    // ==========================================
    private final DefaultTableModel adminSalesReportsModel = new DefaultTableModel(
            new String[]{"Report #", "Student Name", "Student ID", "Title", "Items Sold", "Sales (₱)", "Date & Time", "Status", "Admin Response"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable adminSalesReportsTable = new JTable(adminSalesReportsModel);
    private List<SalesReport> adminReportList = new ArrayList<>();
    private final JComboBox<String> reportStatusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "VERIFIED", "REJECTED"});

    private JPanel createStudentSalesReportsView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Student Sales Reports & Remittances",
                "Review sales submissions from students and provide official verification responses"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftFilter.setOpaque(false);
        leftFilter.add(new JLabel("Status Filter:"));
        reportStatusFilter.setPreferredSize(new Dimension(140, 36));
        reportStatusFilter.addActionListener(e -> loadAdminSalesReports());
        leftFilter.add(reportStatusFilter);
        topBar.add(leftFilter, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JButton respondBtn = Theme.createPrimaryButton("💬 Review & Respond to Report");
        JButton refreshBtn = Theme.createOutlineButton("🔄 Refresh");

        respondBtn.addActionListener(e -> handleRespondToReport());
        refreshBtn.addActionListener(e -> loadAdminSalesReports());

        rightActions.add(respondBtn);
        rightActions.add(refreshBtn);
        topBar.add(rightActions, BorderLayout.EAST);

        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(adminSalesReportsTable);
        adminSalesReportsTable.getColumnModel().getColumn(7).setCellRenderer(new BadgeRenderer());
        adminSalesReportsTable.getColumnModel().getColumn(4).setPreferredWidth(180);
        adminSalesReportsTable.getColumnModel().getColumn(8).setPreferredWidth(220);

        JScrollPane scrollPane = new JScrollPane(adminSalesReportsTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminSalesReports() {
        adminSalesReportsModel.setRowCount(0);
        try {
            String filter = (String) reportStatusFilter.getSelectedItem();
            adminReportList = salesReportDao.getAllReports(filter);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (SalesReport sr : adminReportList) {
                adminSalesReportsModel.addRow(new Object[]{
                        "#" + sr.id(),
                        sr.studentName(),
                        sr.studentIdentifier(),
                        sr.reportTitle(),
                        sr.itemsSold(),
                        Theme.formatCurrency(sr.totalSales()),
                        sr.createdAt() != null ? sr.createdAt().format(formatter) : "—",
                        sr.status(),
                        (sr.adminResponse() != null && !sr.adminResponse().isBlank()) ? sr.adminResponse() : "(Awaiting Response)"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load sales reports: " + ex.getMessage());
        }
        updateBadges();
    }

    private void handleRespondToReport() {
        int row = adminSalesReportsTable.getSelectedRow();
        if (row < 0 || row >= adminReportList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a sales report from the table to respond to.");
            return;
        }

        SalesReport report = adminReportList.get(row);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(460, 360));

        JLabel infoLbl = new JLabel("<html><b>Report #" + report.id() + ": " + report.reportTitle() + "</b><br>" +
                "Student: " + report.studentName() + " (" + report.studentIdentifier() + ")<br>" +
                "Items Sold: <i>" + report.itemsSold() + "</i><br>" +
                "Total Amount: <b style='color:#EA580C;'>" + Theme.formatCurrency(report.totalSales()) + "</b> (" + report.paymentMethod() + ")<br>" +
                "Student Notes: " + (report.studentNotes() != null ? report.studentNotes() : "None") + "</html>");
        infoLbl.setFont(Theme.FONT_BODY);
        panel.add(infoLbl);
        panel.add(Box.createVerticalStrut(14));

        panel.add(new JLabel("Set Verification Status:"));
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"VERIFIED", "REJECTED", "PENDING"});
        statusBox.setSelectedItem(report.status());
        statusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(statusBox);
        panel.add(Box.createVerticalStrut(12));

        panel.add(new JLabel("Official Admin Feedback / Response to Student:"));
        JTextArea responseArea = new JTextArea(4, 20);
        responseArea.setFont(Theme.FONT_BODY);
        responseArea.setLineWrap(true);
        responseArea.setWrapStyleWord(true);
        if (report.adminResponse() != null) responseArea.setText(report.adminResponse());
        JScrollPane scrollArea = new JScrollPane(responseArea);
        scrollArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        panel.add(scrollArea);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Respond to Sales Report #" + report.id(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {
            String selectedStatus = (String) statusBox.getSelectedItem();
            String responseText = responseArea.getText().trim();

            salesReportDao.respondToReport(report.id(), selectedStatus, responseText, username);
            loadAdminSalesReports();
            JOptionPane.showMessageDialog(this,
                    "Response successfully recorded in database!\nStudent can now view your feedback under 'Sales Report' in their account.",
                    "Response Sent", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save response: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 7. ACTIVITY & AUDIT LOG VIEW (ALL ADMIN ACTIONS)
    // ==========================================
    private final DefaultTableModel auditModel = new DefaultTableModel(
            new String[]{"Date & Time", "Action Type", "Item Affected", "Modification Details", "Admin Source"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable auditTable = new JTable(auditModel);

    private JPanel createAuditLogView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Activity & Audit Log (Database Records)",
                "Full immutable history of all product creations, price changes, restocks, and menu modifications"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);
        JButton refreshBtn = Theme.createPrimaryButton("🔄 Refresh Audit Records");
        refreshBtn.addActionListener(e -> loadAdminAuditLogs());
        topBar.add(refreshBtn);
        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(auditTable);
        auditTable.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());
        auditTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        auditTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        auditTable.getColumnModel().getColumn(3).setPreferredWidth(450);

        JScrollPane scrollPane = new JScrollPane(auditTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminAuditLogs() {
        auditModel.setRowCount(0);
        try {
            List<AuditLog> list = auditDao.getRecentLogs(100);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (AuditLog l : list) {
                auditModel.addRow(new Object[]{
                        l.createdAt().format(formatter),
                        l.actionType(),
                        l.productName(),
                        l.details(),
                        l.adminUsername()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load audit logs: " + ex.getMessage());
        }
    }

    // ==========================================
    // 8. NOTIFICATIONS VIEW
    // ==========================================
    private final DefaultTableModel notifModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Title", "Message", "Read", "Timestamp"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable notifTable = new JTable(notifModel);
    private List<Notification> adminNotifList = new ArrayList<>();

    private JPanel createNotificationsView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("System Notifications", "Live alerts on incoming orders, student reports, and stock levels"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JButton markBtn = Theme.createPrimaryButton("Mark Selected as Read");
        JButton markAllBtn = Theme.createOutlineButton("Mark All as Read");
        JButton refreshBtn = Theme.createOutlineButton("Refresh");

        markBtn.addActionListener(e -> {
            int row = notifTable.getSelectedRow();
            if (row >= 0 && row < adminNotifList.size()) {
                dashboardDao.read(adminNotifList.get(row).id());
                loadAdminNotifications();
                updateBadges();
            }
        });
        markAllBtn.addActionListener(e -> {
            dashboardDao.readAll();
            loadAdminNotifications();
            updateBadges();
        });
        refreshBtn.addActionListener(e -> loadAdminNotifications());

        topBar.add(markBtn);
        topBar.add(markAllBtn);
        topBar.add(refreshBtn);
        view.add(topBar, BorderLayout.NORTH);

        Theme.styleTable(notifTable);
        JScrollPane scrollPane = new JScrollPane(notifTable);
        scrollPane.setBorder(new LineBorder(Theme.BORDER, 1, true));
        view.add(scrollPane, BorderLayout.CENTER);

        return view;
    }

    private void loadAdminNotifications() {
        notifModel.setRowCount(0);
        try {
            adminNotifList = dashboardDao.notifications();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

            for (Notification n : adminNotifList) {
                notifModel.addRow(new Object[]{
                        n.id(),
                        n.type(),
                        n.title(),
                        n.message(),
                        n.read() ? "Read" : "NEW",
                        n.createdAt().format(formatter)
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load notifications: " + ex.getMessage());
        }
    }

    // ==========================================
    // 9. SALES REPORTS & BUSINESS ANALYTICS VIEW
    // ==========================================
    private final JComboBox<String> analyticsPeriodBox = new JComboBox<>(new String[]{"All Time", "Today", "Past 7 Days", "This Month"});
    private JLabel kpiGrandRevenueLbl;
    private JLabel kpiTodayRevenueLbl;
    private JLabel kpiTotalUnitsSoldLbl;
    private JLabel kpiAovLbl;

    private JLabel ordersRevenueValLbl;
    private JLabel studentSalesValLbl;
    private JLabel pendingRemittanceValLbl;
    private JLabel totalOrdersValLbl;

    private JLabel completedOrdersValLbl;
    private JLabel pendingOrdersValLbl;
    private JLabel cancelledOrdersValLbl;
    private JLabel fulfillmentRateValLbl;

    private final DefaultTableModel topProductsModel = new DefaultTableModel(
            new String[]{"Rank", "Food Item", "Category", "Units Sold", "Total Revenue", "Stock Remaining", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable topProductsTable = new JTable(topProductsModel);

    private final DefaultTableModel categorySalesModel = new DefaultTableModel(
            new String[]{"Category Name", "Items Sold", "Gross Revenue", "Revenue Share (%)"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable categorySalesTable = new JTable(categorySalesModel);

    private final DefaultTableModel topCustomersModel = new DefaultTableModel(
            new String[]{"Rank", "Student Customer Name", "Student ID #", "Orders Placed", "Total Spent (₱)"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable topCustomersTable = new JTable(topCustomersModel);

    private JPanel createReportsView() {
        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(20, 24, 20, 24));

        // North Header & Filter Toolbar
        JPanel northPanel = new JPanel(new BorderLayout(10, 0));
        northPanel.setOpaque(false);

        northPanel.add(Theme.createHeader("Business Analytics & Financial Intelligence",
                "Real-time revenue metrics, order fulfillment health, best-selling rankings, and category breakdown"), BorderLayout.WEST);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JLabel periodPrompt = new JLabel("📅 Period:");
        periodPrompt.setFont(Theme.FONT_BODY_BOLD);
        analyticsPeriodBox.setFont(Theme.FONT_BODY);
        analyticsPeriodBox.setPreferredSize(new Dimension(130, 36));
        analyticsPeriodBox.addActionListener(e -> loadAdminReport());

        JButton refreshBtn = Theme.createPrimaryButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> loadAdminReport());

        JButton auditReportBtn = Theme.createOutlineButton("📄 Detailed Audit Report");
        auditReportBtn.addActionListener(e -> showDetailedAuditDialog());

        topBar.add(periodPrompt);
        topBar.add(analyticsPeriodBox);
        topBar.add(refreshBtn);
        topBar.add(auditReportBtn);
        northPanel.add(topBar, BorderLayout.EAST);
        view.add(northPanel, BorderLayout.NORTH);

        // Center Content Container
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setOpaque(false);

        // 1. Top 4 KPI Executive Metric Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        kpiGrid.setAlignmentX(LEFT_ALIGNMENT);

        kpiGrandRevenueLbl = new JLabel("₱0.00");
        kpiTodayRevenueLbl = new JLabel("₱0.00");
        kpiTotalUnitsSoldLbl = new JLabel("0 pcs");
        kpiAovLbl = new JLabel("₱0.00");

        kpiGrid.add(Theme.createStatCard("Grand Total Revenue", kpiGrandRevenueLbl, "Combined Store + Student Sales", Theme.ORANGE_PRIMARY));
        kpiGrid.add(Theme.createStatCard("Gross Sales Today", kpiTodayRevenueLbl, "Revenue generated today", Theme.GREEN_TEXT));
        kpiGrid.add(Theme.createStatCard("Food Items Sold", kpiTotalUnitsSoldLbl, "Total units served in period", Theme.BLUE_TEXT));
        kpiGrid.add(Theme.createStatCard("Average Order Value", kpiAovLbl, "Average spending per order", Theme.PURPLE_TEXT));
        centerContainer.add(kpiGrid);
        centerContainer.add(Box.createVerticalStrut(14));

        // 2. Middle Section: Revenue Sources & Order Operations Cards
        JPanel middleRow = new JPanel(new GridLayout(1, 2, 14, 0));
        middleRow.setOpaque(false);
        middleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        middleRow.setAlignmentX(LEFT_ALIGNMENT);

        // Card A: Revenue Channels Breakdown
        JPanel channelCard = Theme.createCard();
        channelCard.setLayout(new BoxLayout(channelCard, BoxLayout.Y_AXIS));
        JLabel chTitle = new JLabel("💰 Revenue Breakdown by Channel");
        chTitle.setFont(Theme.FONT_SUBTITLE);
        chTitle.setForeground(Theme.NAVY_900);
        channelCard.add(chTitle);
        channelCard.add(Box.createVerticalStrut(10));

        ordersRevenueValLbl = new JLabel("₱0.00");
        studentSalesValLbl = new JLabel("₱0.00");
        pendingRemittanceValLbl = new JLabel("₱0.00");
        totalOrdersValLbl = new JLabel("0 orders");

        channelCard.add(createAnalyticsDetailRow("Store Direct Orders Revenue:", ordersRevenueValLbl, Theme.createBadge("DIRECT", "INFO")));
        channelCard.add(Box.createVerticalStrut(4));
        channelCard.add(createAnalyticsDetailRow("Verified Student Vendor Sales:", studentSalesValLbl, Theme.createBadge("VERIFIED", "SUCCESS")));
        channelCard.add(Box.createVerticalStrut(4));
        channelCard.add(createAnalyticsDetailRow("Pending Student Remittances:", pendingRemittanceValLbl, Theme.createBadge("PENDING", "WARNING")));
        channelCard.add(Box.createVerticalStrut(4));
        channelCard.add(createAnalyticsDetailRow("Total Transactions in Period:", totalOrdersValLbl, null));
        middleRow.add(channelCard);

        // Card B: Operations & Fulfillment Health
        JPanel opsCard = Theme.createCard();
        opsCard.setLayout(new BoxLayout(opsCard, BoxLayout.Y_AXIS));
        JLabel opsTitle = new JLabel("📦 Order Fulfillment & Operations Health");
        opsTitle.setFont(Theme.FONT_SUBTITLE);
        opsTitle.setForeground(Theme.NAVY_900);
        opsCard.add(opsTitle);
        opsCard.add(Box.createVerticalStrut(10));

        completedOrdersValLbl = new JLabel("0");
        pendingOrdersValLbl = new JLabel("0");
        cancelledOrdersValLbl = new JLabel("0");
        fulfillmentRateValLbl = new JLabel("100.0%");

        opsCard.add(createAnalyticsDetailRow("Successfully Completed Orders:", completedOrdersValLbl, Theme.createBadge("FULFILLED", "SUCCESS")));
        opsCard.add(Box.createVerticalStrut(4));
        opsCard.add(createAnalyticsDetailRow("Pending / Active Preparation:", pendingOrdersValLbl, Theme.createBadge("QUEUED", "WARNING")));
        opsCard.add(Box.createVerticalStrut(4));
        opsCard.add(createAnalyticsDetailRow("Cancelled Orders (Voided):", cancelledOrdersValLbl, Theme.createBadge("VOIDED", "DANGER")));
        opsCard.add(Box.createVerticalStrut(4));
        opsCard.add(createAnalyticsDetailRow("Order Fulfillment Rate:", fulfillmentRateValLbl, Theme.createBadge("HEALTHY", "SUCCESS")));
        middleRow.add(opsCard);

        centerContainer.add(middleRow);
        centerContainer.add(Box.createVerticalStrut(14));

        // 3. Lower Section: Tabbed Leaderboard & Distribution Tables
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BODY_BOLD);
        tabbedPane.setAlignmentX(LEFT_ALIGNMENT);

        // Tab 1: Top Best-Sellers
        Theme.styleTable(topProductsTable);
        topProductsTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        topProductsTable.getColumnModel().getColumn(0).setMaxWidth(70);
        topProductsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        topProductsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        topProductsTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        topProductsTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        topProductsTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        topProductsTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        JScrollPane topScroll = new JScrollPane(topProductsTable);
        topScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        tabbedPane.addTab("🏆 Top-Selling Street Food Rankings", topScroll);

        // Tab 2: Category Distribution
        Theme.styleTable(categorySalesTable);
        categorySalesTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        categorySalesTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        categorySalesTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        categorySalesTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        JScrollPane catScroll = new JScrollPane(categorySalesTable);
        catScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        tabbedPane.addTab("🏷️ Category Sales Distribution", catScroll);

        // Tab 3: Top Customer Buyers
        Theme.styleTable(topCustomersTable);
        topCustomersTable.getColumnModel().getColumn(0).setMaxWidth(70);
        topCustomersTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        topCustomersTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        topCustomersTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        topCustomersTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        JScrollPane cusScroll = new JScrollPane(topCustomersTable);
        cusScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        tabbedPane.addTab("👥 Top Student Customers", cusScroll);

        centerContainer.add(tabbedPane);
        view.add(centerContainer, BorderLayout.CENTER);

        return view;
    }

    private JPanel createAnalyticsDetailRow(String label, JLabel valueLabel, JComponent badge) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_BODY);
        l.setForeground(Theme.NAVY_800);
        row.add(l, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        valueLabel.setFont(Theme.FONT_BODY_BOLD);
        right.add(valueLabel);
        if (badge != null) {
            right.add(badge);
        }
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void loadAdminReport() {
        String selectedPeriod = (String) analyticsPeriodBox.getSelectedItem();
        String periodKey = switch (selectedPeriod != null ? selectedPeriod : "All Time") {
            case "Today" -> "TODAY";
            case "Past 7 Days" -> "WEEK";
            case "This Month" -> "MONTH";
            default -> "ALL";
        };

        try {
            AnalyticsSummary summary = dashboardDao.getAnalyticsSummary(periodKey);

            if (kpiGrandRevenueLbl != null) kpiGrandRevenueLbl.setText(Theme.formatCurrency(summary.grandTotalRevenue()));
            if (kpiTodayRevenueLbl != null) kpiTodayRevenueLbl.setText(Theme.formatCurrency(summary.todayRevenue()));
            if (kpiTotalUnitsSoldLbl != null) kpiTotalUnitsSoldLbl.setText(String.format("%,d pcs", summary.totalUnitsSold()));
            if (kpiAovLbl != null) kpiAovLbl.setText(Theme.formatCurrency(summary.averageOrderValue()));

            if (ordersRevenueValLbl != null) ordersRevenueValLbl.setText(Theme.formatCurrency(summary.ordersRevenue()));
            if (studentSalesValLbl != null) studentSalesValLbl.setText(Theme.formatCurrency(summary.verifiedStudentSales()));
            if (pendingRemittanceValLbl != null) pendingRemittanceValLbl.setText(Theme.formatCurrency(summary.pendingStudentSales()));
            if (totalOrdersValLbl != null) totalOrdersValLbl.setText(summary.totalOrders() + " orders");

            if (completedOrdersValLbl != null) completedOrdersValLbl.setText(String.valueOf(summary.completedOrders()));
            if (pendingOrdersValLbl != null) pendingOrdersValLbl.setText(String.valueOf(summary.pendingOrders()));
            if (cancelledOrdersValLbl != null) cancelledOrdersValLbl.setText(String.valueOf(summary.cancelledOrders()));
            if (fulfillmentRateValLbl != null) fulfillmentRateValLbl.setText(String.format("%.1f%%", summary.fulfillmentRate()));

            // Populate Top Products Table
            topProductsModel.setRowCount(0);
            List<TopProduct> topProducts = dashboardDao.getTopProducts(periodKey, 15);
            for (TopProduct tp : topProducts) {
                String rankDisplay = switch (tp.rank()) {
                    case 1 -> "🥇 #1";
                    case 2 -> "🥈 #2";
                    case 3 -> "🥉 #3";
                    default -> "   #" + tp.rank();
                };
                topProductsModel.addRow(new Object[]{
                        rankDisplay,
                        tp.name(),
                        tp.category(),
                        tp.unitsSold() + " sold",
                        Theme.formatCurrency(tp.revenue()),
                        tp.stockQuantity() + " units",
                        tp.stockStatus()
                });
            }

            // Populate Category Performance Table
            categorySalesModel.setRowCount(0);
            List<CategorySales> catSales = dashboardDao.getCategorySales(periodKey);
            for (CategorySales cs : catSales) {
                categorySalesModel.addRow(new Object[]{
                        cs.categoryName(),
                        cs.itemsSold() + " items",
                        Theme.formatCurrency(cs.revenue()),
                        String.format("%.1f%%", cs.percentShare())
                });
            }

            // Populate Top Customers Table
            topCustomersModel.setRowCount(0);
            List<TopCustomer> customers = dashboardDao.getTopCustomers(periodKey, 10);
            for (TopCustomer tc : customers) {
                String rankDisplay = switch (tc.rank()) {
                    case 1 -> "🥇 #1";
                    case 2 -> "🥈 #2";
                    case 3 -> "🥉 #3";
                    default -> "   #" + tc.rank();
                };
                topCustomersModel.addRow(new Object[]{
                        rankDisplay,
                        tc.studentName(),
                        tc.studentIdentifier(),
                        tc.ordersCount() + " orders",
                        Theme.formatCurrency(tc.totalSpent())
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load business analytics: " + ex.getMessage());
        }
    }

    private void showDetailedAuditDialog() {
        try {
            String reportText = dashboardDao.report();
            JTextArea area = new JTextArea(reportText, 22, 54);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            area.setBackground(Color.WHITE);
            area.setBorder(new EmptyBorder(12, 14, 12, 14));

            JPanel dialogPanel = new JPanel(new BorderLayout(0, 10));
            dialogPanel.add(new JScrollPane(area), BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            JButton copyBtn = Theme.createPrimaryButton("📋 Copy Statement to Clipboard");
            copyBtn.addActionListener(e -> {
                java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(reportText);
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
                JOptionPane.showMessageDialog(this, "Financial report successfully copied to clipboard!", "Report Copied", JOptionPane.INFORMATION_MESSAGE);
            });
            actions.add(copyBtn);
            dialogPanel.add(actions, BorderLayout.SOUTH);

            JOptionPane.showMessageDialog(this, dialogPanel, "Official Financial Statement & Audit", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 10. PROFILE VIEW
    // ==========================================
    private JPanel createProfileView() {
        JPanel view = new JPanel(new BorderLayout(0, 16));
        view.setBackground(Theme.SLATE_50);
        view.setBorder(new EmptyBorder(22, 26, 22, 26));

        view.add(Theme.createHeader("Security & Admin Profile", "Signed in as " + username + "  •  Update your administrative password"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = Theme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(440, 360));

        JLabel title = new JLabel("Change Password");
        title.setFont(Theme.FONT_TITLE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel desc = new JLabel("Passwords must contain at least 8 characters");
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.NAVY_700);
        desc.setAlignmentX(LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(20));

        JLabel curLbl = new JLabel("Current Password *");
        curLbl.setFont(Theme.FONT_BODY_BOLD);
        curLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPasswordField curPass = new JPasswordField();
        curPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        curPass.setAlignmentX(LEFT_ALIGNMENT);

        JLabel newLbl = new JLabel("New Password *");
        newLbl.setFont(Theme.FONT_BODY_BOLD);
        newLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPasswordField newPass = new JPasswordField();
        newPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        newPass.setAlignmentX(LEFT_ALIGNMENT);

        JLabel confirmLbl = new JLabel("Confirm New Password *");
        confirmLbl.setFont(Theme.FONT_BODY_BOLD);
        confirmLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPasswordField confirmPass = new JPasswordField();
        confirmPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        confirmPass.setAlignmentX(LEFT_ALIGNMENT);

        JButton saveBtn = Theme.createPrimaryButton("Update Password");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);

        saveBtn.addActionListener(e -> {
            String cur = new String(curPass.getPassword());
            String next = new String(newPass.getPassword());
            String confirm = new String(confirmPass.getPassword());

            if (cur.isEmpty() || next.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all password fields.", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!next.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "New password and confirmation do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                new AdminDao().changePassword(username, cur, next);
                JOptionPane.showMessageDialog(this, "Password successfully updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                curPass.setText("");
                newPass.setText("");
                confirmPass.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(curLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(curPass);
        card.add(Box.createVerticalStrut(12));
        card.add(newLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(newPass);
        card.add(Box.createVerticalStrut(12));
        card.add(confirmLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(confirmPass);
        card.add(Box.createVerticalStrut(22));
        card.add(saveBtn);

        center.add(card);
        view.add(center, BorderLayout.CENTER);
        return view;
    }
}
