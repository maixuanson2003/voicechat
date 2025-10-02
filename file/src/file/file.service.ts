import { Injectable } from '@nestjs/common';
import { MinioClient } from './minio/minio.client';
import { FileRepository } from 'src/repository/file.repository';
import { ApiResponse } from 'src/dto/response/api.response';
import Stream from 'stream';
import { url } from 'inspector';

@Injectable()
export class FileService {
  private URL = 'http://localhost:4003';
  constructor(
    private readonly minionClient: MinioClient,
    private readonly fileRepository: FileRepository,
  ) {}
  public async uploadFileRequest(
    user_id: number,
    room_id: number,
    file: Express.Multer.File,
  ): Promise<ApiResponse> {
    const bucketName = 'filedoc';
    const objectName = file.originalname;
    const dataFile = {
      user_id: user_id,

      room_id: room_id,

      file_url: `${this.URL}/files/${objectName}`,
    };
    const response = await this.fileRepository.create(dataFile);
    await this.minionClient.uploadFile(bucketName, objectName, file);
    return new ApiResponse(
      {
        url: `${this.URL}/files/${objectName}`,
        msg: 'upload success',
      },
      true,
    );
  }
  public async getFileProxy(name: string): Promise<Stream.Readable> {
    const bucketName = 'filedoc';
    return await this.minionClient.getFile(bucketName, name);
  }
  public async getFileByRoomId(room_id: number): Promise<ApiResponse> {
    const files = await this.fileRepository.findByCondition(room_id, null);
    const response: any[] = [];
    for (const file of files) {
      response.push({
        id: file.id,
        url: file.file_url,
      });
    }
    return new ApiResponse(response, true);
  }
  public async getFileByUserInRoom(
    room_id: number,
    user_id: number,
  ): Promise<ApiResponse> {
    const files = await this.fileRepository.findByCondition(room_id, user_id);
    const response: any[] = [];
    for (const file of files) {
      response.push({
        id: file.id,
        url: file.file_url,
      });
    }
    return new ApiResponse(response, true);
  }
}
