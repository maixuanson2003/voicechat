import {
  WebSocketGateway,
  WebSocketServer,
  SubscribeMessage,
  MessageBody,
  ConnectedSocket,
  OnGatewayConnection,
  OnGatewayDisconnect,
} from '@nestjs/websockets';
import { ChatService } from './chat.service';
import { Server, Socket } from 'socket.io';
@WebSocketGateway({
  cors: {
    origin: '*',
  },
})
export class ChatGateway implements OnGatewayConnection, OnGatewayDisconnect {
  @WebSocketServer()
  server: Server;
  constructor(private readonly chatService: ChatService) {}
  handleDisconnect(client: Socket) {
    const roomId = client.handshake.query.roomId as string;
    if (roomId) {
      client.leave(roomId);
      this.server
        .to(roomId)
        .emit('receive_message', `Client ${client.id} left room ${roomId}`);
    }
  }
  handleConnection(client: Socket, ...args: any[]) {
    const roomId = client.handshake.query.roomId as string;
    if (roomId) {
      client.join(roomId);
      this.server
        .to(roomId)
        .emit('receive_message', `Client ${client.id} joined room ${roomId}`);
    }
  }
  @SubscribeMessage('send_message')
  async handleSendMessage(
    @MessageBody() data: any,
    @ConnectedSocket() client: Socket,
  ) {
    const room_id = client.handshake.query.roomId as string;
    const data_room_id = Number(room_id);
    const { message, user_id, tag_user_ids } = data;
    const response = await this.chatService.saveChatMessage(
      message,
      user_id,
      data_room_id,
      this.server,
      tag_user_ids,
    );
    // this.server.to(room_id).emit('receive_message', response);
  }
}
