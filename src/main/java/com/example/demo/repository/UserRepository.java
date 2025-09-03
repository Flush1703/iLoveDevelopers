package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.teams WHERE u.username = :username")
    Optional<User> findByUsernameFetchTeams(@Param("username") String username);

    //Serve per caricare la pagina Home, altrimenti si crea un collo di bottiglia
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.teams t LEFT JOIN FETCH t.members WHERE u.username = :username")
    Optional<User> findByUsernameFetchTeamsAndMembers(String username);

    //Stessa cosa ma per i progetti, in questo modo si velocizza il flusso dell'applicazione
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.projects WHERE u.username = :username")
    Optional<User> findByUsernameFetchProjects(String username);
}

