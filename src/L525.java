import content.WindowMain;
import db.*;
import service.ContentManager;
import LogPack.Log;

import javax.swing.*;

public class L525 {
    void main() {
        DatabaseMain db = new DatabaseMain();
        ContentManager manager = new ContentManager();
        Log.logInfo("Запуск приложения Content Verst.");

        new ServiceDB().loadAll(manager, db);
        Log.logInfo("контент-план закружен в память устройства");
        SwingUtilities.invokeLater(() -> {
                    new WindowMain(manager, db).setVisible(true);
                    Log.logInfo("Главное окно приложения открыто.");
        });
    }
}