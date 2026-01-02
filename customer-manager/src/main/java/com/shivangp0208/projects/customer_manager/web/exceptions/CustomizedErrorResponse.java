package com.shivangp0208.projects.customer_manager.web.exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomizedErrorResponse {

    private int statusCode;
    private String error;
    private String message;

}
