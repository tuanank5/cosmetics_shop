package com.beautyshop.controller;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.web.util.WebUtils;

final class KhoaLichSu {
    private static final String ATTR=KhoaLichSu.class.getName();
    private static final Base64.Encoder ENCODE=Base64.getUrlEncoder().withoutPadding();
    private KhoaLichSu() {}
    static String issue(HttpSession session,long owner,String scope,String value) {
        String payload=value+"."+Instant.now().plusSeconds(1800).getEpochSecond();
        return payload+"."+ENCODE.encodeToString(mac(session,owner,scope,payload));
    }
    static String read(HttpSession session,long owner,String scope,String token) {
        if(token==null || token.length()>160) return null;
        String[] parts=token.split("\\.",-1);
        if(parts.length!=3) return null;
        try {
            if(Long.parseLong(parts[1])<=Instant.now().getEpochSecond()) return null;
            byte[] expected=mac(session,owner,scope,parts[0]+"."+parts[1]);
            return MessageDigest.isEqual(expected,Base64.getUrlDecoder().decode(parts[2]))?parts[0]:null;
        } catch(IllegalArgumentException bad) { return null; }
    }
    private static byte[] mac(HttpSession session,long owner,String scope,String value) {
        byte[] key;
        synchronized(WebUtils.getSessionMutex(session)) {
            key=(byte[])session.getAttribute(ATTR);
            if(key==null) {
                key=new byte[32];new SecureRandom().nextBytes(key);session.setAttribute(ATTR,key);
            }
        }
        try {
            var mac=Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key,"HmacSHA256"));
            return mac.doFinal((owner+"|"+scope+"|"+value).getBytes(StandardCharsets.UTF_8));
        } catch(GeneralSecurityException unavailable) { throw new IllegalStateException(unavailable); }
    }
}
