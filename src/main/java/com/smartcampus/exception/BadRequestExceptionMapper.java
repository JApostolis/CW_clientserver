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
import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class BadRequestExceptionMapper
        implements ExceptionMapper<BadRequestException> {

    @Override
    public Response toResponse(BadRequestException ex) {
        return Response
            .status(400)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                400,
                "Bad Request",
                ex.getMessage() != null
                    ? ex.getMessage()
                    : "The request body is malformed or missing required fields."
            ))
            .build();
    }
}
