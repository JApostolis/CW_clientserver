/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.exception;

/**
 *
 * @author lukej
 */

import com.smartcampus.model.ErrorResponse;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Catches every Throwable not handled by a more specific mapper.
 * Logs the full stack trace server-side (for ops/debugging)
 * but returns ONLY a generic message to the client —
 * never a raw stack trace, which would leak internal architecture.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG =
        Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Full detail logged server-side only
        LOG.log(Level.SEVERE,
            "Unhandled exception caught by GlobalExceptionMapper: "
            + ex.getClass().getName(), ex);

        // Client receives nothing useful to an attacker
        return Response
            .status(500)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                500,
                "Internal Server Error",
                "An unexpected error occurred. " +
                "Please contact the system administrator."
            ))
            .build();
    }
}
