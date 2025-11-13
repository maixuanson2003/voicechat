import {
  Body,
  Controller,
  Delete,
  Get,
  Param,
  Post,
  Put,
  Query,
} from '@nestjs/common';
import { get } from 'http';
import { ChatService } from './chat.service';
import { ChatGateway } from './chat.gateway';
import { ChatRequest } from 'src/dto/request/chat.request';

@Controller('chat')
export class ChatController {
  constructor(
    private readonly chatService: ChatService,
    private readonly chatGateway: ChatGateway,
  ) {}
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
  @Post('public/message/add')
  async addMessage(@Body() chatBody: ChatRequest) {
    const { data_room_id, message, tag_user_ids, user_id } = chatBody;
    return await this.chatService.saveChatMessage(
      message,
      user_id,
      data_room_id,
      this.chatGateway.server,
      tag_user_ids,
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
