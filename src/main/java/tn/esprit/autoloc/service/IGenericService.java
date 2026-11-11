package tn.esprit.autoloc.service;

import java.util.List;

public interface IGenericService<T, ID>
        extends IReader<T, ID>, IWriter<T, ID>, IDeleter<ID> {

    // Redéclaration explicite des méthodes héritées
    @Override
    T findById(ID id);

    @Override
    List<T> findAll();

    @Override
    boolean check(T entity, boolean isNew);

    @Override
    T create(T entity);

    @Override
    T update(ID id, T entity);

    @Override
    void deleteById(ID id);
}
