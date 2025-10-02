import { Repository, FindOptionsRelations } from 'typeorm';

export class BaseRepository<Type extends object> {
  protected repository: Repository<Type>;
  constructor(repository: Repository<Type>) {
    this.repository = repository;
  }
  public async findAll(
    relations?: FindOptionsRelations<Type>,
  ): Promise<Type[]> {
    return await this.repository.find({ relations });
  }
  public async findOne(
    id: number,
    relations?: FindOptionsRelations<Type>,
  ): Promise<Type | null> {
    return await this.repository.findOne({
      where: { id } as any,
      relations,
    });
  }
  public async create(entity: any): Promise<Type> {
    return await this.repository.save(entity);
  }
  public async update(id: number, entity: any): Promise<void> {
    await this.repository.update(id as any, entity);
  }
  public async delete(id: number): Promise<void> {
    await this.repository.delete(id as any);
  }
}
