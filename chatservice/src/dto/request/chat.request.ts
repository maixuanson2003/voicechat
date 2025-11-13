export class ChatRequest {
  message: string;
  user_id: number;
  data_room_id: number;

  tag_user_ids: number[];

  constructor(
    message: string,
    user_id: number,
    data_room_id: number,
    tag_user_ids: number[],
  ) {
    this.message = message;
    this.user_id = user_id;
    this.data_room_id = data_room_id;
    this.tag_user_ids = tag_user_ids;
  }
}
