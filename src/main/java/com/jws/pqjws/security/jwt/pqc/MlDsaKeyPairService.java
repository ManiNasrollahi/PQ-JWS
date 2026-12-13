package com.jws.pqjws.security.jwt.pqc;

import org.springframework.stereotype.Service;

import java.security.*;
import java.security.spec.NamedParameterSpec;

@Service
public class MlDsaKeyPairService {

    private final KeyPair keyPair;

    public MlDsaKeyPairService() throws InvalidAlgorithmParameterException, NoSuchAlgorithmException {
        keyPair = generateKeyPair();
    }

    private KeyPair generateKeyPair() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("ML-DSA");

        generator.initialize(NamedParameterSpec.ML_DSA_65, new SecureRandom());

        return generator.generateKeyPair();
    }

    public PublicKey getPublicKey(){
        return keyPair.getPublic();
    }

    public PrivateKey getPrivateKey(){
        return keyPair.getPrivate();
    }
}
