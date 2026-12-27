package com.onlinenewsmagazine.platform.presentation;

import java.util.List;

/** The body of every refusal: a stable code, a message a person understands, and what to correct. */
record ErrorAnswer(String code, String message, List<String> details) {}
