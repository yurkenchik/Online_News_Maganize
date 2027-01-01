package com.onlinenewsmagazine.accounts.presentation;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.onlinenewsmagazine.shared.Role;
import java.util.Set;

/** Exactly the roles a person holds from now on. */
record RolesRequest(@JsonSetter(contentNulls = Nulls.FAIL) Set<Role> roles) {}
