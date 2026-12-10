package com.yabo.util;

import java.net.URI;

import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;

public class CustomerHttpDelete extends HttpEntityEnclosingRequestBase {

	public final static String METHOD_NAME = "DELETE";

    public CustomerHttpDelete() {
        super();
    }

    public CustomerHttpDelete(final URI uri) {
        super();
        setURI(uri);
    }

    /**
     * @throws IllegalArgumentException if the uri is invalid.
     */
    public CustomerHttpDelete(final String uri) {
        super();
        setURI(URI.create(uri));
    }

    @Override
    public String getMethod() {
        return METHOD_NAME;
    }

}
