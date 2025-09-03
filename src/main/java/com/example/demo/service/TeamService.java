package com.example.demo.service;

import com.example.demo.entity.Team;
import com.example.demo.entity.TeamInvitation;
import com.example.demo.entity.User;
import com.example.demo.repository.TeamInvitationRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.ReadOnlyBufferException;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamInvitationRepository teamInvitationRepository;

    public Team createTeam(String name, Principal principal){
        User owner = userService.findUserForPrincipal(principal);
        Team team = new Team();
        team.setName(name);
        team.setOwner(owner);
        team.getMembers().add(owner);
        return teamRepository.save(team);
    }

    public void inviteUser(Long teamId, String usernameInvitato, Principal principal) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!team.getOwner().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        if (team.getMembers().size() >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Team pieno");
        }

        User invited = userRepository.findByUsername(usernameInvitato)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // Verifica se esiste già un invito pendente
        Optional<TeamInvitation> existing = teamInvitationRepository.findByInvitedAndTeamAndStatus(
                invited, team, TeamInvitation.Status.PENDING);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invito già inviato");
        }

        TeamInvitation invitation = new TeamInvitation();
        invitation.setTeam(team);
        invitation.setInvited(invited);
        invitation.setStatus(TeamInvitation.Status.PENDING);
        teamInvitationRepository.save(invitation);
    }

    public List<Team> getAllTeams(){
        return teamRepository.findAll();
    }

    public List<TeamInvitation> getPendingInvitationsForUser(Principal principal) {
        User user = userService.findUserForPrincipal(principal);
        return teamInvitationRepository.findByInvitedAndStatus(user, TeamInvitation.Status.PENDING);
    }

    @Transactional
    public void respondToInvitation(Long invitationId, boolean accepted, Principal principal) {
        TeamInvitation invitation = teamInvitationRepository.findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invito non trovato"));

        if (accepted) {
            invitation.setStatus(TeamInvitation.Status.ACCEPTED);
            Team team = invitation.getTeam();
            User invitedUser = invitation.getInvited();
            team.getMembers().add(invitedUser); // aggiungi l’utente al team
        } else {
            invitation.setStatus(TeamInvitation.Status.REJECTED);
        }

        teamInvitationRepository.save(invitation);  // salva l’invito aggiornato
    }

    @Transactional
    public void requestJoin(Long teamId, Principal principal) {
        User user = userService.findUserForPrincipal(principal);
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // Controlla se è già membro
        if (team.getMembers().contains(user)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sei già nel team.");
        }

        // Controlla se esiste già un invito pendente
        Optional<TeamInvitation> existing = teamInvitationRepository.findByInvitedAndTeamAndStatus(user, team, TeamInvitation.Status.PENDING);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Hai già inviato una richiesta.");
        }

        // Crea nuova richiesta (invito)
        TeamInvitation invitation = new TeamInvitation();
        invitation.setInvited(user);
        invitation.setTeam(team);
        invitation.setStatus(TeamInvitation.Status.PENDING);
        teamInvitationRepository.save(invitation);
    }

    @Transactional
    public void deleteTeamUser(Long teamId,  Long userId, Principal principal){
        User deletedUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        User requester = userService.findUserForPrincipal(principal);

        //Filtra i team dove requester è il proprietario
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if(team.getMembers().contains(deletedUser)){
            if (team.getOwner().getId().equals(deletedUser.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Non puoi eliminare te stesso dal team che possiedi");
            }
            team.getMembers().remove(deletedUser);
            //Aggiorna la repository
            teamRepository.save(team);
        }
    }
}
