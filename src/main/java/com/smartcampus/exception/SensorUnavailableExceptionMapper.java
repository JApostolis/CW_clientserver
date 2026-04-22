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
 * Triggered when a POST /sensors/{id}/readings is attempted
 * on a sensor whose status is MAINTENANCE or OFFLINE.
 * Returns HTTP 403 Forbidden.
 */
@Provider
public class SensorUnavailableExceptionMapper
        implements ExceptionMapper<SensorUnavailableException> {

    private static final Logger LOG =
        Logger.getLogger(SensorUnavailableExceptionMapper.class.getName());

    @Override
    public Response toResponse(SensorUnavailableException ex) {
        LOG.warning("403 SensorUnavailable: " + ex.getMessage());
        return Response
            .status(403)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(
                403,
                "Forbidden",
                ex.getMessage()
            ))
            .build();
    }
}
