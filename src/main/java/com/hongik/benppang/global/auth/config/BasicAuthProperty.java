package com.hongik.benppang.global.auth.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@AllArgsConstructor
@ConfigurationProperties(prefix = "basic.auth")
public class BasicAuthProperty {

    private String username;
    private String password;
}
