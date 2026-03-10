package com.ab.shared.model.constant;

public class SharedConstants {
    public static final String[] SWAGGER_PATHS = {
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/webjars/swagger-ui/**",
            "/api/*/swagger-ui/**",
            "/api/*/v3/api-docs/**"
    };

    public static final double NO_BID_PRICE = 0.0;
    public static final double NO_ASK_PRICE = Double.MAX_VALUE;
}
