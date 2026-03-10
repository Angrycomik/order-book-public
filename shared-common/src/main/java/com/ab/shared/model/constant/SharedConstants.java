package com.ab.shared.model.constant;

import java.util.List;

public class SharedConstants {

    public static final List<String> SWAGGER_PATHS = List.of(
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/webjars/swagger-ui/**",
            "/api/*/swagger-ui/**",
            "/api/*/v3/api-docs/**"
    );

    public static final double NO_BID_PRICE = 0.0;
    public static final double NO_ASK_PRICE = Double.MAX_VALUE;

    private SharedConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
}