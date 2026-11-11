package tn.esprit.autoloc.service;

public interface IDeleter<ID> {

    void deleteById(ID id);
}