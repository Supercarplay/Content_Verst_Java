package content.GUI;

import service.Content.ContentElement;
import service.Content.MediaPost;
import service.ContentManager;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PostTableModel extends AbstractTableModel {
    private final ContentManager manager;

    private List<ContentElement> rows = new ArrayList<>();

    private LocalDate dateFrom;
    private LocalDate dateTo;

    private final String[] columns = {"Дата и время", "Название", "Описание", "Текст", "Сценарий", "Вид медиа", "", ""};

    public PostTableModel(ContentManager manager, int status) {
        this.manager = manager;
        refresh(status);
    }

    public void refresh(int status) {
        List<ContentElement> source;
        if (status == 0) {
            source = manager.getNoPublished();
        } else if (status == 1) {
            source = manager.getPublished();
        } else {
            source = new ArrayList<>();
        }

        rows = new ArrayList<>();

        for (ContentElement post : source) {
            if (matchesDateRange(post)) {
                rows.add(post);
            }
        }

        fireTableDataChanged();
    }

    public void setDateRange(LocalDate dateFrom, LocalDate dateTo) {
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    public void clearDateRange() {
        dateFrom = null;
        dateTo = null;
    }

    private boolean matchesDateRange(ContentElement post) {
        if (dateFrom == null && dateTo == null) {
            return true;
        }
        if (post == null || post.getDateTime() == null) {
            return false;
        }
        LocalDate postDate = post.getDateTime().toLocalDate();
        if (dateFrom != null && postDate.isBefore(dateFrom)) {
            return false;
        }
        return dateTo == null || !postDate.isAfter(dateTo);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        ContentElement post = rows.get(row);

        return switch (column) {
            case 0 -> post.getDate() + " " + post.getTime();
            case 1 -> post.getName();
            case 2 -> post.getAbout();
            case 3 -> post.getText();
            case 4 -> {
                if (post instanceof MediaPost mediaPost) {
                    yield mediaPost.getScript();
                }
                yield "";
            }
            case 5 -> post instanceof MediaPost
                    ? "Медиа"
                    : "Текст";
            default -> null;
        };
    }

    public ContentElement getRowAt(int row) {
        return rows.get(row);
    }
}