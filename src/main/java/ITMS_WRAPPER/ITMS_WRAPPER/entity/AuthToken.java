package ITMS_WRAPPER.ITMS_WRAPPER.entity;


import java.time.Instant;
import javax.persistence.*;

@Entity
@Table(name = "AUTH_TOKENS")
public class AuthToken {

    @Id
    @Column(name = "JTI")
    private String jti;

    @Column(name = "DEVICE_ID")
    private String deviceId;

    @Column(name = "ISSUED_AT")
    private Instant issuedAt;

    @Column(name = "EXPIRES_AT")
    private Instant expiresAt;

    @Column(name = "CONSUMED")
    private boolean consumed = false;

    public AuthToken() {
    }

    public String getJti() {
        return jti;
    }

    public void setJti(String jti) {
        this.jti = jti;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isConsumed() {
        return consumed;
    }

    public void setConsumed(boolean consumed) {
        this.consumed = consumed;
    }
}