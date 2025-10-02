import { Module } from '@nestjs/common';
import { minioModule } from './minio/minio.module';
import { RepositoryModule } from 'src/repository/repository.module';
import { FileService } from './file.service';
import { FileController } from './file.controller';

@Module({
  imports: [minioModule, RepositoryModule],
  providers: [FileService],
  controllers: [FileController],
  exports: [FileService],
})
export class FileModule {}
