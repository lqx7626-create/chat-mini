//管理在线用户、查找接收者、转发消息
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ClientManager {
    
    private final ConcurrentHashMap<String, ClientHandler> onlineUsers =new ConcurrentHashMap<>();
    // 保存用户名与连接处理器的对应关系

    // 注册用户
    public boolean register(
        String username,
        ClientHandler handler
    ) {
        // 若用户名未被占用且不为空，则注册成功
        if (onlineUsers.putIfAbsent(username, handler) == null) {
            return true;
        }

        System.out.println("不能重名");
        return false;
    }

    // 查找用户
    public ClientHandler findUser(String username) {
        //
        return onlineUsers.get(username); 
    }

    // 注销用户
    public void unregister(
        String username,
        ClientHandler handler
    ) {
        onlineUsers.remove(username,handler);
        // 从列表中删去
    }

    // 判断用户是否在线
    public boolean isOnline(String username) {
        return onlineUsers.containsKey(username);
    }

    // 获取在线人数
    public int getOnlineCount() {
        return onlineUsers.size();
    }

    //获取在线用户名
    public List<String> getOnlineUsers(){
        return new ArrayList<>(onlineUsers.keySet());
    }
    
    //广播用户列表
    public void broadcastUserList() {
        List<String> users = getOnlineUsers();
        
        String message = "USERS|" + String.join("|", users);
        System.out.println("广播内容：" + message);
        for (ClientHandler handler : onlineUsers.values()) {
            try {
                handler.sendMessage(message);
            } catch (IOException e) {
                System.err.println("用户列表发送失败：" + e.getMessage());
            }
        }
    }

}

