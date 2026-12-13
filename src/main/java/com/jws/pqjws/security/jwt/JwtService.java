package com.jws.pqjws.security.jwt;

import com.jws.pqjws.security.jwt.pqc.MlDsaKeyPairService;
import com.jws.pqjws.security.jwt.util.JwtUtil;
import com.jws.pqjws.security.jwt.util.PqcJWSSigner;
import com.jws.pqjws.security.jwt.util.PqcJWSVerifier;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final MlDsaKeyPairService mlDsaKeyPairService;

    public String generateToken(
            Collection<? extends GrantedAuthority> authority,
            String userName
    ) throws JOSEException {
        return JwtUtil.builder()
                .header(new JWSHeader(JWSAlgorithm.MlDSA65))
                .claims(
                        new JWTClaimsSet.Builder()
                                .claim("authority", StringUtils.join(authority, ","))
                                .claim("username", userName)
                                .issueTime(Date.from(Instant.now()))
                                .expirationTime(new Date(System.currentTimeMillis() + (((60 * 60)) * 1000))) /* 1 hour */
                                .build()
                )
                .signer(new PqcJWSSigner(mlDsaKeyPairService.getPrivateKey()))
                .build()
                .getSignedToken();
    }

    public boolean isTokenExpired(String token) throws Exception {
        Date expiration = verifyAndExtractAllClaims(token).getExpirationTime();
        if (expiration == null || !expiration.toInstant().isAfter(Instant.now())) {
            throw new SecurityException(
                    "token expired"
            );
        }
        return false;
    }

    public JWTClaimsSet verifyAndExtractAllClaims(String token) throws Exception {
        return JwtUtil.builder()
                .verifier(new PqcJWSVerifier(mlDsaKeyPairService.getPublicKey()))
                .build()
                .extractAllClaims(token);
    }

}
