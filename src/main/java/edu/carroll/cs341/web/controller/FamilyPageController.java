package edu.carroll.cs341.web.controller;

import edu.carroll.cs341.jpa.model.Family;
import edu.carroll.cs341.jpa.model.User;
import edu.carroll.cs341.service.FamilyMembershipService;
import edu.carroll.cs341.service.FamilyService;
import edu.carroll.cs341.service.GamesOwnedService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles web requests for displaying a user's family information.
 * This controller retrieves the family associated with the logged-in user
 * and determines whether the user belongs to a family and administers it.
 * <p>
 * The controller adds the relevant information to the model so the
 * {@code familyPage} Thymeleaf view can display the appropriate content
 * based on the user's family membership and administrative status.
 *
 * <p><b>Sources Used:</b></p>
 * <ul>
 *   <li>ChatGPT – Assisted with reviewing and updating Javadoc comments for this file
 *   in conjunction with Max Montowski.
 *   All comments were reviewed by the author.</li>
 * </ul>
 */
@Controller
public class FamilyPageController {

    /**
     * Service used to retrieve family inofmration and check administrator permissions.
     */
    private final FamilyService familyService;

    /**
     * Service used to check family membership status.
     */
    private final FamilyMembershipService familyMembershipService;

    /**
     * Service used to retrieve family-owned games.
     */
    private final GamesOwnedService gamesOwnedService;

    /**
     * Logger used to record controller operations and validation outcomes.
     */
    private final Logger log = LoggerFactory.getLogger(FamilyPageController.class);

    /**
     * Constructs the controller with the services required to retrieve
     * family information and games owned by family members.
     *
     * @param familyService     service for family-related operations
     * @param gamesOwnedService service for retrieving family-owned games
     */
    public FamilyPageController(FamilyService familyService, GamesOwnedService gamesOwnedService, FamilyMembershipService familyMembershipService) {
        this.familyService = familyService;
        this.gamesOwnedService = gamesOwnedService;
        this.familyMembershipService = familyMembershipService;
    }

    /**
     * Displays the family page for the logged-in user.
     * Retrieves the user's family, determines whether the user is a family
     * member, checks administrator status, and retrieves the family's
     * owned games when a family exists.
     *
     * @param session the HTTP session containing the logged-in user
     * @param model   the model used to supply data to the view
     * @return the family page view, or a redirect to the login page
     * if no user is logged in
     */
    @GetMapping("/familyPage")
    public String familyPage(HttpSession session, Model model) {
        // Ensures the user is logged in, and if not redirects to the login page.
        User user = (User) session.getAttribute("loggedInUser");
        log.info("familyPage get: User '{}' requested family page", user);
        if (user == null) {
            log.warn("familyPage get: User not logged in");
            return "redirect:/login";
        }

        // Make the user available to the view for display and subsequent actions.
        model.addAttribute("user", user);

        // Retrieve the family associated with the user's accepted membership.
        Family family = familyMembershipService.getFamilyForUser(user);
        model.addAttribute("family", family);

        // A user is considered a family member when a family record is returned.
        model.addAttribute("isFamilyMember", family != null);

        // Only check administrator status when the user has an associated family.
        model.addAttribute("isFamilyAdmin", family != null && familyService.isFamilyAdmin(user, family));

        // Only retrieve games owned by the family if the user is a member of a family.
        if (family != null) {
            model.addAttribute("games", gamesOwnedService.getGamesOwnedByFamily(family));
        }
        return "familyPage";
    }

    /**
     * Removes the logged-in user from their family and redirects to the family page.
     *
     * @param session the HTTP session containing the logged-in user
     * @return a redirect to the family page, or the login page
     * if no user is logged in
     */
    @PostMapping("/leaveFamily")
    public String leaveFamily(HttpSession session) {
        // Ensures the user is logged in, and if not redirects to the login page.
        User user = (User) session.getAttribute("loggedInUser");
        log.info("leaveFamily post: User '{}' requested to leave family", user);
        if (user == null) {
            log.warn("leaveFamily post: User not logged in");
            return "redirect:/login";
        }

        // Removes the user from their family.
        familyMembershipService.leaveFamily(user);
        return "redirect:/familyPage";
    }
}
