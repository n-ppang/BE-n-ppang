package com.hongik.benppang.global.property;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({BasicAuthProperty.class, JwtProperty.class})
public class PropertyConfig {}
