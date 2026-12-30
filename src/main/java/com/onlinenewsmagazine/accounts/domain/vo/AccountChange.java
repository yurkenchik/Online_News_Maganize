package com.onlinenewsmagazine.accounts.domain.vo;

import com.onlinenewsmagazine.accounts.domain.enums.AccountAction;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.shared.Role;
import com.onlinenewsmagazine.shared.StatusChange;
import java.util.Set;

/**
 * One history record of an account, with the roles held afterwards. An action that leaves the status alone has
 * the same status before and after. It never holds an email or a password (ACC-DEC-21).
 */
public record AccountChange(AccountAction action, StatusChange<AccountStatus> status, Set<Role> roles) {}
