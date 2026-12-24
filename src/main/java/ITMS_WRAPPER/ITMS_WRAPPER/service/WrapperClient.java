package ITMS_WRAPPER.ITMS_WRAPPER.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;

import ITMS_WRAPPER.ITMS_WRAPPER.util.ApiException;

import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;



@Component
public class WrapperClient {

    @Value("${voc.wrapper.mock:false}")
    private boolean mock;

    @Value("${voc.wrapper.url}")
    private String url;

    @Value("${voc.wrapper.api-key}")
    private String apiKey;

    @Value("${voc.wrapper.merchant-key}")
    private String merchantKey;

    private final RestTemplate restTemplate;

    public WrapperClient() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(15000);

        this.restTemplate = new RestTemplate(factory);
    }

    public String fetch(String regNo) {

        if (mock) {
            return "{\"regNo\":\"" + regNo +
                    "\",\"owner\":\"TEST OWNER\"}";
        }

        try {

            HttpHeaders headers = new HttpHeaders();

            headers.set("X-API-KEY", apiKey);
            headers.setAccept(
                    Arrays.asList(MediaType.APPLICATION_JSON)
            );

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonNode> response =
                    restTemplate.exchange(
                            url + "?regNo={regNo}",
                            HttpMethod.GET,
                            entity,
                            JsonNode.class,
                            regNo
                    );

            JsonNode result = response.getBody();

            if (result == null ||
                    !result.path("success").asBoolean()) {

                throw new IllegalStateException(
                        "Invalid response from VOC API"
                );
            }

            String encryptedData =
                    result.path("data").asText();

            if (encryptedData.isEmpty()) {
                throw new IllegalStateException(
                        "Encrypted data is missing"
                );
            }

            // Generate AES key
            byte[] key = Arrays.copyOf(
                    merchantKey.getBytes(StandardCharsets.UTF_8),
                    16
            );

            // AES decryption
            Cipher cipher =
                    Cipher.getInstance("AES/CBC/PKCS5Padding");

            SecretKeySpec secretKey =
                    new SecretKeySpec(key, "AES");

            IvParameterSpec iv =
                    new IvParameterSpec(key);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    iv
            );

            byte[] decodedData =
                    Base64.getDecoder().decode(encryptedData);

            byte[] decryptedData =
                    cipher.doFinal(decodedData);

            return new String(
                    decryptedData,
                    StandardCharsets.UTF_8
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to retrieve vehicle details"
            );
        }
    }
    
}