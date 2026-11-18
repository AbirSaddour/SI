package tn.esprit.autoloc.service;

public interface IWriter<T, I> {

    boolean check(T entity, boolean isNew);

    T create(T entity);

    T update(I id, T entity);
}