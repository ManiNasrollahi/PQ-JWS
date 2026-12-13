package com.jws.pqjws.security.jwt.pqc;

import java.security.*;
import java.util.Objects;

public class Verifier {

    public boolean verify(
            byte[] data,
            byte[] signedData,
            PublicKey publicKey
    ) throws InvalidKeyException, NoSuchAlgorithmException, SignatureException {
        Objects.requireNonNull(data);
        Objects.requireNonNull(signedData);
        Objects.requireNonNull(publicKey);

        Signature signature = Signature.getInstance("ML-DSA");

        signature.initVerify(publicKey);

        signature.update(data);

        return signature.verify(signedData);
    }
}
