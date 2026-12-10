
package com.yabo.domainsPool.kscloud.common;

public class KscClientException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public KscClientException(String message, Throwable t) {
        super(message, t);
    }

    /**
     * Creates a new KscClientException with the specified message.
     * 
     * @param message
     *            An error message describing why this exception was thrown.
     */
    public KscClientException(String message) {
        super(message);
    }

    public KscClientException(Throwable t) {
        super(t);
    }

    /**
     * Returns a hint as to whether it makes sense to retry upon this exception.
     * Default is true, but subclass may override.
     *
     * This method is internal to the SDK. Users should not depend on this method to decide
     * if an exception from an  service should be retried.
     */
    public boolean isRetryable() {
        return true;
    }
}
