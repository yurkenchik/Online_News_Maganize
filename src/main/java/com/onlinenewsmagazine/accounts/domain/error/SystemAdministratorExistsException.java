package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The environment already has its System Administrator, so the seeder leaves everything as it is (ACC-DEC-22). */
public final class SystemAdministratorExistsException extends DomainException {

    public SystemAdministratorExistsException() {
        super(
                "accounts.system-administrator-exists",
                ErrorKind.CONFLICT,
                "There is already a System Administrator. Nothing was changed.");
    }
}
