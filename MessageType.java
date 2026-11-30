public enum MessageType {

    LOGIN,//LOGIN|username:向服务器请求登录

    LOGIN_OK,//LOGIN_OK:请求登陆成功

    LOGIN_FAIL,

    MSG,//MSG|message

    MSG_FROM,//MSG_FROM|user|message用户端收到的消息

    ERROR,//ERROR|错误类型

    LIST,//客户端对服务端：请求列表
        //服务端对客户端：LIST|user1|user2

    EXIT//向服务端发送退出请求

}
