
package ITMS_WRAPPER.ITMS_WRAPPER.service;

import java.io.StringReader;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import ITMS_WRAPPER.ITMS_WRAPPER.client.VahanClient;
import ITMS_WRAPPER.ITMS_WRAPPER.config.VahanApiProperties;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.VahanResponse;
import ITMS_WRAPPER.ITMS_WRAPPER.util.AesDecryptor;
import ITMS_WRAPPER.ITMS_WRAPPER.util.CryptographyAES;




@Service
public class VahanService {

	private static final Logger log = LoggerFactory.getLogger(VahanService.class);
	
	@Value("${itms.wrapper.security-key}")
    private String itmsWrapperEncryptedKey;
	
	private final VahanClient vahanClient;
	private final AesDecryptor aesDecryptor;
	private final VahanApiProperties properties;
	private final XmlMapper xmlMapper;
	private final ObjectMapper objectMapper;
	private final CryptographyAES cryptographyAES;
	
	
	

	
	public VahanService(VahanClient vahanClient, AesDecryptor aesDecryptor, VahanApiProperties properties,
			ObjectMapper objectMapper,CryptographyAES cryptographyAES) {

		this.vahanClient = vahanClient;
		this.aesDecryptor = aesDecryptor;
		this.properties = properties;
		this.objectMapper = objectMapper;
		this.xmlMapper = new XmlMapper();
		this.cryptographyAES=cryptographyAES;
	}

	public VahanResponse getVehicleDetails(String regNo)
	{

		try {
			String response = vahanClient.getDataFromVahanDetails(regNo);

			if (response == null || response.trim().isEmpty()) {
				return VahanResponse.error("Empty response from Vahan API");
			}

			response = response.trim();

			// 1. Plain XML response
			if (response.startsWith("<")) {
				return convertXmlToJson(response);
			}

			// 2. Plain JSON response
			if (response.startsWith("{") || response.startsWith("[")) {
				Object jsonData = objectMapper.readValue(response, Object.class);
				return VahanResponse.ok(jsonData);
			}

			String normalizedResponse = response.replaceAll("\\s+", "");

			// 4. Check encrypted response
			if (isEncryptedResponse(normalizedResponse)) {
				String decrypted = aesDecryptor.decrypt(normalizedResponse, properties.getSecurityKey());
				if (decrypted == null || decrypted.trim().isEmpty()) {
					return VahanResponse.error("Unable to decrypt Vahan response");
				}
				decrypted = decrypted.trim();
				// Decrypted XML
				if (decrypted.startsWith("<")) {					
				    JsonNode xmlNode = xmlMapper.readTree( new StringReader(decrypted));
				    Object jsonData = objectMapper.convertValue(xmlNode, Object.class);
				    String jsonString = objectMapper.writeValueAsString(jsonData);
					
					String encryptedData = cryptographyAES.encryptFile(jsonString, itmsWrapperEncryptedKey);
					return VahanResponse.ok(encryptedData);
				}

				// Decrypted JSON
				if (decrypted.startsWith("{") || decrypted.startsWith("[")) {
					Object jsonData = objectMapper.readValue(decrypted, Object.class);
					return VahanResponse.ok(jsonData);
				}
				
				return VahanResponse.error(decrypted);
			}

			// 5. Normal plain-text message
			return VahanResponse.error(response);

		} catch (Exception ex) {
			log.error("Failed to fetch/decrypt Vahan details for regNo={}", regNo, ex);
			return VahanResponse.error("Failed to retrieve vehicle details");
		}
	} 

	
	private boolean isEncryptedResponse(String response) {
		try {
			byte[] decoded = Base64.getDecoder().decode(response);
			return decoded.length > 0 && decoded.length % 16 == 0;
		} catch (IllegalArgumentException ex) {
			return false;
		}
	} 

	private VahanResponse convertXmlToJson(String xml) throws Exception {
		JsonNode xmlNode = xmlMapper.readTree(new StringReader(xml));
		Object jsonData = objectMapper.convertValue(xmlNode, Object.class);
		return VahanResponse.ok(jsonData);
	}
	
}
 