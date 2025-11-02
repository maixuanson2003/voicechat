import { HttpException, HttpStatus } from '@nestjs/common';

export class AppTestException extends HttpException {
  constructor() {
    super('Custom error from AppTestException', HttpStatus.BAD_REQUEST);
  }
}

export class NotFoundException extends HttpException {
  constructor(message?: string) {
    super(message || 'Resource not found', HttpStatus.NOT_FOUND);
  }
}

export class UnauthorizedException extends HttpException {
  constructor(message?: string) {
    super(message || 'Unauthorized access', HttpStatus.UNAUTHORIZED);
  }
}

export class ForbiddenException extends HttpException {
  constructor(message?: string) {
    super(message || 'Forbidden resource', HttpStatus.FORBIDDEN);
  }
}

export class ConflictException extends HttpException {
  constructor(message?: string) {
    super(message || 'Conflict occurred', HttpStatus.CONFLICT);
  }
}

export class InternalServerErrorException extends HttpException {
  constructor(message?: string) {
    super(message || 'Internal server error', HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
