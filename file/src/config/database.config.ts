import { TypeOrmModuleOptions } from '@nestjs/typeorm';
import { File } from 'src/entity/file.entity';
export const configDb: TypeOrmModuleOptions = {
  type: 'mysql',
  host: process.env.HOST_DB || 'localhost',
  port: parseInt(process.env.PORT_DB || '3306', 10),
  username: process.env.USER_DB || 'root',
  password: process.env.PASS_DB || 'password',
  database: process.env.DATABASE || 'testdb',
  entities: [File],
  synchronize: true,
};
