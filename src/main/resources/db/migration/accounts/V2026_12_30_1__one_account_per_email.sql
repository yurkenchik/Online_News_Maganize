-- Holds even when two people sign up with one email at the same moment. A deleted account has no email.
CREATE UNIQUE INDEX account_email_once ON accounts.account (email);
