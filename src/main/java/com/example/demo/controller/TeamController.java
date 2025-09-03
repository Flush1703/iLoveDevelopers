package com.example.demo.controller;


import com.example.demo.entity.Team;
import com.example.demo.entity.TeamInvitation;
import com.example.demo.entity.User;
import com.example.demo.repository.TeamInvitationRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.service.TeamService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@Controller
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private TeamInvitationRepository teamInvitationRepository;

    @GetMapping("/teams")
    public String showAllTeams(Model model){
        model.addAttribute("teams", teamService.getAllTeams());
        return "teams";
    }

    @GetMapping("/teams/create")
    public String showCreateTeamForm() {
        return "create-team";
    }

    @PostMapping("/teams/create")
    public String createTeam(@RequestParam String name, Principal principal){
        teamService.createTeam(name, principal);
        return "redirect:/teams";
    }

    @GetMapping("/teams/invitations")
    public String showInvitations(Model model, Principal principal) {
        User owner = userService.findUserForPrincipal(principal);  // importante: user DB con ID reale
        List<TeamInvitation> invitations = teamInvitationRepository
                .findByTeam_OwnerAndStatus(owner, TeamInvitation.Status.PENDING);
        model.addAttribute("invitations", invitations);
        return "invitations";
    }

    @PostMapping("/teams/invitations/respond")
    public String respondToInvitation(@RequestParam Long invitationId, @RequestParam boolean accepted, Principal principal) {
        teamService.respondToInvitation(invitationId, accepted, principal);
        return "redirect:/teams/invitations"; // o dove vuoi andare dopo
    }

    @PostMapping("/teams/{teamId}/invite")
    public String requestToJoinTeam(@PathVariable Long teamId, Principal principal) {
        teamService.requestJoin(teamId, principal);
        return "redirect:/teams";
    }

    @GetMapping("/my-team/manage/{teamId}")
    public String manageTeam(@PathVariable Long teamId, Principal principal, Model model) {
        Team team = teamRepository.findByIdWithMembers(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        User currentUser = userService.findUserForPrincipal(principal);
        if (!team.getOwner().equals(currentUser)) {
            return "redirect:/teams";
        }

        model.addAttribute("team", team);
        model.addAttribute("members", team.getMembers());
        model.addAttribute("user", currentUser);
        return "manage-team";
    }

    @PostMapping("/my-team/{teamId}/remove/{userId}")
    public String removeMember(@PathVariable Long teamId, @PathVariable Long userId, Principal principal) {
        teamService.deleteTeamUser(teamId, userId, principal);
        return "redirect:/my-teams/manage/" + teamId;
    }

    @GetMapping("/my-team")
    public String showMyTeams(Principal principal, Model model){
        User user = userService.findUserForPrincipal(principal);
        model.addAttribute("teams", teamRepository.findByOwner(user));
        model.addAttribute("user", user);
        return "my-team";
    }

}
