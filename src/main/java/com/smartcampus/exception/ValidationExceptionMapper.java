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
import java.util.logging.Logger;

@Provider
public class ValidationExceptionMapper
        implements ExceptionMapper<ValidationException> {

    private static final Logger LOG =
        Logger.getLogger(ValidationExceptionMapper.class.getName());

    @Override
    public Response toResponse(ValidationException ex) {
        LOG.warning("400 Validation: " + ex.getMessage());
        return Response
            .status(400)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                400,
                "Bad Request",
                ex.getMessage()
            ))
            .build();
    }
}
