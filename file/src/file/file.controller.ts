import {
  Controller,
  Post,
  Get,
  Param,
  UploadedFile,
  UseInterceptors,
  Body,
  Res,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import { FileService } from './file.service';
import { ApiResponse } from 'src/dto/response/api.response';
import express from 'express';

@Controller('files')
export class FileController {
  constructor(private readonly fileService: FileService) {}

  @Post('public/upload')
  @UseInterceptors(FileInterceptor('file'))
  async uploadFile(
    @Body('user_id') user_id: number,
    @Body('room_id') room_id: number,
    @Body('tag_user_id') tag_user_id: number[],
    @UploadedFile() file: Express.Multer.File,
  ): Promise<ApiResponse> {
    return await this.fileService.uploadFileRequest(
      user_id,
      room_id,
      tag_user_id,
      file,
    );
  }

  @Get('public/:name')
  async getFile(@Param('name') name: string, @Res() res: express.Response) {
    const stream = await this.fileService.getFileProxy(name);
    stream.pipe(res);
  }

  @Get('public/room/:room_id')
  async getFilesByRoom(
    @Param('room_id') room_id: number,
  ): Promise<ApiResponse> {
    return await this.fileService.getFileByRoomId(room_id);
  }

  @Get('public/room/:room_id/user/:user_id')
  async getFilesByUserInRoom(
    @Param('room_id') room_id: number,
    @Param('user_id') user_id: number,
  ): Promise<ApiResponse> {
    return await this.fileService.getFileByUserInRoom(room_id, user_id);
  }
}
