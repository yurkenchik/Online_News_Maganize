package com.onlinenewsmagazine.platform.application.result;

/** The decision about a request, and whether the browser's block mark has done its job (ACC-DEC-16). */
public record EdgeOutcome(EdgeDecision decision, boolean blockEnded) {}
