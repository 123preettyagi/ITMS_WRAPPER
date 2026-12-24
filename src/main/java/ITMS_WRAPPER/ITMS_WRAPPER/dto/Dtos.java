package ITMS_WRAPPER.ITMS_WRAPPER.dto;

import javax.validation.constraints.*;

public class Dtos {

    // Code Request
    public static class CodeRequest {

        @NotBlank
        private String userId;

        @NotBlank
        private String mobile;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
    }

    // Register Request
    public static class RegisterRequest {

        @NotBlank
        private String userId;

        @NotBlank
        private String deviceId;

        @NotNull
        @Pattern(regexp = "ANDROID|IOS")
        private String platform;

        @NotBlank
        private String signingPublicKey;

        @NotBlank
        private String encryptionPublicKey;

        @NotBlank
        private String activationCode;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getPlatform() {
            return platform;
        }

        public void setPlatform(String platform) {
            this.platform = platform;
        }

        public String getSigningPublicKey() {
            return signingPublicKey;
        }

        public void setSigningPublicKey(String signingPublicKey) {
            this.signingPublicKey = signingPublicKey;
        }

        public String getEncryptionPublicKey() {
            return encryptionPublicKey;
        }

        public void setEncryptionPublicKey(String encryptionPublicKey) {
            this.encryptionPublicKey = encryptionPublicKey;
        }

        public String getActivationCode() {
            return activationCode;
        }

        public void setActivationCode(String activationCode) {
            this.activationCode = activationCode;
        }
    }

    // Authentication Request
    public static class AuthRequest {

        @NotBlank
        private String deviceId;

        @NotNull
        @Size(min = 16, max = 100)
        private String requestNonce;

        @NotBlank
        private String signature;

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getRequestNonce() {
            return requestNonce;
        }

        public void setRequestNonce(String requestNonce) {
            this.requestNonce = requestNonce;
        }

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }
    }

    // Vehicle Request
    public static class VehicleRequest {

        @NotBlank
        private String deviceId;

        @NotBlank
        private String token;

        @NotNull
        @Pattern(regexp = "[A-Z0-9]{5,12}")
        private String vehicleNumber;

        @NotBlank
        private String signature;

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getVehicleNumber() {
            return vehicleNumber;
        }

        public void setVehicleNumber(String vehicleNumber) {
            this.vehicleNumber = vehicleNumber;
        }

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }
    }

    // Encrypted Response
    public static class Encrypted {

        private String status;
        private String encryptedData;
        private String encryptedKey;
        private String iv;
        
        
        public Encrypted() {
        }

        public Encrypted(
                String status,
                String encryptedData,
                String encryptedKey,
                String iv) {

            this.status = status;
            this.encryptedData = encryptedData;
            this.encryptedKey = encryptedKey;
            this.iv = iv;
        }


        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getEncryptedData() {
            return encryptedData;
        }

        public void setEncryptedData(String encryptedData) {
            this.encryptedData = encryptedData;
        }

        public String getEncryptedKey() {
            return encryptedKey;
        }

        public void setEncryptedKey(String encryptedKey) {
            this.encryptedKey = encryptedKey;
        }

        public String getIv() {
            return iv;
        }

        public void setIv(String iv) {
            this.iv = iv;
        }
    }
    
}