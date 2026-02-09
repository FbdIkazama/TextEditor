package texteditor;

public class AIResponse {
    private String reply;
    private String status;

    public AIResponse() {}

    public AIResponse(String reply, String status) {
        this.reply = reply;
        this.status = status;
    }

    public String getReply() {
        return reply;
    }

    public String getStatus() {
        return status;
    }
}
