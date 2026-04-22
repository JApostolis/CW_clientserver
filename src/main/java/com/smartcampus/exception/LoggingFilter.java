/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.exception;

/**
 *
 * @author lukej
 */

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Implements both ContainerRequestFilter and ContainerResponseFilter
 * to log every incoming request and every outgoing response.
 *
 * A unique X-Request-ID header is injected into the request context
 * so that the request and response log lines can be correlated in
 * server logs even under concurrent traffic.
 */
@Provider
public class LoggingFilter
        implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOG =
        Logger.getLogger(LoggingFilter.class.getName());

    private static final String REQUEST_ID_KEY = "X-Request-ID";

    @Override
    public void filter(ContainerRequestContext requestContext)
            throws IOException {

        String requestId = UUID.randomUUID().toString().substring(0, 8);
        // Store on the context so the response filter can read it
        requestContext.setProperty(REQUEST_ID_KEY, requestId);

        LOG.info(String.format(
            "[%s] >>> REQUEST  | %-6s | %s",
            requestId,
            requestContext.getMethod(),
            requestContext.getUriInfo().getAbsolutePath()
        ));

        // Log query parameters if any are present
        String query = requestContext.getUriInfo()
                           .getRequestUri().getQuery();
        if (query != null && !query.isEmpty()) {
            LOG.info(String.format(
                "[%s]             | query: %s", requestId, query
            ));
        }
    }

    @Override
    public void filter(ContainerRequestContext  requestContext,
                       ContainerResponseContext responseContext)
            throws IOException {

        String requestId = (String) requestContext.getProperty(REQUEST_ID_KEY);
        if (requestId == null) requestId = "--------";

        int status = responseContext.getStatus();
        String level = status >= 500 ? "SEVERE"
                     : status >= 400 ? "WARNING"
                     : "OK";

        LOG.info(String.format(
            "[%s] <<< RESPONSE | %-6s | HTTP %d | %s | %s",
            requestId,
            requestContext.getMethod(),
            status,
            level,
            requestContext.getUriInfo().getAbsolutePath()
        ));
    }
}
