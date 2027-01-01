package com.onlinenewsmagazine.accounts.application.command;

import com.onlinenewsmagazine.shared.Actor;

/** The password a person chose for their own account; it never shows itself in a log. */
public record ChangePasswordCommand(String newPassword, Actor actor) {

    @Override
    public String toString() {
        return "ChangePasswordCommand[hidden]";
    }
}
