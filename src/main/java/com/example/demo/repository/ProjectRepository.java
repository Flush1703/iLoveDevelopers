package com.example.demo.repository;

import com.example.demo.entity.Project;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByUser (User user);
    //Il metodo findById già esiste in JpaRepository

    //fetch progetti con users
    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.user")
    List<Project> findAllWithUser();

}
