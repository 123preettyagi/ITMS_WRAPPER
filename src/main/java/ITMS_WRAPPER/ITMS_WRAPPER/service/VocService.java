package ITMS_WRAPPER.ITMS_WRAPPER.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.AuthRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.CodeRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.RegisterRequest;
import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos.VehicleRequest;

import ITMS_WRAPPER.ITMS_WRAPPER.entity.AppDevice;
import ITMS_WRAPPER.ITMS_WRAPPER.entity.AppUser;
import ITMS_WRAPPER.ITMS_WRAPPER.entity.AuthToken;
import ITMS_WRAPPER.ITMS_WRAPPER.entity.UsedNonce;

import ITMS_WRAPPER.ITMS_WRAPPER.repositories.UsersRepository;
import ITMS_WRAPPER.ITMS_WRAPPER.util.ApiException;
import ITMS_WRAPPER.ITMS_WRAPPER.repositories.DevicesRepository;
import ITMS_WRAPPER.ITMS_WRAPPER.repositories.TokensRepository;
import ITMS_WRAPPER.ITMS_WRAPPER.repositories.NoncesRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

@Service
public class VocService {

    private final UsersRepository users;
    private final DevicesRepository devices;
    private final TokensRepository tokens;
    private final NoncesRepository nonces;
    private final CryptoService crypto;
    private final WrapperClient wrapper;
    private final SecretKey jwtKey;

    private final SecureRandom secureRandom = new SecureRandom();

    public VocService(
            UsersRepository users,
            DevicesRepository devices,
            TokensRepository tokens,
            NoncesRepository nonces,
            CryptoService crypto,
            WrapperClient wrapper,
            @Value("${voc.jwt-secret}") String jwtSecret) {

        this.users = users;
        this.devices = devices;
        this.tokens = tokens;
        this.nonces = nonces;
        this.crypto = crypto;
        this.wrapper = wrapper;

        if (jwtSecret == null ||
                jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException(
                    "voc.jwt-secret must contain at least 32 bytes");
        }

        this.jwtKey = Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // ---------------------------------------------------------
    // 1. GENERATE ACTIVATION CODE
    // ---------------------------------------------------------

    @Transactional
    public String createCode(CodeRequest request) {

        if (request == null ||
                request.getUserId() == null ||
                request.getUserId().trim().isEmpty() ||
                request.getMobile() == null ||
                request.getMobile().trim().isEmpty()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "User ID and mobile number are required");
        }

        AppUser user = users.findById(request.getUserId())
                .orElseGet(AppUser::new);

        user.setUserId(request.getUserId());
        user.setMobile(request.getMobile());

        // Generate an 8-digit activation code.
        String code = String.format(
                "%08d",
                secureRandom.nextInt(100000000));

        // Store only the SHA-256 hash.
        user.setCodeHash(hash(code));

        // Code valid for 10 minutes.
        user.setCodeExpiry(Instant.now().plusSeconds(600));

        // Reset failed attempts.
        user.setAttempts(0);

        users.save(user);

        // Return the code to the caller.
        // In production, deliver it through your approved OTP channel.
        return code;
    }

    // ---------------------------------------------------------
    // 2. REGISTER DEVICE
    // ---------------------------------------------------------

    @Transactional(noRollbackFor = ApiException.class)
    public void register(RegisterRequest request) {

        if (request == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Registration request is required");
        }

        AppUser user = users.lock(request.getUserId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (!user.isActive()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "User is inactive");
        }

        if (user.getAttempts() >= 5) {
            throw new ApiException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Maximum activation attempts exceeded");
        }

        if (user.getCodeHash() == null ||
                user.getCodeExpiry() == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Activation code not generated");
        }

        if (Instant.now().isAfter(user.getCodeExpiry())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Activation code has expired");
        }

        // Validate activation code.
        String submittedHash = hash(request.getActivationCode());

        if (!MessageDigest.isEqual(
                user.getCodeHash().getBytes(StandardCharsets.UTF_8),
                submittedHash.getBytes(StandardCharsets.UTF_8))) {

            user.setAttempts(user.getAttempts() + 1);
            users.save(user);

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid activation code");
        }

        // Validate device details.
        if (request.getDeviceId() == null ||
                request.getDeviceId().trim().isEmpty()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Device ID is required");
        }

        // Check whether another device is already active for this user.
        Optional<AppDevice> activeDevice =
                devices.findByActiveUserId(user.getUserId());

        if (activeDevice.isPresent() &&
                !activeDevice.get().getDeviceId()
                        .equals(request.getDeviceId())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Another device is already registered for this user");
        }

        // Check whether this device ID belongs to another user.
        AppDevice device = devices.findById(request.getDeviceId())
                .orElseGet(AppDevice::new);

        if (device.getUserId() != null &&
                !device.getUserId().equals(user.getUserId())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Device is already registered to another user");
        }

        // Validate public keys.
        crypto.checkKeys(
                request.getSigningPublicKey(),
                request.getEncryptionPublicKey());

        // Save device information.
        device.setDeviceId(request.getDeviceId());
        device.setUserId(user.getUserId());
        device.setPlatform(request.getPlatform());
        device.setSigningKey(request.getSigningPublicKey());
        device.setEncryptionKey(request.getEncryptionPublicKey());

        // Mark this device as the user's active device.
        device.setActiveUserId(user.getUserId());

        devices.save(device);

        // Clear activation code after successful registration.
        user.setCodeHash(null);
        user.setCodeExpiry(null);
        user.setAttempts(0);

        users.save(user);
    }

    // ---------------------------------------------------------
    // 3. DEACTIVATE USER / DEVICE
    // ---------------------------------------------------------

    @Transactional
    public void deactivate(String userId) {

        AppUser user = users.lock(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        user.setActive(false);
        user.setCodeHash(null);
        user.setCodeExpiry(null);

        users.save(user);

        Optional<AppDevice> device =
                devices.findByActiveUserId(userId);

        if (device.isPresent()) {
            AppDevice activeDevice = device.get();

            // Clearing ACTIVE_USER_ID makes the device inactive.
            activeDevice.setActiveUserId(null);

            devices.save(activeDevice);
        }
    }

    // ---------------------------------------------------------
    // 4. GET ACTIVE DEVICE
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public AppDevice activeDevice(String deviceId) {

        AppDevice device = devices.findById(deviceId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Device not registered"));

        if (device.getActiveUserId() == null ||
                !device.getUserId().equals(device.getActiveUserId())) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Device is inactive");
        }

        AppUser user = users.findById(device.getUserId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));

        if (!user.isActive()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "User is inactive");
        }

        return device;
    }

    // ---------------------------------------------------------
    // 5. AUTHENTICATE DEVICE AND GENERATE JWT
    // ---------------------------------------------------------

    @Transactional
    public Dtos.Encrypted authenticate(AuthRequest request) {

        if (request == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Authentication request is required");
        }

        AppDevice device = activeDevice(request.getDeviceId());

        if (request.getRequestNonce() == null ||
                request.getRequestNonce().trim().isEmpty()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Request nonce is required");
        }

        // Verify the nonce signature using the registered public key.
        crypto.verify(
                request.getRequestNonce(),
                request.getSignature(),
                device.getSigningKey());

        // Save nonce to prevent replay attacks.
        UsedNonce usedNonce = new UsedNonce();

        usedNonce.setDeviceId(device.getDeviceId());
        usedNonce.setNonce(request.getRequestNonce());

        try {
            nonces.saveAndFlush(usedNonce);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Nonce already used");
        }

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(120);

        String jti = UUID.randomUUID().toString();

        // Create JWT.
        String jwt = Jwts.builder()
                .setId(jti)
                .setSubject(device.getDeviceId())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(jwtKey, SignatureAlgorithm.HS256)
                .compact();

        // Store token in database.
        AuthToken authToken = new AuthToken();

        authToken.setJti(jti);
        authToken.setDeviceId(device.getDeviceId());
        authToken.setIssuedAt(now);
        authToken.setExpiresAt(expiry);
        authToken.setConsumed(false);

        tokens.save(authToken);

        // Encrypt JWT for the registered device.
        return crypto.encrypt(jwt, device);
    }

    // ---------------------------------------------------------
    // 6. VEHICLE DETAILS API
    // ---------------------------------------------------------

    @Transactional
    public Dtos.Encrypted vehicle(VehicleRequest request) {

        if (request == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle request is required");
        }

        AppDevice device = activeDevice(request.getDeviceId());

        if (request.getToken() == null ||
                request.getToken().trim().isEmpty()) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication token is required");
        }

        if (request.getVehicleNumber() == null ||
                request.getVehicleNumber().trim().isEmpty()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle number is required");
        }

        // Validate JWT.
        Claims claims;

        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(jwtKey)
                    .build()
                    .parseClaimsJws(request.getToken())
                    .getBody();

        } catch (Exception ex) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token");
        }

        String jti = claims.getId();
        String tokenDeviceId = claims.getSubject();

        // Ensure JWT belongs to the requesting device.
        if (jti == null ||
                !device.getDeviceId().equals(tokenDeviceId)) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Token does not belong to this device");
        }

        // Verify vehicle request signature.
        String signedData =
                request.getToken() + "|" + request.getVehicleNumber();

        crypto.verify(
                signedData,
                request.getSignature(),
                device.getSigningKey());

        // Atomically consume token: it can only be used once.
        int consumed = tokens.consume(
                jti,
                device.getDeviceId(),
                Instant.now());

        if (consumed != 1) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Token already used or expired");
        }

        // Fetch vehicle details from the wrapper API.
        String vehicleResponse =
                wrapper.fetch(request.getVehicleNumber());

        // Encrypt response for the registered device.
        return crypto.encrypt(vehicleResponse, device);
    }

    // ---------------------------------------------------------
    // 7. SHA-256 HASH
    // ---------------------------------------------------------

    private String hash(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] result = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();

            for (byte b : result) {
                hex.append(String.format("%02x", b & 0xff));
            }

            return hex.toString();

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to generate SHA-256 hash", ex);
        }
    }
}