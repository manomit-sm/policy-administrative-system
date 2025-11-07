package com.ipas.backend.util;

import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.List;


public class CognitoJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtAuthenticationConverter jwtAuthenticationConverter;

    public CognitoJwtAuthenticationConverter() {
        this.jwtAuthenticationConverter = new JwtAuthenticationConverter();
        this.jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
    }

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt source) {
        return jwtAuthenticationConverter.convert(source);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        JwtGrantedAuthoritiesConverter defaultAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        Collection<GrantedAuthority> authorities = defaultAuthoritiesConverter.convert(jwt);

        List<String> cognitoGroups = jwt.getClaimAsStringList("cognito:groups"); // AWS Cognito groups claim
        if (cognitoGroups != null) {
            authorities.addAll(cognitoGroups.stream()
                    .map(group -> "ROLE_" + group.toUpperCase())
                    .map(role -> (GrantedAuthority) () -> role)
                    .toList());
        }
        return authorities;
    }
}
