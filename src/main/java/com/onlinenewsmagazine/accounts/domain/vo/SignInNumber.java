package com.onlinenewsmagazine.accounts.domain.vo;

/** Counts a person's passwords: a token issued under an older number is refused (ACC-DEC-25). It only goes up. */
public record SignInNumber(long value) {

    public static final SignInNumber FIRST = new SignInNumber(1);

    public SignInNumber {
        if (value < 1) {
            throw new IllegalArgumentException("A sign-in number starts at 1, not " + value);
        }
    }

    public SignInNumber next() {
        return new SignInNumber(value + 1);
    }
}
