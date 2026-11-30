package br.com.conectavoluntario.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

/** Protege senhas com PBKDF2 e salt aleatório. */
public final class SenhaUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private SenhaUtil() {}
    public static String hash(String senha) {
        try {
            byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
            byte[] h = derivar(senha, salt, 120000);
            return "120000:" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(h);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    public static boolean confere(String senha, String salvo) {
        try {
            String[] p = salvo.split(":");
            return MessageDigest.isEqual(Base64.getDecoder().decode(p[2]),
                    derivar(senha, Base64.getDecoder().decode(p[1]), Integer.parseInt(p[0])));
        } catch (Exception e) { return false; }
    }
    private static byte[] derivar(String senha, byte[] salt, int iter) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iter, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        finally { spec.clearPassword(); }
    }
}
