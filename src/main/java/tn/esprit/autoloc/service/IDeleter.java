package tn.esprit.autoloc.service;

public interface IDeleter<I> {

    void deleteById(I id);
}