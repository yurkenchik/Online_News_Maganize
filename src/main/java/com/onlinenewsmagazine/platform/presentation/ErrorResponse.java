package com.onlinenewsmagazine.platform.presentation;

import java.util.List;

/**
 * The body of every refusal: a stable code, a message a person understands, what to correct, and whether the same
 * request may succeed later (ARC-110, ARC-111).
 */
record ErrorResponse(String code, String message, List<String> details, boolean retryable) {}
