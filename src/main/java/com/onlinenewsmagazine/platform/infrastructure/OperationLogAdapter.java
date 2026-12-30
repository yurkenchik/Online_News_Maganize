package com.onlinenewsmagazine.platform.infrastructure;

import com.onlinenewsmagazine.shared.OperationLog;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Writes ordinary log lines (NEWS-DEC-75). */
public final class OperationLogAdapter implements OperationLog {

    private static final Logger LOG = LoggerFactory.getLogger("com.onlinenewsmagazine.operations");

    @Override
    public void info(String title, Map<String, Object> body) {
        LOG.info("{} {}", title, body);
    }

    @Override
    public void warning(String title, Map<String, Object> body) {
        LOG.warn("{} {}", title, body);
    }

    @Override
    public void error(String title, Map<String, Object> body) {
        LOG.error("{} {}", title, body);
    }
}
