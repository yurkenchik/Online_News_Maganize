package com.onlinenewsmagazine.platform.application.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** A blocked person sees only the reason, whatever they ask for (NEWS-BR-11). */
public final class BlockedAtTheEdgeException extends DomainException {

    public BlockedAtTheEdgeException(String reason) {
        super("blocked", ErrorKind.NOT_ALLOWED, reason);
    }
}
