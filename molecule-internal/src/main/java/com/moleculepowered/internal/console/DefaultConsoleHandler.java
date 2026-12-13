package com.moleculepowered.internal.console;

import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.StreamHandler;

/**
 * Default handler for {@link DefaultConsole}: writes {@link Level#INFO} and below to
 * {@link System#out} and anything at {@link Level#WARNING} or above to {@link System#err},
 * matching typical logging conventions.
 */
public final class DefaultConsoleHandler extends StreamHandler
{
    private final StreamHandler errHandler;

    public DefaultConsoleHandler() {
        super(System.out, new SimpleFormatter());
        this.errHandler = new StreamHandler(System.err, new SimpleFormatter());
    }

    @Override
    public synchronized void publish(LogRecord record) {
        if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
            errHandler.publish(record);
            errHandler.flush();
        } else {
            super.publish(record);
            flush(); // StreamHandler buffers, so flush after every record
        }
    }

    @Override
    public void close() {
        flush(); // don't close System.out
        errHandler.flush();
    }

    private static final class SimpleFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            return formatMessage(record) + System.lineSeparator();
        }
    }
}
