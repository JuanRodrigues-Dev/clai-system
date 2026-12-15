package br.edu.ifpb.clai.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Utilitário de teste para criar JWTs assinados com claims temporais fixas. */
public final class JwtTestTokenFactory {

    public static final String TEST_SECRET = "chave_ficticia_de_teste_jwt_com_tamanho_suficiente_256_bits";

    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private JwtTestTokenFactory() {}

    public static String tokenAssinado(String subject, long issuedAt, long expiration) {
        String header = codificar("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = codificar("{\"sub\":\"" + subject + "\",\"iat\":" + issuedAt
                + ",\"exp\":" + expiration + "}");
        String signingInput = header + "." + payload;

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(TEST_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String signature = BASE64_URL_ENCODER.encodeToString(
                    mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
            return signingInput + "." + signature;
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível assinar o JWT de teste.", e);
        }
    }

    private static String codificar(String json) {
        return BASE64_URL_ENCODER.encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
