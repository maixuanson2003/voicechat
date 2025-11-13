import { Injectable } from '@nestjs/common';
import { MinioClient } from './minio/minio.client';
import { FileRepository } from 'src/repository/file.repository';
import { ApiResponse } from 'src/dto/response/api.response';
import Stream from 'stream';
import { url } from 'inspector';
import { HttpService } from '@nestjs/axios';
import { firstValueFrom } from 'rxjs';
import {
  InternalServerErrorException,
  NotFoundException,
} from 'src/app.httpException';
@Injectable()
export class FileService {
  private URL = 'http://localhost:3000';
  private URL_SERVICE = 'http://user-app:4001';
  private URL_CHAT_SERVICE = 'http://chat-service:4004';
  constructor(
    private readonly minionClient: MinioClient,
    private readonly fileRepository: FileRepository,
    private readonly httpService: HttpService,
  ) {}
  public async uploadFileRequest(
    user_id: number,
    room_id: number,
    tag_user_id: number[],
    file: Express.Multer.File,
  ): Promise<ApiResponse> {
    const bucketName = 'filedoc';
    const objectName = file.originalname;
    try {
      const checkResponse = await firstValueFrom(
        this.httpService.get(
          `${this.URL_SERVICE}/users/public/room/exsits/${room_id}`,
        ),
      );
    } catch (err) {
      throw new NotFoundException();
    }
    const dataFile = {
      user_id: user_id,

      room_id: room_id,

      file_url: `${this.URL}/files/public/${objectName}`,
    };

    const response = await this.fileRepository.create(dataFile);
    try {
      const responseMessage = await firstValueFrom(
        this.httpService.post(
          `${this.URL_CHAT_SERVICE}/chat/public/message/add`,
          {
            message: dataFile.file_url,
            user_id: user_id,
            data_room_id: room_id,
            tag_user_ids: tag_user_id,
          },
          {
            headers: {
              'Content-Type': 'application/json',
            },
          },
        ),
      );
    } catch (err) {
      throw new InternalServerErrorException(err.message);
    }

    await this.minionClient.uploadFile(bucketName, objectName, file);
    return new ApiResponse(
      {
        url: `${this.URL}/files/public/${objectName}`,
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
