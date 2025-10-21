package WestmeathEPA.Pocket_Play.controller;

import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Match;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchScoreRequest;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchStatusRequest;
import WestmeathEPA.Pocket_Play.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // <-- NEW IMPORT
import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches") //Base path for all match-related endpoints
public class MatchController {

    private final MatchService matchService;

    @Autowired
    public MatchController(MatchService matchService){
        this.matchService = matchService;
    }

    /**
     * Creates a new match for a specific competition.
     * @POST /api/matches/competition/{competitionId}
     * @param match The match object to create (playerOne, playerTwo, roundNumber, matchDateTime, initial status).
     * @return ResponseEntity with the created Match and HttpStatus.CREATED.
     */
    @PostMapping("/competition/{competitionId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')") // Only ORGANIZER or ADMIN can create matches
    public ResponseEntity<Match> createMatch(@PathVariable Long competitionId, @RequestBody @Valid Match match){
            Match createdMatch = matchService.createMatch(match, competitionId);
            return new ResponseEntity<>(createdMatch, HttpStatus.CREATED);
    }

    /**
     * Retrieves all matches.
     * @GET /api/matches
     * @return ResponseEntity with a list of all Matches and HttpStatus.OK.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view all matches
    public ResponseEntity<List<Match>> getAllMatches(){
        List<Match> matches = matchService.findAllMatches();
        return new ResponseEntity<>(matches, HttpStatus.OK);
    }

    /**
     * Retrieves a match by its ID.
     * @GET /api/matches/{matchId}
     * @param matchId The ID of the match to be retrieved.
     * @return ResponseEntity with the Match found and HttpStatus.OK, or HttpStatus.NOT_FOUND if not found.
     */
    @GetMapping("/{matchId}")
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view a specific match
    public ResponseEntity<Match> getMatchById(@PathVariable Long matchId){
            Match match = matchService.findMatchById(matchId);
            return new ResponseEntity<>(match, HttpStatus.OK);
    }

    /**
     * Retrieves all matches belonging to a specific competition ID.
     * @GET /api/matches/by-competition/id/{competitionId}
     * @param competitionId The ID of the competition.
     * @return ResponseEntity with a list of matches and HttpStatus.OK, or HttpStatus.NOT_FOUND if competition not found.
     */
    @GetMapping("/by-competition/id/{competitionId}")
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view matches by competition
    public ResponseEntity<List<Match>> getMatchesByCompetitionId(@PathVariable Long competitionId) {
            List<Match> matches = matchService.findMatchesByCompetitionId(competitionId);
            return new ResponseEntity<>(matches, HttpStatus.OK);
    }

    /**
     * Retrieves all matches for a specific competition and round number.
     * @GET /api/matches/by-round/{competitionId}/{roundNumber}
     * @param competitionId The ID of the competition.
     * @param roundNumber The round number.
     * @return ResponseEntity with a list of matches and HttpStatus.OK.
     */
    @GetMapping("/by-round/{competitionId}/{roundNumber}")
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view matches by round
    public ResponseEntity<List<Match>> getMatchesByCompetitionIdAndRoundNumber(
            @PathVariable Long competitionId,
            @PathVariable Integer roundNumber) {
        List<Match> matches = matchService.findMatchesByCompetitionIdAndRoundNumber(competitionId, roundNumber);
        return new ResponseEntity<>(matches, HttpStatus.OK);
    }

    /**
     * Updates an existing match by its ID.
     * @PUT /api/matches/{matchId}
     * @param matchId The ID of the match to update.
     * @param matchDetails The updated match object.
     * @return ResponseEntity with the updated Match and HttpStatus.OK, or HttpStatus.NOT_FOUND if not found.
     */
    @PutMapping("/{matchId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')") // Only ORGANIZER or ADMIN can update matches
    public ResponseEntity<Match> updateMatch(@PathVariable Long matchId, @RequestBody @Valid Match matchDetails){
            Match updatedMatch = matchService.updateMatch(matchId, matchDetails);
            return new ResponseEntity<>(updatedMatch, HttpStatus.OK);
    }

    /**
     * Partially updates a match's score.
     * @PATCH /api/matches/{matchId}/score
     * @param matchId The ID of the match to update.
     * @param scoreRequest The request body with the new scores.
     * @return The updated Match.
     */
    @PatchMapping("/{matchId}/score")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<Match> updateMatchScore(
            @PathVariable Long matchId,
            @Valid @RequestBody UpdateMatchScoreRequest scoreRequest){
        Match updatedMatch = matchService.updateMatchScore(matchId, scoreRequest);
        return ResponseEntity.ok(updatedMatch);
    }

    /**
     * Partially updates a match's status.
     * @PATCH /api/matches/{matchId}/status
     * @param matchId The ID of the match to update.
     * @param statusRequest The request body with the new status.
     * @return The updated Match.
     */
    @PatchMapping("/{matchId}/status")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<Match> updateMatchStatus(
            @PathVariable Long matchId,
            @Valid @RequestBody UpdateMatchStatusRequest statusRequest) {
        Match updatedMatch = matchService.updateMatchStatus(matchId, statusRequest);
        return ResponseEntity.ok(updatedMatch);
    }

    /**
     * Deletes a match by its ID.
     * @DELETE /api/matches/{matchId}
     * @param matchId The ID of the match to delete.
     * @return ResponseEntity with HttpStatus.NO_CONTENT on successful deletion, or HttpStatus.NOT_FOUND if not found.
     */
    @DeleteMapping("/{matchId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')") // Only ORGANIZER or ADMIN can delete matches
    public ResponseEntity<HttpStatus> deleteMatch(@PathVariable Long matchId){
            matchService.deleteMatch(matchId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * TODO: Separate PATCH endpoints for specific updates like score and status
     * For example:
     * @PatchMapping("/{matchId}/score_status")
     * public ResponseEntity<Match> updateMatchScoreAndStatus(...) {...}
     * Can add this later if the generic PUT /matches/{matchId} becomes too complex or ambiguous
     */
}
