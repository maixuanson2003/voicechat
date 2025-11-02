export class ApiResponse {
  data: any;
  success: boolean;

  constructor(data: any, success: boolean) {
    this.data = data;
    this.success = success;
  }
}
