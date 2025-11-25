package com.crs.reviewservice.dto;

import lombok.Builder;

@Builder
public record GenericMessageResponse (
        String message
){
}
