package ITMS_WRAPPER.ITMS_WRAPPER.entity;

import javax.persistence.*;

@Entity
@Table(
    name = "USED_NONCES",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_DEVICE_NONCE",
            columnNames = {"DEVICE_ID", "NONCE"}
        )
    }
)
public class UsedNonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DEVICE_ID", nullable = false)
    private String deviceId;

    @Column(name = "NONCE", nullable = false)
    private String nonce;

    public UsedNonce() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}