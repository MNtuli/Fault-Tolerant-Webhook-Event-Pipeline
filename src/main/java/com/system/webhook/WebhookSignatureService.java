package com.system.webhook;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class WebhookSignatureService {

    private static final String ALGORITHM = "HmacSHA256";

    private final String secret;

    public WebhookSignatureService(@Value("${webhook.secret}") String secret){

        if (secret == null || secret.isBlank()){
            throw new IllegalArgumentException("webhook.secret must not be blank");
        }
        this.secret = secret;
    }
    // Generates the HMAC-SHA256 hex signature for the given payload
    public String sign(String payload){
        try{
            //creating an instance/object of HAMC
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec =  new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            //initialize the object
            mac.init(keySpec);

            // converts the JSON String into RAW bytes
            //runs the HMAC-SHA256 math on those bytes with your secret key and returns the 32-byte signature
            byte[] signatureByte = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            //turns those 32 bytes into a 64-character hex string
            return HexFormat.of().formatHex(signatureByte);

            //It catches failures creating or initializing Mac
        } catch (GeneralSecurityException e) {
            throw  new IllegalArgumentException("Failed to compute HMAC-SHA256 signature", e);
        }
    }
    //comparing the signature we computed and the signature the sender included
    public boolean verify(String payload,String receivedSignature){
        if (payload == null || payload.isBlank() || receivedSignature == null || receivedSignature.isBlank()) {
            return false;
        }
        String expectedSignature = sign(payload);
        // checking the
        return MessageDigest.isEqual(expectedSignature.getBytes(StandardCharsets.UTF_8),
                receivedSignature.getBytes(StandardCharsets.UTF_8));
    }

}
