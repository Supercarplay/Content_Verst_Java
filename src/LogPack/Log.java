package LogPack;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Log {
    private static final String logFile = "log.txt";
    private static final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static void writeLog(String level, String message) {
        try (PrintWriter logWriter = new PrintWriter(new FileWriter(logFile, true))) {
            LocalDateTime time = LocalDateTime.now();
            logWriter.printf("[%s] [%s] %s%n", time.format(timeFormat), level, message);
        } catch (IOException e) {
            IO.println("КРИТИЧЕСКАЯ ОШИБКА: Не удалось записать в лог-файл. " + e.getMessage());
        }
    }

    public static void logInfo(String message) {
        writeLog("INFO", message);
    }

    public static void logWarning(String message) {
        writeLog("WARNING", message);
    }

    public static void logError(String message) {
        writeLog("ERROR", message);
    }
}