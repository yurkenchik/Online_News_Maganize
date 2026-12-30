package com.onlinenewsmagazine.platform.application.published;

/** Signs the token the edge check accepts for 24 hours. Its format is known to platform alone (ACC-DEC-28). */
public interface SignInTokenSigner {

    String sign(SignInToken token);
}
