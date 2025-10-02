import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';

import { FileRepository } from './file.repository';
import { File } from 'src/entity/file.entity';

@Module({
  imports: [TypeOrmModule.forFeature([File])],
  providers: [FileRepository],
  exports: [FileRepository],
})
export class RepositoryModule {}
