package com.onlinenewsmagazine.shared;

import java.util.Map;

/**
 * The logging port: the domain and application log through it, never through a global logger (ARC-012).
 * Each entry is a short title plus its details, never with a secret (system-design.md §7).
 */
public interface OperationLog {

    void info(String title, Map<String, Object> body);

    void warning(String title, Map<String, Object> body);

    void error(String title, Map<String, Object> body);
}
