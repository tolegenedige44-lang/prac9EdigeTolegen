package kz.university.spring.repository;

import kz.university.spring.model.User;

public interface UserRepository {
    void save(User user);
}