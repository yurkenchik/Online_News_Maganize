package com.onlinenewsmagazine.shared;

/** What kind of refusal a domain error is; the edge turns it into a status code (system-design.md §7). */
public enum ErrorKind {
    NOT_VALID,
    NOT_SIGNED_IN,
    NOT_ALLOWED,
    NOT_FOUND,
    CONFLICT
}
