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
 * Triggered when a DELETE /rooms/{id} is attempted
 * while the room still has sensors assigned to it.
 * Returns HTTP 409 Conflict.
 */
@Provider
public class RoomNotEmptyExceptionMapper
        implements ExceptionMapper<RoomNotEmptyException> {

    private static final Logger LOG =
        Logger.getLogger(RoomNotEmptyExceptionMapper.class.getName());

    @Override
    public Response toResponse(RoomNotEmptyException ex) {
        LOG.warning("409 RoomNotEmpty: " + ex.getMessage());
        return Response
            .status(409)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                409,
                "Conflict",
                ex.getMessage()
            ))
            .build();
    }
}
