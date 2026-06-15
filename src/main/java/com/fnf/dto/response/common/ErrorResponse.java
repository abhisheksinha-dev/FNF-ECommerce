package com.fnf.dto.response.common;

import com.fnf.enums.ErrorCode;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
public class ErrorResponse {

    private Instant timeStamp;
    private Integer status;
    private ErrorCode errorCode;
    private String message;
    private String path;
    private Map<String, String> validationErrors;
}
