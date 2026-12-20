package com.onlinenewsmagazine.shared;

import java.util.UUID;

/** Generates identities; injected, never called ambiently (ARC-124). */
public interface IdGenerator {

    UUID newId();
}
