import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';

import { ChatRepository } from './chat.repository';
import { Chat } from 'src/entity/chat.entity';
@Module({
  imports: [TypeOrmModule.forFeature([Chat])],
  providers: [ChatRepository],
  exports: [ChatRepository],
})
export class RepositoryModule {}
