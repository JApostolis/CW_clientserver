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

/**
 * Triggered when a POST /sensors references a roomId
 * that does not exist in the system.
 * Returns HTTP 422 Unprocessable Entity.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {

    private static final Logger LOG =
        Logger.getLogger(LinkedResourceNotFoundExceptionMapper.class.getName());

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        LOG.warning("422 LinkedResourceNotFound: " + ex.getMessage());
        return Response
            .status(422)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                422,
                "Unprocessable Entity",
                ex.getMessage()
            ))
            .build();
    }
}