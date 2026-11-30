import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

public class LoginFrame extends JFrame{
    public static void main(String[]args){
        
        JFrame frame=new JFrame("登录");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800,600);
        frame.setLocationRelativeTo(null);//使窗口居中
        JPanel root=new JPanel();
        frame.setContentPane(root);
        JLabel nameIn = new JLabel("账户名");

        JTextField textField=new JTextField(20);

        JButton logIn=new JButton("登入");
        logIn.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                String username = textField.getText();
                Client client=new Client();
                try{
                    client.connect(client.host,client.port);
                    boolean success = client.login(username);

                    if (success) {
                        // 进入聊天界面
                        MessageFrame messageframe = new MessageFrame(client);

                        messageframe.setVisible(true);
                        frame.dispose();
                    } else {
                        // 显示登录失败提示
                        JOptionPane.showMessageDialog(frame,
                            "登录失败！可能是用户名不合法或用户名重复。", "登录失败", JOptionPane.ERROR_MESSAGE);
                        client.disconnect();
                    }
                } catch(Exception ex){
                    JOptionPane.showMessageDialog(frame, "连接服务器失败！", "连接失败", JOptionPane.ERROR_MESSAGE);
                    
                }
            }
        });

        root.add(nameIn);
        root.add(textField);
        root.add(logIn);
        frame.setVisible(true);
    }
   
}
