import * as Minio from 'minio';

export const configMinio: Minio.ClientOptions = {
  endPoint: process.env.END_POINT_MINIO || 'localhost',
  port: parseInt(process.env.PORT_MINIO || '9000', 10),
  useSSL: process.env.MINIO_SSL === 'true',
  accessKey: process.env.ACCESS_KEY || 'minio',
  secretKey: process.env.SECRET_KEY || 'minio123',
};
