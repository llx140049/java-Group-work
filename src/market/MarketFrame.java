package market;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * 商品主界面（组员2负责）。
 *
 * 负责：商品列表展示、搜索/分类筛选、商品详情弹窗、发布入口、
 * 刷新与自动刷新、退出登录等界面交互。
 */
public class MarketFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int AUTO_REFRESH_SECONDS = 15;
    private static final DateTimeFormatter CLOCK_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final UserService userService;
    private final GoodsService goodsService;
    private final User currentUser;

    private final GoodsTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private final JComboBox<String> categoryBox;
    private final AppButton detailButton;
    private final JLabel countLabel;
    private final JLabel refreshLabel;

    private final CardLayout listCards = new CardLayout();
    private final JPanel listCardPanel = new JPanel(listCards);

    private JLabel emptyTitle;
    private JLabel emptyHint;
    private AppButton emptyActionButton;
    private Runnable emptyAction;
    private Timer autoRefreshTimer;

    private boolean loading;
    private boolean resetting;
    private int requestSerial;
    private String pendingSelectionId;

    public MarketFrame(UserService userService, GoodsService goodsService, User currentUser) {
        super("校园二手市场 - " + displayName(currentUser));
        this.userService = userService;
        this.goodsService = goodsService;
        this.currentUser = currentUser;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(UiTheme.appIcon(48));
        setMinimumSize(new Dimension(1000, 660));
        setSize(1140, 760);
        setLocationRelativeTo(null);

        tableModel = new GoodsTableModel();
        table = new JTable(tableModel);
        searchField = new HintTextField("搜索商品名称或描述", 22);
        categoryBox = UiTheme.comboBox(buildCategoryItems());
        detailButton = UiTheme.secondaryButton("查看详情");
        countLabel = UiTheme.label("共 0 件商品", 12, Font.PLAIN, UiTheme.TEXT_MUTED);
        refreshLabel = UiTheme.label("准备加载...", 12, Font.PLAIN, UiTheme.TEXT_MUTED);

        configureTable();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        listCards.show(listCardPanel, "loading");
        autoRefreshTimer = new Timer(AUTO_REFRESH_SECONDS * 1000,
                e -> {
                    if (!loading && isShowing()) {
                        loadGoods(true);
                    }
                });
        autoRefreshTimer.setInitialDelay(AUTO_REFRESH_SECONDS * 1000);
        autoRefreshTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                loadGoods(false);
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (autoRefreshTimer != null) {
                    autoRefreshTimer.stop();
                }
            }
        });

        bindShortcuts();
    }

    private JComponent buildHeader() {
        GradientPanel header = new GradientPanel(new BorderLayout(),
                UiTheme.PRIMARY_DARK, UiTheme.PRIMARY);
        header.setBorder(new EmptyBorder(14, 28, 14, 28));
        header.setPreferredSize(new Dimension(0, 76));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setOpaque(false);

        JLabel logo = new JLabel(UiTheme.logoIcon(42, Color.WHITE, UiTheme.PRIMARY_DARK));
        logo.setAlignmentY(Component.CENTER_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = UiTheme.label("校园二手市场", 20, Font.BOLD, Color.WHITE);
        JLabel subtitle = UiTheme.label("发现身边的好物", 11, Font.PLAIN,
                new Color(255, 255, 255, 185));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);
        titles.setAlignmentY(Component.CENTER_ALIGNMENT);

        brand.add(logo);
        brand.add(Box.createHorizontalStrut(12));
        brand.add(titles);

        JPanel account = new JPanel();
        account.setLayout(new BoxLayout(account, BoxLayout.X_AXIS));
        account.setOpaque(false);

        JLabel userLabel = UiTheme.label("你好，" + displayName(currentUser), 13,
                Font.PLAIN, new Color(255, 255, 255, 235));
        userLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        AppButton logoutButton = UiTheme.headerButton("退出登录");
        logoutButton.setPreferredSize(new Dimension(100, 34));
        logoutButton.setMaximumSize(new Dimension(100, 34));
        logoutButton.setToolTipText("退出当前账号");
        logoutButton.addActionListener(e -> logout());
        logoutButton.setAlignmentY(Component.CENTER_ALIGNMENT);

        account.add(userLabel);
        account.add(Box.createHorizontalStrut(14));
        account.add(logoutButton);

        header.add(brand, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UiTheme.BACKGROUND);
        body.setBorder(new EmptyBorder(20, 28, 22, 28));
        body.add(buildFilterCard(), BorderLayout.NORTH);
        body.add(buildListCard(), BorderLayout.CENTER);
        return body;
    }

    private JComponent buildFilterCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(10, 0), UiTheme.SURFACE,
                18, UiTheme.BORDER);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        controls.setOpaque(false);

        searchField.setPreferredSize(new Dimension(270, 40));
        searchField.setToolTipText("按回车快速搜索");
        controls.add(searchField);

        AppButton searchButton = UiTheme.primaryButton("搜索");
        searchButton.setPreferredSize(new Dimension(82, 40));
        searchButton.setMaximumSize(new Dimension(82, 40));
        controls.add(searchButton);

        JLabel categoryLabel = UiTheme.label("分类", 13, Font.BOLD, UiTheme.TEXT);
        controls.add(categoryLabel);

        categoryBox.setPreferredSize(new Dimension(132, 40));
        categoryBox.setToolTipText("选择分类后自动筛选");
        controls.add(categoryBox);

        AppButton resetButton = UiTheme.secondaryButton("重置");
        resetButton.setPreferredSize(new Dimension(80, 40));
        resetButton.setMaximumSize(new Dimension(80, 40));
        resetButton.setToolTipText("清空关键词并恢复全部分类（全部）");
        controls.add(resetButton);

        AppButton refreshButton = UiTheme.secondaryButton("刷新");
        refreshButton.setPreferredSize(new Dimension(80, 40));
        refreshButton.setMaximumSize(new Dimension(80, 40));
        refreshButton.setToolTipText("重新读取商品文件（F5）");
        controls.add(refreshButton);

        JPanel publishWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        publishWrap.setOpaque(false);
        AppButton publishButton = UiTheme.primaryButton("+ 发布商品");
        publishButton.setPreferredSize(new Dimension(120, 40));
        publishButton.setMaximumSize(new Dimension(120, 40));
        publishButton.setToolTipText("发布一件校园闲置");
        publishWrap.add(publishButton);

        card.add(controls, BorderLayout.WEST);
        card.add(publishWrap, BorderLayout.EAST);

        searchField.addActionListener(e -> loadGoods(false));
        searchButton.addActionListener(e -> loadGoods(false));
        categoryBox.addActionListener(e -> {
            if (!resetting) {
                loadGoods(false);
            }
        });
        resetButton.addActionListener(e -> resetFilters());
        refreshButton.addActionListener(e -> loadGoods(false));
        publishButton.addActionListener(e -> openPublishDialog());
        return card;
    }

    private JComponent buildListCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), UiTheme.SURFACE,
                18, UiTheme.BORDER);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(12, 18, 9, 18));

        JPanel titleWrap = new JPanel();
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.X_AXIS));
        titleWrap.setOpaque(false);
        JLabel title = UiTheme.label("商品列表", 16, Font.BOLD, UiTheme.TEXT);
        title.setAlignmentY(Component.CENTER_ALIGNMENT);
        countLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        titleWrap.add(title);
        titleWrap.add(Box.createHorizontalStrut(10));
        titleWrap.add(countLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        refreshLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        right.add(refreshLabel);

        detailButton.setPreferredSize(new Dimension(96, 34));
        detailButton.setMaximumSize(new Dimension(96, 34));
        detailButton.setEnabled(false);
        detailButton.setToolTipText("选择商品后查看详情，也可以双击商品行");
        right.add(detailButton);
        detailButton.addActionListener(e -> openSelectedGoods());

        top.add(titleWrap, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setOpaque(false);
        contentWrap.setBorder(new EmptyBorder(0, 14, 12, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        UiTheme.styleScrollPane(scrollPane);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(UiTheme.SURFACE);

        listCardPanel.setOpaque(false);
        listCardPanel.add(scrollPane, "table");
        listCardPanel.add(buildEmptyPane(), "empty");
        listCardPanel.add(buildLoadingPane(), "loading");
        contentWrap.add(listCardPanel, BorderLayout.CENTER);
        card.add(contentWrap, BorderLayout.CENTER);
        return card;
    }

    private Component buildEmptyPane() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel artwork = new JLabel(UiTheme.emptyIcon(80));
        artwork.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyTitle = UiTheme.label("还没有商品", 17, Font.BOLD, UiTheme.TEXT);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyHint = UiTheme.label("", 13, Font.PLAIN, UiTheme.TEXT_MUTED);
        emptyHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyHint.setHorizontalAlignment(SwingConstants.CENTER);
        emptyActionButton = UiTheme.secondaryButton("清除筛选");
        emptyActionButton.setPreferredSize(new Dimension(116, 38));
        emptyActionButton.setMaximumSize(new Dimension(116, 38));
        emptyActionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyActionButton.addActionListener(e -> {
            if (emptyAction != null) {
                emptyAction.run();
            }
        });

        content.add(artwork);
        content.add(Box.createVerticalStrut(8));
        content.add(emptyTitle);
        content.add(Box.createVerticalStrut(6));
        content.add(emptyHint);
        content.add(Box.createVerticalStrut(14));
        content.add(emptyActionButton);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        panel.add(content, constraints);
        return panel;
    }

    private Component buildLoadingPane() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setBorderPainted(false);
        progress.setPreferredSize(new Dimension(180, 6));
        progress.setMaximumSize(new Dimension(180, 6));
        progress.setForeground(UiTheme.PRIMARY);
        progress.setBackground(UiTheme.PRIMARY_LIGHT);
        progress.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = UiTheme.label("正在加载商品...", 13, Font.PLAIN, UiTheme.TEXT_MUTED);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(progress);
        content.add(Box.createVerticalStrut(14));
        content.add(label);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        panel.add(content, constraints);
        return panel;
    }

    private void configureTable() {
        table.setFont(UiTheme.font(14, Font.PLAIN));
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(UiTheme.SURFACE);
        table.setForeground(UiTheme.TEXT);
        table.setSelectionBackground(UiTheme.PRIMARY_LIGHT);
        table.setSelectionForeground(UiTheme.TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(new TableRowSorter<>(tableModel));
        table.setFocusable(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setBackground(UiTheme.ROW_ALT);
        table.getTableHeader().setForeground(UiTheme.TEXT_MUTED);

        TableColumnModel columns = table.getColumnModel();
        columns.getColumn(0).setPreferredWidth(420);
        columns.getColumn(0).setMinWidth(200);
        columns.getColumn(1).setPreferredWidth(140);
        columns.getColumn(1).setMinWidth(90);
        columns.getColumn(2).setPreferredWidth(160);
        columns.getColumn(2).setMinWidth(90);
        columns.getColumn(3).setPreferredWidth(180);
        columns.getColumn(3).setMinWidth(80);

        columns.getColumn(0).setCellRenderer(new GoodsCellRenderer(0));
        columns.getColumn(1).setCellRenderer(new GoodsCellRenderer(1));
        columns.getColumn(2).setCellRenderer(new GoodsCellRenderer(2));
        columns.getColumn(3).setCellRenderer(new GoodsCellRenderer(3));

        for (int i = 0; i < columns.getColumnCount(); i++) {
            TableColumn column = columns.getColumn(i);
            column.setHeaderRenderer(new HeaderRenderer(
                    i == 1 ? SwingConstants.RIGHT : SwingConstants.LEFT));
        }

        table.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailButton();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        table.setRowSelectionInterval(row, row);
                        openSelectedGoods();
                    }
                }
            }
        });

        table.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "open-detail");
        table.getActionMap().put("open-detail", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                openSelectedGoods();
            }
        });
    }

    private void loadGoods(boolean fromTimer) {
        final String keyword = searchField.getText().trim();
        final String category = selectedCategory();
        final int token = ++requestSerial;
        final boolean hadData = tableModel.getRowCount() > 0;

        loading = true;
        detailButton.setEnabled(false);
        refreshLabel.setForeground(UiTheme.TEXT_MUTED);
        refreshLabel.setText("正在刷新...");
        if (!hadData && !fromTimer) {
            listCards.show(listCardPanel, "loading");
        }

        new SwingWorker<List<Goods>, Void>() {
            @Override
            protected List<Goods> doInBackground() throws IOException {
                return goodsService.search(keyword, category);
            }

            @Override
            protected void done() {
                if (token != requestSerial) {
                    return;
                }
                loading = false;
                if (!isDisplayable()) {
                    return;
                }
                try {
                    List<Goods> result = get();
                    String selectedId = pendingSelectionId != null
                            ? pendingSelectionId : selectedGoodsId();
                    pendingSelectionId = null;
                    tableModel.setGoods(result);
                    if (result.isEmpty()) {
                        showEmptyState(hasFilter(keyword, category));
                    } else {
                        listCards.show(listCardPanel, "table");
                        restoreSelection(selectedId);
                    }
                    updateCount(result.size(), hasFilter(keyword, category));
                    refreshLabel.setForeground(UiTheme.TEXT_MUTED);
                    refreshLabel.setText(AUTO_REFRESH_SECONDS + " 秒自动刷新 · 上次 "
                            + LocalTime.now().format(CLOCK_FORMAT));
                } catch (CancellationException ignored) {
                    // 正常取消，不提示。
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    refreshLabel.setForeground(UiTheme.DANGER);
                    refreshLabel.setText("加载已中断");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String detail = cause == null ? null : cause.getMessage();
                    if (detail == null || detail.trim().isEmpty()) {
                        detail = "无法读取商品数据，请检查 data 目录或稍后重试";
                    }
                    refreshLabel.setForeground(UiTheme.DANGER);
                    refreshLabel.setText("刷新失败 · 将自动重试");
                    if (tableModel.getRowCount() == 0) {
                        showErrorState(detail);
                    }
                    if (!fromTimer) {
                        UiTheme.showError(MarketFrame.this, "读取商品失败", detail);
                    }
                }
            }
        }.execute();
    }

    private void showEmptyState(boolean filtered) {
        emptyTitle.setText(filtered ? "没有找到匹配的商品" : "还没有商品");
        emptyHint.setText(filtered
                ? "试试更换关键词，或切换到“全部”分类。"
                : "点击“发布商品”，把第一件闲置挂上来吧。");
        if (filtered) {
            emptyActionButton.setText("清除筛选");
            emptyActionButton.setVisible(true);
            emptyAction = this::resetFilters;
        } else {
            emptyActionButton.setVisible(false);
            emptyAction = null;
        }
        emptyActionButton.getParent().revalidate();
        listCards.show(listCardPanel, "empty");
    }

    private void showErrorState(String detail) {
        emptyTitle.setText("商品数据加载失败");
        emptyHint.setText(detail);
        emptyActionButton.setText("重新加载");
        emptyActionButton.setVisible(true);
        emptyAction = () -> loadGoods(false);
        emptyActionButton.getParent().revalidate();
        listCards.show(listCardPanel, "empty");
    }

    private void updateCount(int count, boolean filtered) {
        countLabel.setText((filtered ? "找到 " : "共 ") + count + " 件商品");
    }

    private void restoreSelection(String goodsId) {
        if (goodsId == null) {
            return;
        }
        int modelRow = tableModel.indexOfId(goodsId);
        if (modelRow < 0) {
            return;
        }
        int viewRow = table.convertRowIndexToView(modelRow);
        if (viewRow >= 0) {
            table.setRowSelectionInterval(viewRow, viewRow);
            table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
        }
    }

    private String selectedGoodsId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            return null;
        }
        return tableModel.getGoodsAt(modelRow).getId();
    }

    private String selectedCategory() {
        Object selected = categoryBox.getSelectedItem();
        return selected == null ? GoodsService.ALL_CATEGORIES : selected.toString();
    }

    private boolean hasFilter(String keyword, String category) {
        return (keyword != null && !keyword.isEmpty())
                || (category != null && !GoodsService.ALL_CATEGORIES.equals(category));
    }

    private boolean hasActiveFilter() {
        return hasFilter(searchField.getText().trim(), selectedCategory());
    }

    private void resetFilters() {
        resetting = true;
        searchField.setText("");
        categoryBox.setSelectedIndex(0);
        resetting = false;
        loadGoods(false);
    }

    private void openSelectedGoods() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            return;
        }
        Goods goods = tableModel.getGoodsAt(modelRow);
        new GoodsDetailDialog(this, goods).setVisible(true);
    }

    private void openPublishDialog() {
        PublishGoodsDialog dialog = new PublishGoodsDialog(this, goodsService, currentUser);
        dialog.setVisible(true);
        Goods published = dialog.getPublishedGoods();
        if (published == null) {
            return;
        }
        if (hasActiveFilter()) {
            resetting = true;
            searchField.setText("");
            categoryBox.setSelectedIndex(0);
            resetting = false;
        }
        pendingSelectionId = published.getId();
        UiTheme.showInfo(this, "发布成功",
                "《" + published.getName() + "》已发布，列表已刷新。");
        loadGoods(false);
    }

    private void updateDetailButton() {
        detailButton.setEnabled(table.getSelectedRow() >= 0 && !loading);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要退出当前账号吗？", "退出登录",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        autoRefreshTimer.stop();
        dispose();
        new LoginFrame(userService, goodsService).setVisible(true);
    }

    private void bindShortcuts() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("F5"), "refresh-goods");
        getRootPane().getActionMap().put("refresh-goods", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                loadGoods(false);
            }
        });
    }

    private static String[] buildCategoryItems() {
        String[] items = new String[GoodsService.CATEGORIES.size() + 1];
        items[0] = GoodsService.ALL_CATEGORIES;
        for (int i = 0; i < GoodsService.CATEGORIES.size(); i++) {
            items[i + 1] = GoodsService.CATEGORIES.get(i);
        }
        return items;
    }

    private static String displayName(User user) {
        if (user != null && user.getNickname() != null
                && !user.getNickname().trim().isEmpty()) {
            return user.getNickname().trim();
        }
        return user == null ? "" : safe(user.getUsername());
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    /**
     * 表格单元格渲染：隔行底色、选中高亮、价格格式化。
     */
    private static final class GoodsCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        private final int type;

        GoodsCellRenderer(int type) {
            this.type = type;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int fontStyle = (type == 0 || type == 1) ? Font.BOLD : Font.PLAIN;
            int fontSize = (type == 0 || type == 1) ? 14 : 13;
            setFont(UiTheme.font(fontSize, fontStyle));
            setHorizontalAlignment(type == 1 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, type == 1 ? 12 : 14, 0, type == 1 ? 18 : 14));
            setIcon(null);
            setToolTipText(type == 0 && value != null ? value.toString() : null);

            if (isSelected) {
                setBackground(UiTheme.PRIMARY_LIGHT);
                setForeground(UiTheme.TEXT);
            } else {
                setBackground(row % 2 == 0 ? UiTheme.SURFACE : UiTheme.ROW_ALT);
                if (type == 0) {
                    setForeground(UiTheme.TEXT);
                } else if (type == 1) {
                    setForeground(UiTheme.PRICE);
                } else if (type == 2) {
                    setForeground(UiTheme.PRIMARY_DARK);
                } else {
                    setForeground(UiTheme.TEXT_MUTED);
                }
            }

            if (type == 1) {
                BigDecimal price = value instanceof BigDecimal ? (BigDecimal) value : null;
                setText(UiTheme.formatPrice(price));
            }
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        private final int alignment;

        HeaderRenderer(int alignment) {
            this.alignment = alignment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setOpaque(true);
            setBackground(UiTheme.ROW_ALT);
            setForeground(UiTheme.TEXT_MUTED);
            setFont(UiTheme.font(12, Font.BOLD));
            setHorizontalAlignment(alignment);
            setBorder(new EmptyBorder(11, 14, 11, 14));
            return this;
        }
    }
}
