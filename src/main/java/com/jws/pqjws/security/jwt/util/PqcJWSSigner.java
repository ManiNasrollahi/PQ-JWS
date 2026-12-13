package com.jws.pqjws.security.jwt.util;

import com.jws.pqjws.security.jwt.pqc.Signer;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.jca.JCAContext;
import com.nimbusds.jose.util.Base64URL;
import lombok.RequiredArgsConstructor;

import java.security.PrivateKey;
import java.util.Collections;
import java.util.Set;

@RequiredArgsConstructor
public class PqcJWSSigner implements JWSSigner {

    private final Signer signer;
    private final PrivateKey privateKey;

    public PqcJWSSigner(PrivateKey privateKey) {
        this.privateKey = privateKey;
        this.signer = new Signer();
    }

    @Override
    public Base64URL sign(JWSHeader header, byte[] signingInput) throws JOSEException {
        if (!JWSAlgorithm.MlDSA65.equals(header.getAlgorithm())) {
            throw new JOSEException("Unsupported algorithm: " + header.getAlgorithm());
        }

        try {
            byte[] signature = signer.sign(signingInput, privateKey);
            return Base64URL.encode(signature);
        } catch (Exception exception) {
            throw new JOSEException("ML-DSA signing failed", exception);
        }
    }

    @Override
    public Set<JWSAlgorithm> supportedJWSAlgorithms() {
        return Collections.singleton(JWSAlgorithm.MlDSA65);
    }

    @Override
    public JCAContext getJCAContext() {
        return new JCAContext();
    }
}
