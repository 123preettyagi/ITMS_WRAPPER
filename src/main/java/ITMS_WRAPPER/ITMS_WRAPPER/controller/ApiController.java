package ITMS_WRAPPER.ITMS_WRAPPER.controller;

import java.util.HashMap;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.AuthRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.CodeRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.Encrypted;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.RegisterRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.VehicleRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.service.VocService;
import ITMS_WRAPPER.ITMS_WRAPPER.util.ApiException;

@RestController
public class ApiController {

    private final VocService service;

    @Value("${voc.admin-key}")
    private String adminKey;

    public ApiController(VocService service) {
        this.service = service;
    }

    // Admin key validation
    private void admin(String key) {

        if (key == null || !adminKey.equals(key)) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthorized"
            );
        }
    }

    // 1. Generate Activation Code
    @PostMapping("/admin/activation-code")
    public Map<String, String> code(
            @RequestHeader("X-ADMIN-KEY") String key,
            @Valid @RequestBody CodeRequest request) {

        admin(key);

        String activationCode = service.createCode(request);

        Map<String, String> response = new HashMap<String, String>();

        response.put("activationCode", activationCode);

        return response;
    }

    // 2. Deactivate Device
    @PostMapping("/admin/deactivate/{userId}")
    public ResponseEntity<Void> deactivate(
            @RequestHeader("X-ADMIN-KEY") String key,
            @PathVariable("userId") String userId) {

        admin(key);

        service.deactivate(userId);

        return ResponseEntity.ok().build();
    }

    // 3. Register Device
    @PostMapping("/register")
    public Map<String, String> register(
            @Valid @RequestBody RegisterRequest request) {

        service.register(request);

        Map<String, String> response = new HashMap<String, String>();

        response.put("status", "SUCCESS");
        response.put("message", "Device registered successfully");

        return response;
    }

    // 4. Authenticate Device
    @PostMapping("/authenticate")
    public Encrypted authenticate(
            @Valid @RequestBody AuthRequest request) {

        return service.authenticate(request);
    }

    // 5. Get Vehicle Details
    @PostMapping("/getvehicledetails")
    public Encrypted vehicle(
            @Valid @RequestBody VehicleRequest request) {

        return service.vehicle(request);
    }

    // 6. Handle API Exceptions
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> error(ApiException e) {

        Map<String, String> response = new HashMap<String, String>();

        response.put("status", "FAILED");
        response.put("message", e.getMessage());

        return ResponseEntity
                .status(e.status)
                .body(response);
    }

    // 7. Handle Duplicate Database Records
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> duplicate() {

        Map<String, String> response = new HashMap<String, String>();

        response.put("status", "FAILED");
        response.put("message", "Duplicate request");

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
    
}