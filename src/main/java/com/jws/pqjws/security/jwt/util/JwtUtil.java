package com.jws.pqjws.security.jwt.util;

import com.nimbusds.jose.*;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.Builder;
import org.springframework.util.Assert;

@Builder
public class JwtUtil {

    private JWSHeader header;
    private JWTClaimsSet claims;
    private JWSVerifier verifier;
    private JWSSigner signer;

    private void validateHeader(){
        Assert.notNull(header, "JWSHeader cannot be null");
        Assert.notNull(header.getAlgorithm(), "JWSAlgorithm cannot be null");
    }

    private void validateClaims(){
        Assert.notNull(claims, "claims cannot be null");
        Assert.notNull(claims.getIssueTime(), "IssueTime needed");
        Assert.notNull(claims.getExpirationTime(), "ExpirationTime needed");
    }

    public String getSignedToken() throws JOSEException {
        validateHeader();
        validateClaims();

        Assert.notNull(signer, "JwsSigner cannot be null");

        SignedJWT sJwt = new SignedJWT(header, claims);
        sJwt.sign(signer);
        return sJwt.serialize();
    }

    public JWTClaimsSet extractAllClaims(String token) throws Exception {

        Assert.notNull(verifier, "verifier cannot be null");

        SignedJWT signedJWT = SignedJWT.parse(token);

        if (!signedJWT.verify(verifier)) {
            throw new SecurityException("Invalid JWT signature");
        }
        return signedJWT.getJWTClaimsSet();
    }
}
