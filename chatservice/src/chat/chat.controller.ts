import { Controller, Delete, Get, Param, Put, Query } from '@nestjs/common';
import { get } from 'http';
import { ChatService } from './chat.service';

@Controller('chat')
export class ChatController {
  constructor(private readonly chatService: ChatService) {}
  @Get('public/message/:id')
  async getMessageByRoomId(
    @Param('id') ownerId: number,
    @Query('room_id') roomId: number,
    @Query('user_id') userId: number,
  ) {
    return await this.chatService.getChatMessageByRoomId(
      roomId,
      userId,
      ownerId,
    );
  }
  @Put('public/message/:id')
  async updateMessage(
    @Param('id') chatId: number,
    @Query('message') message: string,
  ) {
    return await this.chatService.updateMessage(chatId, message);
  }
  @Put('public/message/hide/:id')
  async hideMessageFromUser(
    @Param('id') chatId: number,
    @Query('user_id') userId: number,
  ) {
    return await this.chatService.hideMessageFromUser(chatId, userId);
  }
  @Delete('public/message/:id')
  async deleteMessage(@Param('id') chatId: number) {
    return await this.chatService.deleteMessage(chatId);
  }
}
