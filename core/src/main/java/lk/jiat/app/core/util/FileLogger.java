package lk.jiat.app.core.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileLogger {

    private static final String LOG_FILE_PATH = "banking_audit.log";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    public static synchronized void log(String message) {
        try (FileWriter fw = new FileWriter(LOG_FILE_PATH, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(DATE_FORMAT.format(new Date()) + " - " + message);
        } catch (IOException e) {
            System.err.println("Error writing to audit log file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized void logError(String message) {
        try (FileWriter fw = new FileWriter(LOG_FILE_PATH, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(DATE_FORMAT.format(new Date()) + " - ERROR - " + message);
        } catch (IOException e) {
            System.err.println("Error writing to audit log file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
