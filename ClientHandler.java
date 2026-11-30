//负责一个客户端的登录、消息接收、消息发送和退出
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;

    private String username;
    private ClientManager manager;

    //构造方法
    public ClientHandler(Socket socket, ClientManager manager)throws IOException {

        this.socket = socket;
        this.manager = manager;

        //初始化输入流
        in = new BufferedReader(
            new InputStreamReader(
                socket.getInputStream(),
                StandardCharsets.UTF_8
            )
        );
        //初始化输出流
        out = new BufferedWriter(
            new OutputStreamWriter(
                socket.getOutputStream(),
                StandardCharsets.UTF_8
            )
        );
    }

    //
    @Override
    public void run() {
        try {
            // 接收用户名
            if (!login()) {
                return;
            }
            // 持续接收消息
            String message;
            while ((message = in.readLine()) != null) {
                if (message.equals("LIST")) {
                    sendUserList();
                    } else {
                        String[] parts = message.split("\\|", 3);
                        if (parts.length == 3 && parts[0].equals("MSG")) {
                        String to = parts[1];
                        String content = parts[2];
                        handlePrivateMessage(to, content);
                    } else {
                        sendMessage("ERROR|消息格式错误");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("通信异常：" + e.getMessage());

        } finally {
            if (username != null) {
                manager.unregister(username, this);
                manager.broadcastUserList();
                
                System.out.println("执行注销：" + username);
            }try {
                socket.close();
                
            } catch (IOException e) {
                System.err.println("关闭连接失败：" + e.getMessage());
            }   
        } 
    }

    // 发送消息
    public synchronized void sendMessage(String message)
            throws IOException {

        out.write(message);
        out.newLine();
        out.flush();
    }

    //登录
    private boolean login() throws IOException {

        // 1. 接收客户端发送的第一条消息
        String message = in.readLine();

        // 2. 判断连接是否已经断开
        if (message == null) {
            return false;
        }

        // 3. 解析登录协议
        String[] parts = message.split("\\|", 2);

        // 4. 检查格式
        if (parts.length != 2 || !parts[0].equals("LOGIN")) {
            sendMessage("LOGIN_FAIL|协议格式错误");
            return false;
        }

        String name = parts[1];

        // 5. 验证用户名
        if (name.isBlank() || name.contains("\n")
            || name.contains("\r")||name.contains("|")) {
            sendMessage("LOGIN_FAIL|用户名不合法");
            return false;
        }
    
        // 6. 尝试注册
        boolean success = manager.register(name, this);

        if (!success) {
            sendMessage("LOGIN_FAIL|用户名已被占用");
            return false;
        }
    
        // 7. 登录成功
        username = name;
        sendMessage("LOGIN_OK");
        manager.broadcastUserList();

        return true;
    }

    //私发消息
    private void handlePrivateMessage(
        String to,
        String content) throws IOException {

        ClientHandler target = manager.findUser(to);

        //如果没有这个用户，返回错误
        if (target == null) {
            sendMessage("ERROR|用户不在线");
            return;
        }

        target.sendMessage(
            "MSG_FROM|" + username + "|" + content
        );
        System.out.println("服务器转发：" + username + " -> " + to + "：" + content);
    }

    //发送用户列表
    private void sendUserList() throws IOException {

        List<String> users = manager.getOnlineUsers();

        String response ="USERS|" + String.join("|", users);

        sendMessage(response);
    }
}