package ITMS_WRAPPER.ITMS_WRAPPER.dto;


/**
 * Request payload sent to the Vahan API.
 * Matches the JSON structure:
 * { "regNo": "AS01EC9705", "clientId": "<YourMerchantID>" }
 */

public class VahanRequest {

    private String regNo;
    private String clientId;

    // Default Constructor
    public VahanRequest() {
    }

    // Parameterized Constructor
    public VahanRequest(String regNo, String clientId) {
        this.regNo = regNo;
        this.clientId = clientId;
    }

    // Getter and Setter for regNo
    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    // Getter and Setter for clientId
    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
