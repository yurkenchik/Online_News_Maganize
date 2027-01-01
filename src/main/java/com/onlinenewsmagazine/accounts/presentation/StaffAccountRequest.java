package com.onlinenewsmagazine.accounts.presentation;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.onlinenewsmagazine.shared.Role;
import java.util.Set;

/** A staff account as an Administrator describes it; it never shows itself in a log. */
record StaffAccountRequest(String email, String password, @JsonSetter(contentNulls = Nulls.FAIL) Set<Role> roles) {

    StaffAccountRequest {
        roles = roles == null ? Set.of() : roles;
    }

    @Override
    public String toString() {
        return "StaffAccountRequest[hidden]";
    }
}
