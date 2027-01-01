package com.onlinenewsmagazine.accounts.domain.vo;

import com.onlinenewsmagazine.accounts.domain.error.PasswordNotAcceptedException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/** ACC-BR-03: a password that passed the one rule; no other kind can be saved. It never shows itself in a log. */
public record NewPassword(String value) {

    private static final int SHORTEST = 10;

    public NewPassword {
        List<String> broken = brokenPartsOf(value == null ? "" : value);
        if (!broken.isEmpty()) {
            throw new PasswordNotAcceptedException(broken);
        }
    }

    private static List<String> brokenPartsOf(String password) {
        List<String> broken = new ArrayList<>();
        if (password.codePointCount(0, password.length()) < SHORTEST) {
            broken.add("at least 10 characters");
        }
        if (!has(password, symbol -> Character.isUpperCase(symbol) && isLatin(symbol))) {
            broken.add("at least one capital letter");
        }
        if (!has(password, Character::isDigit)) {
            broken.add("at least one digit");
        }
        if (!has(password, NewPassword::isSpecial)) {
            broken.add("at least one special character");
        }
        if (has(password, symbol -> Character.isLetter(symbol) && !isLatin(symbol))) {
            broken.add("only letters of the Latin alphabet");
        }
        return broken;
    }

    private static boolean has(String password, IntPredicate wanted) {
        return password.codePoints().anyMatch(wanted);
    }

    private static boolean isLatin(int symbol) {
        return Character.UnicodeScript.of(symbol) == Character.UnicodeScript.LATIN;
    }

    /** ACC-DEC-24: any visible symbol that is neither a letter nor a digit; a space is not one. */
    private static boolean isSpecial(int symbol) {
        return !Character.isLetterOrDigit(symbol)
                && !Character.isWhitespace(symbol)
                && !Character.isSpaceChar(symbol)
                && !Character.isISOControl(symbol)
                && Character.getType(symbol) != Character.FORMAT;
    }

    @Override
    public String toString() {
        return "NewPassword[hidden]";
    }
}
