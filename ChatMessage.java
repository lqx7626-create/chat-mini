public class ChatMessage {

    private String from;
    private String to;
    private String content;

    public ChatMessage(
        String from,
        String to,
        String content
    ) {
        this.from = from;
        this.to = to;
        this.content = content;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getContent() {
        return content;
    }
}
