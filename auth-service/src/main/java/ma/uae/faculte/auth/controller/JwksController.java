package ma.uae.faculte.auth.controller;

import java.security.interfaces.RSAPublicKey;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;

import ma.uae.faculte.auth.config.JwtProperties;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class JwksController {

    private final RSAPublicKey publicKey;
    private final JwtProperties properties;

    public JwksController(RSAPublicKey publicKey, JwtProperties properties) {
        this.publicKey = publicKey;
        this.properties = properties;
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks() {
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .keyID(properties.getKeyId())
                .build();

        return new JWKSet(rsaKey).toJSONObject();
    }
}
