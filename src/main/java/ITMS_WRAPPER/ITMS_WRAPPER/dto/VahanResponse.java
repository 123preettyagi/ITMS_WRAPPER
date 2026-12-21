package ITMS_WRAPPER.ITMS_WRAPPER.dto;




public class VahanResponse {

    private boolean success;
    private String message;
    private Object data;

    // Getter and Setter for success
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    // Getter and Setter for message
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Getter and Setter for data
    public Object  getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    // Success response
    public static VahanResponse ok(Object data) {
        VahanResponse r = new VahanResponse();
        r.setSuccess(true);
        r.setMessage("OK");
        r.setData(data);
        return r;
    }

    // Error response
    public static VahanResponse error(String message) {
        VahanResponse r = new VahanResponse();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}
