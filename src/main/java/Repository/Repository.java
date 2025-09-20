package Repository;




import Domain.Entity;

import java.util.ArrayList;
import java.util.List;

public class Repository<T extends Entity> {
    List<T> entities = new ArrayList<>();

    public T findById(int id) {
        for (T entity : entities) {
            if (entity.getId() == id){
                return entity;
            }
        }
        return null;
    }


    public void addEntity(T entityToAdd) throws Exception{
        if(findById(entityToAdd.getId()) != null){
            throw new Exception("Exista deja o entittate cu Id-ul dat");
        }
        entities.add(entityToAdd);
    }

    public T getEntityById(int id){
        for (T entity : entities){
            if(entity.getId() == id)
                return entity;
        }
        return null;
    }

    public void removeEntity(int id) throws Exception{
        T entityToDelete = getEntityById(id);
        if(entityToDelete == null){
            throw new Exception("Nu exista entitatea cu Id - ul dat.");
        }
        entities.remove(entityToDelete);
    }

    public ArrayList<T> getAllEntities(){
        return new ArrayList<>(entities);
    }

    public void updateEntity(int id, T entityToUpdate) throws Exception{
        T found = null;
        for (int i=0;i<entities.size();i++) {
            if (entities.get(i).getId() == id) {
                found = entities.get(i);
                entities.set(i, entityToUpdate);
                break;
            }
        }
        if (found == null) {
            throw new Exception("Entity not found-" + id);
        }
    }

    @Override
    public String toString() {
        return "Repository{" +
                "entities=" + entities +
                '}';
    }



}