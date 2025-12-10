package Intershiptask3.Intershiptask3.dto;



// just get form the backend and send to frontend just for msg
public class RegisterResponse {

    private Long userId;
    private String message;

    public RegisterResponse() {}

    public RegisterResponse(Long userId, String message) {
        this.userId = userId;
        this.message = message;
    }

    // Getters & Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
