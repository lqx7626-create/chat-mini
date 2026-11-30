import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class MessageFrame extends JFrame {

    private Client client;

    // 在线用户列表
    private JList<String> friendsListbox;
    private DefaultListModel<String> friendsModel;

    // 聊天记录列表
    private JList<String> chatListbox;

    // 用户名 -> 聊天记录
    private Map<String, DefaultListModel<String>> conversations
        = new HashMap<>();

    // 当前聊天对象
    private String currentUser;

    // 消息输入框
    private JTextField inputField;

    public MessageFrame(Client client) {

        this.client = client;

        setTitle("聊天");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. 初始化在线用户列表
        friendsModel = new DefaultListModel<>();
            //swing提供的数据类型，用于保存并管理JList中显示的数据

        friendsListbox = new JList<>(friendsModel);

        friendsListbox.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane friendsscrollPane =
            new JScrollPane(friendsListbox);

        friendsscrollPane.setPreferredSize(
            new Dimension(180, 0)
        );//setPreferreSize设置组件希望占用的推荐尺寸

        // 2. 初始化聊天记录区域
        chatListbox = new JList<>();
        JScrollPane chatscrollPane =
            new JScrollPane(chatListbox);

        // 3. 用户选择监听
        friendsListbox.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                String username =
                    friendsListbox.getSelectedValue();

                if (username != null) {

                    currentUser = username;

                    chatListbox.setModel(
                        getConversation(username)
                    );
                }
            }
        });

        // 4. 初始化输入区域
        inputField = new JTextField(20);
        JButton sendButton = new JButton("发送");

        JPanel inputPanel =
            new JPanel(new BorderLayout(5, 0));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        // 5. 发送消息
        sendButton.addActionListener(e -> sendCurrentMessage());

        inputField.addActionListener(e -> sendCurrentMessage());

        // 6. 添加组件
        add(friendsscrollPane, BorderLayout.WEST);
        add(chatscrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        // 7. 设置消息监听器
        client.setMessageListener(new MessageListener() {

            @Override
            public void onFriendsList(List<String> users) {

                SwingUtilities.invokeLater(() -> {

                    String selected = currentUser;

                    friendsModel.clear();

                    for (String user : users) {
                        friendsModel.addElement(user);
                    }
                    System.out.println("列表已刷新：" + users);
                    System.out.println("列表元素数量：" + friendsModel.size());
                    
                    // 刷新列表后尽量保留原来的选择
                    if (selected != null) {
                        friendsListbox.setSelectedValue(
                            selected, true
                        );
                    }
                });
            }

            @Override
            public void onMessage(String message) {

                String[] parts =
                    message.split("\\|", 3);

                if (parts.length == 3
                        && parts[0].equals("MSG_FROM")) {

                    String from = parts[1];
                    String content = parts[2];

                    SwingUtilities.invokeLater(() -> {

                        DefaultListModel<String> model =
                            getConversation(from);

                        model.addElement(
                            from + "：" + content
                        );
                    });
                }
            }
        });

        // 8. 启动接收线程
        client.startReceiving();

        // 9. 请求在线用户列表
        try {
            client.requestFriendsList();
        } catch (IOException e) {
            e.printStackTrace();
        }
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

        @Override
        public void windowClosing(WindowEvent e) {

            
            // 1. 断开客户端连接
            client.disconnect();

            // 2. 关闭窗口
            dispose();

            // 3. 退出程序
            System.exit(0);
    }
});
    }

    // 获取指定用户的聊天记录
    private DefaultListModel<String> getConversation(
            String username) {

        return conversations.computeIfAbsent(
            username,
            k -> new DefaultListModel<>()
        );
    }

    // 发送当前聊天对象的消息
    private void sendCurrentMessage() {

        String content = inputField.getText().trim();

        if (content.isEmpty() || currentUser == null) {
            return;
        }

        try {

            client.sendMessage(currentUser, content);

            getConversation(currentUser).addElement(
                "我：" + content
            );

            inputField.setText("");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "发送失败：" + e.getMessage()
            );
        }
    }
}
