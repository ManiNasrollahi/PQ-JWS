package com.jws.pqjws.security.jwt.pqc;

import java.security.*;
import java.util.Objects;

public class Signer {

    public byte[] sign(
            byte[] data,
            PrivateKey privateKey
    ) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Objects.requireNonNull(data);
        Objects.requireNonNull(privateKey);

        Signature signature = Signature.getInstance("ML-DSA");

        signature.initSign(privateKey, new SecureRandom());

        signature.update(data);

        return signature.sign();
    }
}
