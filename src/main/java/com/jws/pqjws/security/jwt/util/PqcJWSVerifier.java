package com.jws.pqjws.security.jwt.util;

import com.jws.pqjws.security.jwt.pqc.Verifier;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.jca.JCAContext;
import com.nimbusds.jose.util.Base64URL;

import java.security.PublicKey;
import java.util.Collections;
import java.util.Set;

public class PqcJWSVerifier implements JWSVerifier {

    private final Verifier verifier;
    private final PublicKey publicKey;

    public PqcJWSVerifier(PublicKey publicKey) {
        this.publicKey = publicKey;
        this.verifier = new Verifier();
    }

    @Override
    public boolean verify(JWSHeader header, byte[] signingInput, Base64URL signature) throws JOSEException {
        if (!JWSAlgorithm.MlDSA65.equals(header.getAlgorithm())) {
            throw new JOSEException("Unsupported algorithm");
        }

        try {
            return verifier.verify(signingInput, signature.decode(), publicKey);
        } catch (Exception exception) {
            throw new JOSEException("ML-DSA verification failed", exception);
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
