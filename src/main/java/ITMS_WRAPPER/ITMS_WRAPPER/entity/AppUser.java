package ITMS_WRAPPER.ITMS_WRAPPER.entity;

import java.time.Instant;
import javax.persistence.*;

@Entity
@Table(name = "APP_USERS")
public class AppUser {

    @Id
    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "MOBILE")
    private String mobile;

    @Column(name = "CODE_HASH")
    private String codeHash;

    @Column(name = "CODE_EXPIRY")
    private Instant codeExpiry;

    @Column(name = "ATTEMPTS")
    private int attempts;

    @Column(name = "ACTIVE")
    private boolean active = true;

    public AppUser() {
    }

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

    public String getCodeHash() {
        return codeHash;
    }

    public void setCodeHash(String codeHash) {
        this.codeHash = codeHash;
    }

    public Instant getCodeExpiry() {
        return codeExpiry;
    }

    public void setCodeExpiry(Instant codeExpiry) {
        this.codeExpiry = codeExpiry;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}