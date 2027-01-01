package com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql;

import com.onlinenewsmagazine.shared.Role;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** How a set of roles is kept in one text column. */
final class RolesColumn {

    private RolesColumn() {}

    static String write(Set<Role> roles) {
        return roles.stream().map(Role::name).sorted().collect(Collectors.joining(","));
    }

    static Set<Role> read(String column) {
        return Arrays.stream(column.split(","))
                .filter(name -> !name.isEmpty())
                .map(Role::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}
