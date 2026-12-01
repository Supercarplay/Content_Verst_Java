package content.GUI;

import LogPack.Log;
import service.Content.ContentElement;
import service.Content.MediaPost;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class CreatePostForm extends JPanel {
    private final CreatePostService createPostService;
    private final Runnable onClose;

    private final JTextArea nameArea = createTextArea();
    private final JTextArea aboutArea = createTextArea();
    private final JTextArea textArea = createTextArea();
    private final JTextArea scriptArea = createTextArea();

    private ContentElement editingPost;

    private final JSpinner dateSpinner = createDateSpinner("dd.MM.yyyy", Calendar.DAY_OF_MONTH);
    private final JSpinner timeSpinner = createDateSpinner("HH:mm", Calendar.MINUTE);

    private final JComboBox<String> mediaTypeBox = new JComboBox<>(
            new String[]{"Ничего", "Фото", "Видео"}
    );

    private final JCheckBox archiveCheckBox = new JCheckBox("Отправить в архив");

    private final JCheckBox approvedCheckBox = new JCheckBox("Пост согласован");

    private final JButton addFileButton =  new JButton("Добавить файл");

    private final JLabel fileLinkLabel = new JLabel("Файл не выбран");

    private String fileUrl = "";

    public CreatePostForm(CreatePostService createPostService, Runnable onClose) {
        this.createPostService = createPostService;
        this.onClose = onClose;

        mediaTypeBox.setLightWeightPopupEnabled(false);

        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(950, 400));

        JPanel columnsPanel = new JPanel(
                new GridLayout(1, 4, 15, 0)
        );

        columnsPanel.add(createNameColumn());
        columnsPanel.add(createAboutColumn());
        columnsPanel.add(createTextColumn());
        columnsPanel.add(createScriptColumn());

        JPanel bottomControlsPanel = new JPanel(new BorderLayout());
        bottomControlsPanel.add(
                createFilePanel(),
                BorderLayout.WEST
        );
        bottomControlsPanel.add(
                createCheckBoxPanel(),
                BorderLayout.EAST
        );

        JPanel centerPanel = new JPanel(new BorderLayout(0, 25));
        centerPanel.add(columnsPanel, BorderLayout.CENTER);
        centerPanel.add(bottomControlsPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Сохранить");
        JButton closeButton = new JButton("Закрыть");

        saveButton.addActionListener(e -> savePost());

        closeButton.addActionListener(e -> {
            clearForm();
            onClose.run();
        });

        addFileButton.addActionListener(e -> selectFile());

        JPanel savePanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        savePanel.add(saveButton);
        savePanel.add(closeButton);

        add(savePanel, BorderLayout.SOUTH);
    }

    private void savePost() {
        try {
            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("dd.MM.yyyy");

            SimpleDateFormat timeFormat =
                    new SimpleDateFormat("HH:mm");

            Date dateValue = (Date) dateSpinner.getValue();
            Date timeValue = (Date) timeSpinner.getValue();

            String date = dateFormat.format(dateValue);
            String time = timeFormat.format(timeValue);

            String name = nameArea.getText().trim();
            String about = aboutArea.getText().trim();
            String text = textArea.getText().trim();
            String script = scriptArea.getText().trim();

            String viewMedia =
                    (String) mediaTypeBox.getSelectedItem();

            boolean archive = archiveCheckBox.isSelected();
            boolean approved = approvedCheckBox.isSelected();

            if (editingPost == null) {
                createPostService.createPost(date, time, name, about, text, script, viewMedia, fileUrl, archive, approved);
            } else {
                createPostService.updatePost(editingPost, date, time, name, about, text, script, viewMedia, fileUrl, archive, approved
                );
            }

            clearForm();
            onClose.run();
        } catch (RuntimeException exception) {
            Log.logError("Ошибка при сохранении поста: "+ exception.getClass().getSimpleName() + ": " + exception.getMessage()
            );

            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "Не удалось сохранить пост.";
            }

            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Выберите файл");

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            fileUrl = selectedFile.toURI().toString();

            fileLinkLabel.setText(selectedFile.getName());
            fileLinkLabel.setToolTipText(
                    selectedFile.getAbsolutePath()
            );
        }
    }

    private JPanel createNameColumn() {
        JPanel panel = createColumn();

        addTextBlock(panel, "Название", nameArea, 70);

        panel.add(Box.createVerticalStrut(20));

        JLabel dateLabel = new JLabel(
                "Выберите дату",
                SwingConstants.CENTER
        );
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(dateLabel);

        panel.add(Box.createVerticalStrut(10));

        JPanel dateTimePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0)
        );

        dateTimePanel.add(dateSpinner);
        dateTimePanel.add(timeSpinner);
        dateTimePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(dateTimePanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createAboutColumn() {
        JPanel panel = createColumn();

        addTextBlock(panel, "Описание", aboutArea, 70);

        panel.add(Box.createVerticalStrut(20));

        JLabel mediaLabel = new JLabel(
                "Вид медиа",
                SwingConstants.CENTER
        );
        mediaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(mediaLabel);

        panel.add(Box.createVerticalStrut(10));

        JPanel mediaPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        mediaPanel.add(mediaTypeBox);
        mediaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(mediaPanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createTextColumn() {
        JPanel panel = createColumn();

        addTextBlock(panel, "Текст", textArea, 180);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createScriptColumn() {
        JPanel panel = createColumn();

        addTextBlock(panel, "Сценарий", scriptArea, 180);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createFilePanel() {
        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        panel.add(addFileButton);
        panel.add(fileLinkLabel);

        return panel;
    }

    private JPanel createCheckBoxPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        archiveCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        approvedCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(archiveCheckBox);
        panel.add(Box.createVerticalStrut(5));
        panel.add(approvedCheckBox);

        return panel;
    }

    private static JPanel createColumn() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private static void addTextBlock(
            JPanel column,
            String title,
            JTextArea textArea,
            int height
    ) {
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JScrollPane scrollPane =
                createTextScrollPane(textArea, height);

        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        column.add(label);
        column.add(Box.createVerticalStrut(10));
        column.add(scrollPane);
    }

    private static JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setColumns(18);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        return area;
    }

    private static JScrollPane createTextScrollPane(
            JTextArea textArea,
            int height
    ) {
        JScrollPane scrollPane = new JScrollPane(textArea);

        scrollPane.setPreferredSize(new Dimension(180, height));
        scrollPane.setMinimumSize(new Dimension(100, height));
        scrollPane.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, height)
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        return scrollPane;
    }

    private static JSpinner createDateSpinner(
            String pattern,
            int calendarField
    ) {
        SpinnerDateModel model = new SpinnerDateModel(
                new Date(),
                null,
                null,
                calendarField
        );

        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(
                new JSpinner.DateEditor(spinner, pattern)
        );

        return spinner;
    }

    public void clearForm() {
        nameArea.setText("");
        aboutArea.setText("");
        textArea.setText("");
        scriptArea.setText("");

        dateSpinner.setValue(new Date());
        timeSpinner.setValue(new Date());

        mediaTypeBox.setSelectedIndex(0);

        archiveCheckBox.setSelected(false);
        approvedCheckBox.setSelected(false);

        fileUrl = "";
        fileLinkLabel.setText("Файл не выбран");
        fileLinkLabel.setToolTipText(null);

        editingPost = null;
        mediaTypeBox.setEnabled(true);
    }

    public void fillForm(ContentElement post) {
        clearForm();

        editingPost = post;

        nameArea.setText(nullToEmpty(post.getName()));
        aboutArea.setText(nullToEmpty(post.getAbout()));
        textArea.setText(nullToEmpty(post.getText()));

        dateSpinner.setValue(parseDate(post.getDate()));
        timeSpinner.setValue(parseTime(post.getTime()));

        archiveCheckBox.setSelected(post.isPublished());
        approvedCheckBox.setSelected(post.isApproved());

        if (post instanceof MediaPost mediaPost) {
            mediaTypeBox.setSelectedItem(mediaPost.getViewMedia());
            scriptArea.setText(nullToEmpty(mediaPost.getScript()));

            fileUrl = nullToEmpty(mediaPost.getURL()).trim();

            if (fileUrl.isEmpty()) {
                fileLinkLabel.setText("Файл не выбран");
                fileLinkLabel.setToolTipText(null);
            } else {
                fileLinkLabel.setText("Файл выбран");
                fileLinkLabel.setToolTipText(fileUrl);
            }
        } else {
            mediaTypeBox.setSelectedItem("Ничего");
            scriptArea.setText("");

            fileUrl = "";
            fileLinkLabel.setText("Файл не выбран");
            fileLinkLabel.setToolTipText(null);
        }

        mediaTypeBox.setEnabled(false);
    }
    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static Date parseDate(String value) {
        LocalDate localDate = LocalDate.parse(value);

        return Date.from(
                localDate.atStartOfDay()
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );
    }

    private static Date parseTime(String value) {
        LocalTime localTime = LocalTime.parse(value);

        return Date.from(
                localTime.atDate(LocalDate.now())
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );
    }

    public void prepareForCreate() {
        clearForm();
        mediaTypeBox.setEnabled(true);
    }
}