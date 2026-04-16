package service;

import adapter.DatabaseStorage;
import adapter.PersistInterface;
import domain.EntityInterface;

import java.util.ArrayList;
import java.util.UUID;

public class ProductService implements ServiceInterface{
    PersistInterface armnazenamento = new DatabaseStorage();


    @Override
    public void create(EntityInterface entity) {
        this.armnazenamento.save(entity);
    }

    @Override
    public void delete(EntityInterface entity) {
        this.armnazenamento.delete(entity);
    }

    @Override
    public void listAll() {
        ArrayList<EntityInterface> dados = armnazenamento.listAll();
        for (int i = 0; i < dados.size(); i++) {
            IO.println(dados.get(i));
        }
    }

    @Override
    public EntityInterface getById(UUID id) {
        return armnazenamento.findOneById(id);
    }

    public UUID generateUUID(){
        return UUID.randomUUID();
    }

}