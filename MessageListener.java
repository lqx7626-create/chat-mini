import java.util.List;

public interface MessageListener {

    void onFriendsList(List<String> users);

    void onMessage(String message);
}
