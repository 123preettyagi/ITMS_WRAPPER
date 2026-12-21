package ITMS_WRAPPER.ITMS_WRAPPER.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import ITMS_WRAPPER.ITMS_WRAPPER.config.VahanApiProperties;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.VahanRequest;

@Component
public class VahanClient {

	private static final Logger log = LoggerFactory.getLogger(VahanClient.class);

	private final RestTemplate restTemplate;
	private final VahanApiProperties properties;

	// Constructor injection
	public VahanClient(RestTemplate restTemplate, VahanApiProperties properties) {

		this.restTemplate = restTemplate;
		this.properties = properties;
	}

	public String getDataFromVahanDetails(String regNo) {

		if (regNo == null || regNo.trim().isEmpty()) {
			throw new IllegalArgumentException("Registration number cannot be empty");
		}

		try {
			// Prepare request
			VahanRequest request = new VahanRequest(regNo.trim().toUpperCase(), properties.getClientId());

			// Prepare headers exactly as per Vahan documentation
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<VahanRequest> entity = new HttpEntity<>(request, headers);

			log.info("Calling Vahan API for regNo: {}", regNo);

			ResponseEntity<String> response = restTemplate.exchange(properties.getUrl(), HttpMethod.POST, entity,String.class);

			log.info("Vahan HTTP Status: {}", response.getStatusCode());

			String responseBody = response.getBody();

			if (responseBody == null || responseBody.trim().isEmpty()) {
				throw new IllegalStateException("Empty response received from Vahan API");
			}
			
			//log.info("Encrypted Vahan response received successfully : " + responseBody);

			return responseBody;

		} catch (org.springframework.web.client.HttpStatusCodeException ex) {
			log.error("Vahan HTTP Error: {}", ex.getStatusCode());
			log.error("Vahan Error Response: {}", ex.getResponseBodyAsString());
			throw new RuntimeException("Vahan API returned HTTP " + ex.getStatusCode(), ex);

		} catch (RestClientException ex) {
			log.error("Vahan API communication error", ex);
			throw new RuntimeException("Failed to communicate with Vahan API", ex);
		}
	}

}
