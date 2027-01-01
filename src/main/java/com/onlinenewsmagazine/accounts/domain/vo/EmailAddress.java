package com.onlinenewsmagazine.accounts.domain.vo;

import com.onlinenewsmagazine.accounts.domain.error.EmailNotValidException;
import java.util.regex.Pattern;

/** A well-formed email, kept and compared exactly as written (ACC-DEC-03). */
public record EmailAddress(String value) {

    private static final Pattern WELL_FORMED = Pattern.compile("[^\\s@]+@[^\\s@.]+(\\.[^\\s@.]+)+");
    private static final int LONGEST = 254;

    public EmailAddress {
        if (value == null
                || value.length() > LONGEST
                || !WELL_FORMED.matcher(value).matches()) {
            throw new EmailNotValidException();
        }
    }
}
