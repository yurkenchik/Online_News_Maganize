package com.onlinenewsmagazine.shared;

import java.util.UUID;

/** Identifies a person's account everywhere in the magazine (ARCHITECTURE.md §1, shared kernel). */
public record AccountId(UUID value) {}
