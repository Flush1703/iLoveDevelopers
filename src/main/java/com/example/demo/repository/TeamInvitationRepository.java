package com.example.demo.repository;

import com.example.demo.entity.Team;
import com.example.demo.entity.TeamInvitation;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamInvitationRepository extends JpaRepository<TeamInvitation, Long> {
    List<TeamInvitation> findByInvitedAndStatus(User user, TeamInvitation.Status status);
    Optional<TeamInvitation> findByInvitedAndTeamAndStatus(User invited, Team team, TeamInvitation.Status status);
    //Ricorda l'uso dell'underscore
    List<TeamInvitation> findByTeam_OwnerAndStatus(User owner, TeamInvitation.Status status);
}
