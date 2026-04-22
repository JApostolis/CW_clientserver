/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.model;

/**
 *
 * @author lukej
 */

public class ErrorResponse {
    private int    status;
    private String error;
    private String message;
    private long   timestamp;

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message) {
        this.status    = status;
        this.error     = error;
        this.message   = message;
        this.timestamp = System.currentTimeMillis();
    }

    public int    getStatus()            { return status; }
    public void   setStatus(int s)       { this.status = s; }
    public String getError()             { return error; }
    public void   setError(String e)     { this.error = e; }
    public String getMessage()           { return message; }
    public void   setMessage(String m)   { this.message = m; }
    public long   getTimestamp()         { return timestamp; }
    public void   setTimestamp(long t)   { this.timestamp = t; }
}
