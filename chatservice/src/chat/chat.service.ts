import { Injectable } from '@nestjs/common';
import { NotFoundException } from 'app.httpException';
import { ApiResponse } from 'src/dto/response/api.response';
import { ChatRepository } from 'src/repository/chat.repository';

@Injectable()
export class ChatService {
  constructor(private readonly chatRepository: ChatRepository) {}

  public async saveChatMessage(
    message: string,
    user_id: number,
    room_id: number,
    tag_user_ids?: number[],
  ) {
    const chat = this.chatRepository.create({
      message,
      userId: user_id,
      roomId: room_id,
      tag: tag_user_ids,
    });
    return new ApiResponse(
      {
        message: 'Chat message saved successfully',
        res: chat,
      },
      true,
    );
  }
  public async getChatMessageByRoomId(
    room_id: number | null,
    user_id: number | null,
    owner_id: number,
  ) {
    const chats = await this.chatRepository.findRoom(room_id, user_id);
    const ListChat = chats.map((chat) => {
      const hide = chat.hide || [];
      if (hide.includes(owner_id) || chat.isDeleted) {
        return null;
      }
      return {
        id: chat.id,
        message: chat.message,
        userId: chat.userId,
        roomId: chat.roomId,
      };
    });
    return new ApiResponse(
      {
        message: 'get list chat successfully',
        data: ListChat,
      },
      true,
    );
  }
  public async hideMessageFromUser(chat_id: number, user_id: number) {
    const chat = await this.chatRepository.findOne(chat_id);
    if (!chat) {
      throw new Error('Chat message not found');
    }
    let hides = chat.hide || [];
    if (!hides.includes(user_id)) {
      hides.push(user_id);
    } else {
      hides = hides.filter((id) => id !== user_id);
    }
    chat.hide = hides;
    await this.chatRepository.update(chat_id, { hide: chat.hide });
    return new ApiResponse(
      {
        message: 'action success fully',
        data: chat,
      },
      true,
    );
  }
  public async updateMessage(chat_id: number, newMessage: string) {
    const chat = await this.chatRepository.findOne(chat_id);
    if (!chat) {
      throw new NotFoundException();
    }
    chat.message = newMessage;
    await this.chatRepository.update(chat_id, { message: newMessage });
    return new ApiResponse(
      {
        message: 'update message successfully',
      },
      true,
    );
  }
  public async deleteMessage(chat_id: number) {
    const chat = await this.chatRepository.findOne(chat_id);
    if (!chat) {
      throw new NotFoundException();
    }
    chat.isDeleted = true;
    await this.chatRepository.update(chat_id, { isDeleted: true });
    return new ApiResponse(
      {
        message: 'delete message successfully',
      },
      true,
    );
  }
}
