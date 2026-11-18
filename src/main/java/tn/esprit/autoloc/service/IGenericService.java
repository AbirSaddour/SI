package tn.esprit.autoloc.service;

import java.util.List;

public interface IGenericService<T, I>
        extends IReader<T, I>, IWriter<T, I>, IDeleter<I> {

    // Redéclaration explicite des méthodes héritées
    @Override
    T findById(I id);

    @Override
    List<T> findAll();

    @Override
    boolean check(T entity, boolean isNew);

    @Override
    T create(T entity);

    @Override
    T update(I id, T entity);

    @Override
    void deleteById(I id);
}
