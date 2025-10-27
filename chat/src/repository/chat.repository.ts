import { Chat } from 'src/entity/chat.entity';
import { BaseRepository } from './base.repository';
import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { FindOptionsRelations, Repository } from 'typeorm';
@Injectable()
export class ChatRepository extends BaseRepository<Chat> {
  constructor(
    @InjectRepository(Chat)
    private readonly chatRepo: Repository<Chat>,
  ) {
    super(chatRepo);
  }
  public async findRoom(
    room_id: number | null,
    user_id: number | null,
    relations?: FindOptionsRelations<Chat>,
  ): Promise<Chat[]> {
    const query = {};
    if (room_id !== null) {
      Object.assign(query, { roomId: room_id });
    }
    if (user_id !== null) {
      Object.assign(query, { userId: user_id });
    }
    return this.chatRepo.find({
      where: query,
      relations,
    });
  }
}
