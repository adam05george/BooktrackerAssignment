package org.slf4j;

public class LoggerFactory {
    public static Logger getLogger(Class<?> cls) {
        return new Logger() {
            @Override
            public boolean isTraceEnabled() {
                return false;
            }

            @Override
            public void trace(String msg, Object arg1, Object arg2) {
                // No-op
            }

            @Override
            public void info(String msg, Object arg1, Object arg2) {
                // No-op
            }

            @Override
            public void warn(String msg) {
                System.err.println("[SLF4J WARN] " + msg);
            }

            @Override
            public void error(String msg) {
                System.err.println("[SLF4J ERROR] " + msg);
            }

            @Override
            public void error(String msg, Throwable t) {
                System.err.println("[SLF4J ERROR] " + msg);
                if (t != null) t.printStackTrace(System.err);
            }

            @Override
            public void error(String msg, Object arg1, Object arg2) {
                System.err.println("[SLF4J ERROR] " + msg + " " + arg1 + " " + arg2);
            }
        };
    }
}
