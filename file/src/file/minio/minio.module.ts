import { Module } from '@nestjs/common';
import { MinioClient } from './minio.client';

@Module({
  imports: [],
  providers: [MinioClient],
  exports: [MinioClient],
})
export class minioModule {}
