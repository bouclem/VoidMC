package com.voidmc.loader;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple logger for VoidMC. Replaces raw System.out usage.
 */
public class VoidLogger {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String prefix;

    public VoidLogger(String prefix) {
        this.prefix = prefix;
    }

    public void info(String message) {
        log("INFO", message);
    }

    public void warn(String message) {
        log("WARN", message);
    }

    public void error(String message) {
        log("ERROR", message);
    }

    public void error(String message, Throwable t) {
        log("ERROR", message);
        t.printStackTrace(System.err);
    }

    private void log(String level, String message) {
        String time = LocalTime.now().format(TIME_FMT);
        System.out.println("[" + time + "] [" + prefix + "/" + level + "] " + message);
    }
}
