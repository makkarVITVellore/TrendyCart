package com.trendycart.ecom_order_service.exceptions;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;

public class CustomClientSideException extends RuntimeException{

    private final HttpStatusCode statusCode;
    private final HttpHeaders headers;

    public CustomClientSideException(HttpStatusCode statusCode, HttpHeaders headers) {
        super("HTTP Error: " + statusCode);
        this.statusCode = statusCode;
        this.headers = headers;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }

    public HttpHeaders getHeaders() {
        return headers;
    }
}
