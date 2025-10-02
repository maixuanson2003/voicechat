import { File } from 'src/entity/file.entity';
import { BaseRepository } from './base.repository';
import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
@Injectable()
export class FileRepository extends BaseRepository<File> {
  constructor(
    @InjectRepository(File)
    private readonly fileRepo: Repository<File>,
  ) {
    super(fileRepo);
  }
  public async findByCondition(
    room_id: number | null,
    user_id: number | null,
  ): Promise<File[]> {
    const data = {};
    if (room_id) {
      Object.assign(data, { room_id });
    }
    if (user_id) {
      Object.assign(data, { user_id });
    }
    const files = await this.fileRepo.find({ where: data as any });
    return files;
  }
}
