package content;

import content.GUI.*;
import db.*;
import service.*;
import service.Content.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class WindowMain extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel mainPanel;
    private JPanel topPanel;

    private MainTable mainTable;
    private ArchiveTable archiveTable;

    private OverlayPanel createPostOverlay;
    private CreatePostForm postForm;

    private final JSpinner dateFromSpinner = createDateSpinner();
    private final JSpinner dateToSpinner = createDateSpinner();

    public WindowMain(ContentManager manager, DatabaseMain db) {
        setTitle("Content Verst");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        JButton archiveBtn = new JButton("Архив");
        archiveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (archiveBtn.getText().equals("Архив")) {
                    archiveBtn.setText("Выйти из архива");
                    cardLayout.show(contentPanel, "archive");
                } else {
                    archiveBtn.setText("Архив");
                    cardLayout.show(contentPanel, "main");
                }

                refreshTables();
            }
        });

        JButton addPostBtn = new JButton("Добавить пост");
        addPostBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                postForm.prepareForCreate();
                createPostOverlay.setVisible(true);
                createPostOverlay.revalidate();
                createPostOverlay.repaint();
            }
        });

        JButton updateBtn = new JButton("UPD");
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                manager.clear();
                new ServiceDB().loadAll(manager, db);
                refreshTables();
            }
        });

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        rightPanel.add(updateBtn);

        JPanel centerPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );
        centerPanel.add(addPostBtn);

        topPanel.add(archiveBtn, BorderLayout.WEST);
        topPanel.add(centerPanel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

        topPanel.add(
                createDateFilterPanel(),
                BorderLayout.SOUTH
        );

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        mainTable = new MainTable(manager);
        archiveTable = new ArchiveTable(manager);

        contentPanel.add(mainTable, "main");
        contentPanel.add(archiveTable, "archive");

        ServiceDB serviceDB = new ServiceDB();

        CreatePostService createPostService =
                new CreatePostService(
                        manager,
                        serviceDB,
                        db
                );

        postForm = new CreatePostForm(
                createPostService,
                () -> {
                    createPostOverlay.setVisible(false);
                    refreshTables();
                }
        );

        createPostOverlay = new OverlayPanel(postForm);

        setGlassPane(createPostOverlay);
        createPostOverlay.setVisible(false);

        mainTable.setOnEdit(this::openEditPostForm);
        archiveTable.setOnEdit(this::openEditPostForm);

        mainTable.setOnDataChanged(this::refreshTables);
        archiveTable.setOnDataChanged(this::refreshTables);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        cardLayout.show(contentPanel, "main");

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                refreshTables();
            }
        });
    }

    private JPanel createDateFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));

        JLabel fromLabel = new JLabel("С:");
        JLabel toLabel = new JLabel("По:");

        JButton applyFilterButton = new JButton("Найти");
        JButton clearFilterButton = new JButton("Сбросить");

        applyFilterButton.addActionListener(e -> applyDateFilter());

        clearFilterButton.addActionListener(e -> clearDateFilter());

        filterPanel.add(fromLabel);
        filterPanel.add(dateFromSpinner);

        filterPanel.add(toLabel);
        filterPanel.add(dateToSpinner);

        filterPanel.add(applyFilterButton);
        filterPanel.add(clearFilterButton);

        return filterPanel;
    }

    private void applyDateFilter() {
        LocalDate dateFrom = getDateFromSpinner(dateFromSpinner);
        LocalDate dateTo = getDateFromSpinner(dateToSpinner);

        if (dateFrom.isAfter(dateTo)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Начальная дата не может быть позже конечной.",
                    "Некорректный диапазон",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        mainTable.setDateRange(dateFrom, dateTo);
        archiveTable.setDateRange(dateFrom, dateTo);
    }

    private void clearDateFilter() {
        mainTable.clearDateRange();
        archiveTable.clearDateRange();
    }

    private static JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd.MM.yyyy"));
        spinner.setPreferredSize(new Dimension(110, 25));

        return spinner;
    }

    private static LocalDate getDateFromSpinner(JSpinner spinner) {
        Date value = (Date) spinner.getValue();
        return value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void refreshTables() {
        if (mainTable != null) {
            mainTable.refresh();
        }

        if (archiveTable != null) {
            archiveTable.refresh();
        }
    }

    private void openEditPostForm(ContentElement post) {
        if (post == null) {
            return;
        }

        postForm.fillForm(post);

        createPostOverlay.setVisible(true);
        createPostOverlay.revalidate();
        createPostOverlay.repaint();
    }
}