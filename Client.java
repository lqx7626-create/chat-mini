import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Client {
    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    String host = "127.0.0.1";
    int port=8888;
    private boolean connected=false;
    private MessageListener listener;

    //设置消息监听器
    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
    }

    // 连接服务器
    public void connect(String host, int port) throws IOException {
        socket = new Socket();
    
        //连接服务器
        socket.connect(
            new InetSocketAddress(host, port),
            5000
        );

        //设置输入流
        in = new BufferedReader(
            new InputStreamReader(
                socket.getInputStream(),
                StandardCharsets.UTF_8
            )
        );
        //设置输出流
        out = new BufferedWriter(
            new OutputStreamWriter(
                socket.getOutputStream(),
                StandardCharsets.UTF_8
            )
        );

        connected = true;
    }

    // 登录
    public boolean login(String username) throws IOException {

        out.write("LOGIN|" + username);
        out.newLine();
        out.flush();

        String response = in.readLine();

        if (response == null) {
            connected = false;
            return false;
        }

        if (response.equals("LOGIN_OK")) {
            return true;
        }

        System.out.println("登录失败：" + response);
        return false;
    }
    

    // 发送私聊
    public synchronized void sendMessage(
        String to, String content) throws IOException {

    out.write("MSG|" + to + "|" + content);
    out.newLine();
    out.flush();
}

    // 启动消息接收线程
    public void startReceiving() {
        //创建接受线程
        Thread receiver = new Thread(() -> {

            try {
                String received;
                while ((received = in.readLine()) != null) {
                    System.out.println("收到原始数据：" + received);
                    if (received.startsWith("USERS|")) {

                        String data = received.substring(6);//c从第六位开始获取子字符串，也就是去除USERS

                        List<String> users = data.isEmpty()
                            ? new ArrayList<>()
                            : Arrays.asList(data.split("\\|"));
                            //如果用户列表数据为空，就创建一个空列表；否则按照 | 分割字符串，并将结果转成 List<String>。
                            //条件 ? 条件成立时的值 : 条件不成立时的值

                            if (listener != null) {
                                listener.onFriendsList(users);
                            }
                    } else {

                        if (listener != null) {
                            listener.onMessage(received);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("连接已断开");
            } finally {
                connected = false;
            }
        });
        receiver.start();
    }

    // 断开连接
    public synchronized void disconnect() {

        if (!connected) {
            return;
        }
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("客户端已断开连接");
        } catch (IOException e) {
            System.err.println(
                "关闭连接失败：" + e.getMessage()
            );
        }
    }

    //请求好友列表
    public synchronized void requestFriendsList()
        throws IOException {

        out.write("LIST");
        out.newLine();
        out.flush();
    }
}
