package org.slf4j;

public interface Logger {
    boolean isTraceEnabled();
    void trace(String msg, Object arg1, Object arg2);
    void info(String msg, Object arg1, Object arg2);
    void warn(String msg);
    void error(String msg);
    void error(String msg, Throwable t);
    void error(String msg, Object arg1, Object arg2);
}
