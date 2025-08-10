import { Server } from 'socket.io';
import { serverDomain, tcpPort, httpPort, allowedOrigins } from './config/index.js';

export const initSocket = (server) => {
  const io = new Server(server, {
    cors: {
      origin: allowedOrigins,
      methods: ["GET", "POST"]
    }
  });

  io.on('connection', (socket) => {
    console.log('客户端已通过 Socket.IO 连接');

    socket.on('disconnect', () => {
      console.log('客户端已断开 Socket.IO 连接');
    });
  });

  return io;
};