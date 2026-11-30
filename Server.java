//启动服务器、监听端口、创建处理线程
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;//字符串编码常量

public class Server{
    //设置端口号
    private static final int PORT=8888;
    public static void main(String[]args) throws Exception{
        //离开这个 try 代码块时，自动关闭 server。如果端口已被占用，创建时会抛出异常。
        try(ServerSocket server = new ServerSocket(PORT)){
            System.out.println("服务端已启动，端口：" + PORT);
            
            
            //服务器始终保持等待连接
            ClientManager manager = new ClientManager();

            while (true) {
                Socket socket = server.accept();
                ClientHandler handler =new ClientHandler(socket, manager);
                new Thread(handler).start();
            }
                //Runnable task = () -> handleClient(client);
                //Thread thread = new Thread(task);
                //thread.start();
            }catch (IOException e){
                System.err.println("服务端异常：" + e.getMessage());
        }
    }
    

}
