package com.onlinenewsmagazine.accounts.domain.vo;

import com.onlinenewsmagazine.accounts.domain.error.PasswordNotAcceptedException;
import java.util.List;

/** A password that passed the rule; no other kind can be saved. It never shows itself in a log. */
public record NewPassword(String value) {

    public NewPassword {
        if (value == null || value.isEmpty()) {
            throw new PasswordNotAcceptedException(List.of("a password is needed"));
        }
    }

    @Override
    public String toString() {
        return "NewPassword[hidden]";
    }
}
