package br.edu.ifpb.clai.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TokenResponse(String token, String refreshToken) {

    public TokenResponse(String token) {
        this(token, null);
    }
}
