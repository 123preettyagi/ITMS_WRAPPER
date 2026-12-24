package ITMS_WRAPPER.ITMS_WRAPPER.entity;


import javax.persistence.*;

@Entity
@Table(name = "APP_DEVICES")
public class AppDevice {

    @Id
    @Column(name = "DEVICE_ID")
    private String deviceId;

    @Version
    @Column(name = "VERSION")
    private Long version;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "PLATFORM")
    private String platform;

    // Unique active user ID to restrict one active device per user
    @Column(name = "ACTIVE_USER_ID", unique = true)
    private String activeUserId;

    @Column(name = "SIGNING_KEY", length = 1000)
    private String signingKey;

    @Column(name = "ENCRYPTION_KEY", length = 1000)
    private String encryptionKey;

    public AppDevice() {
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getActiveUserId() {
        return activeUserId;
    }

    public void setActiveUserId(String activeUserId) {
        this.activeUserId = activeUserId;
    }

    public String getSigningKey() {
        return signingKey;
    }

    public void setSigningKey(String signingKey) {
        this.signingKey = signingKey;
    }

    public String getEncryptionKey() {
        return encryptionKey;
    }

    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }
}