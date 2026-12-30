package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.shared.Role;
import java.util.Set;

/** Exactly the roles a person holds from now on. */
record RolesRequest(Set<Role> roles) {}
