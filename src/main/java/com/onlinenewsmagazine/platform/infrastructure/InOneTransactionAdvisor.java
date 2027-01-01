package com.onlinenewsmagazine.platform.infrastructure;

import com.onlinenewsmagazine.shared.InOneTransaction;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.transaction.interceptor.MatchAlwaysTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

/**
 * Opens a transaction around every method marked {@link InOneTransaction} and undoes it when the method fails. The
 * transaction manager is looked up at the first call, because advisors are created before ordinary beans.
 */
public final class InOneTransactionAdvisor extends DefaultPointcutAdvisor {

    private static final long serialVersionUID = 1L;

    public InOneTransactionAdvisor(BeanFactory beanFactory) {
        super(AnnotationMatchingPointcut.forMethodAnnotation(InOneTransaction.class), openingWith(beanFactory));
    }

    private static TransactionInterceptor openingWith(BeanFactory beanFactory) {
        TransactionInterceptor transactionInterceptor = new TransactionInterceptor();
        transactionInterceptor.setTransactionAttributeSource(new MatchAlwaysTransactionAttributeSource());
        transactionInterceptor.setBeanFactory(beanFactory);
        return transactionInterceptor;
    }
}
