package org.example.auth.repositories;


import org.example.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);
}
/*
 * UserRepository primește automat, fără a scrie o singură metodă, următoarele operații CRUD:*
 * save(User user): Pentru a salva sau actualiza un utilizator.*
 * findById(UUID id): Pentru a căuta un utilizator după ID.*
 * findAll(): Pentru a returna o listă cu toți utilizatorii.
 * delete(User user) / deleteById(UUID id): Pentru a șterge utilizatori.
 * count() / existsById(UUID id): Pentru operațiuni de numărare și verificare a existenței.
 * **/