package com.domaszekkk.medicalclinicappointments.config;

import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;

public class AppointmentsErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() >= 500) {
            return new RetryableException(response.status(), "Server error - retrying",
                    response.request().httpMethod(), (Long) null, response.request());
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}