import { Injectable } from '@nestjs/common';
import { configMinio } from 'src/config/minio.config';
import * as Minio from 'minio';

@Injectable()
export class MinioClient {
  private readonly minioClient: Minio.Client;

  constructor() {
    this.minioClient = new Minio.Client(configMinio);
  }
  public async uploadFile(
    nameBucket: string,
    fileName: string,
    file: Express.Multer.File,
  ): Promise<void> {
    try {
      const fileStream = file.stream || Buffer.from(file.buffer);

      await this.minioClient.putObject(
        nameBucket,
        fileName,
        fileStream,
        file.size,
        { 'Content-Type': file.mimetype },
      );
      console.log('upload thanh cong');
    } catch (err) {
      console.error('Lỗi upload file:', err);
    }
  }
  public async DeleteFile(nameBucket: string, fileName: string): Promise<void> {
    try {
      await this.minioClient.removeObject(nameBucket, fileName);
      console.log('Xoá thành công!');
    } catch (err) {
      console.error('Lỗi xoá file:', err);
    }
  }
  public async getFile(nameBucket: string, fileName: string) {
    const stream = await this.minioClient.getObject(nameBucket, fileName);
    return stream;
  }
}
