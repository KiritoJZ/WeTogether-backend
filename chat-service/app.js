import server from './src/server.js';
import { initSocket } from './src/services/socketService.js';
import config from './config/index.js';
import { SOCKET_EVENTS } from '../src/eventNames.js';

const io = initSocket(server);
const userSocketMap = new userSocketMap();

io.on('connection', (socket) => {
  console.log('客户端已通过 Socket.IO 连接');

  // 用户登录，记录用户 ID 与 socket 的映射
  socket.on(SOCKET_EVENTS.LOGIN, (userId) => {
    userSocketMap.set(userId, socket);
  });

  // 处理私聊消息
  socket.on(SOCKET_EVENTS.PRIVATE_MESSAGE, ({ to, message }) => {
    const targetSocket = userSocketMap.get(to);
    if (targetSocket) {
      targetSocket.emit(SOCKET_EVENTS.PRIVATE_MESSAGE, {
        from: socket.userId,
        message
      });
    }
  });

  // 用户断开连接，移除映射
  socket.on(SOCKET_EVENTS.DISCONNECT, () => {
    for (const [userId, userSocket] of userSocketMap.entries()) {
      if (userSocket === socket) {
        userSocketMap.delete(userId);
        break;
      }
    }
    console.log('客户端已断开 Socket.IO 连接');
  });
});

server.listen(config.httpPort, () => {
  console.log(`聊天服务运行在 ${config.serverDomain}:${config.httpPort}`);
});
