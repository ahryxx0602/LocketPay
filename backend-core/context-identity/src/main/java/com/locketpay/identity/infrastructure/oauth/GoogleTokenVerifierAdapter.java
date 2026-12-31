package com.locketpay.identity.infrastructure.oauth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.locketpay.identity.application.port.out.GoogleTokenVerifierPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class GoogleTokenVerifierAdapter implements GoogleTokenVerifierPort {

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifierAdapter.class);

    private final GoogleIdTokenVerifier verifier;
    private final List<String> allowedClientIds;

    public GoogleTokenVerifierAdapter(@Value("${locketpay.google.client-ids:}") String clientIdsRaw) {
        this.allowedClientIds = Arrays.stream(clientIdsRaw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(this.allowedClientIds)
                .build();
    }

    @Override
    public Optional<GoogleUserInfo> verify(String idToken, String expectedNonce) {
        if (allowedClientIds.isEmpty() || !StringUtils.hasText(idToken)) {
            return Optional.empty();
        }
        try {
            GoogleIdToken parsed = verifier.verify(idToken);
            if (parsed == null) {
                return Optional.empty();
            }
            GoogleIdToken.Payload payload = parsed.getPayload();
            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                return Optional.empty();
            }
            String issuer = payload.getIssuer();
            if (!"accounts.google.com".equals(issuer) && !"https://accounts.google.com".equals(issuer)) {
                return Optional.empty();
            }
            if (StringUtils.hasText(expectedNonce) && !expectedNonce.equals(payload.getNonce())) {
                return Optional.empty();
            }
            String sub = payload.getSubject();
            String email = payload.getEmail();
            if (!StringUtils.hasText(sub) || !StringUtils.hasText(email)) {
                return Optional.empty();
            }
            String name = payload.get("name") instanceof String s && StringUtils.hasText(s) ? s : email;
            String picture = payload.get("picture") instanceof String p && p.startsWith("https://") ? p : null;
            return Optional.of(new GoogleUserInfo(sub, email, name, picture));
        } catch (Exception ex) {
            log.warn("Google id_token verification failed", ex);
            return Optional.empty();
        }
    }
}
