package WestmeathEPA.Pocket_Play.controller;

import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.service.CompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/competitions") // Base path for all competition-related endpoints.
public class CompetitionController {

    private CompetitionService competitionService;

    @Autowired
    public CompetitionController(CompetitionService competitionService){
        this.competitionService = competitionService;
    }

    /**
     * Creates a new competition
     * @POST /api/competitions
     * @Param "competition" The competition object to create.
     * @return ResponseEntity with the created Competition and HttpStatus.CREATED.
     */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')") // Only ORGANIZER or ADMIN can create
    public ResponseEntity<Competition> createCompetition(@RequestBody @Valid Competition competition){
            Competition createdCompetition = competitionService.createCompetition(competition);
            return new ResponseEntity<>(createdCompetition, HttpStatus.CREATED);
    }

    /**
     * Retrieves all competitions.
     * @GET /api/competitions
     * @return ResponseEntity with a list of all Competitions and HttpStatus.OK.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view all competitions
    public ResponseEntity<List<Competition>> getAllCompetitions(){
        List<Competition> competitions = competitionService.findAllCompetitions();
        return new ResponseEntity<>(competitions, HttpStatus.OK);
    }

    /**
     * Retrieves a competition by its ID.
     * @GET /api/competitions/{competitionId}
     * @param "competitionId" The ID of the Competition to be retrieved.
     * @return ResponseEntity with the Competition found and HttpStatus.OK, or HttpStatus.NOT_FOUND if not found.
     */
    @GetMapping("/{competitionId}")
    @PreAuthorize("hasAnyRole('PLAYER', 'ORGANIZER', 'ADMIN')") // All authenticated users can view a specific competition
    public ResponseEntity<Competition> getCompetitionById(@PathVariable Long competitionId){
            Competition competition = competitionService.findCompetitionById(competitionId);
            return new ResponseEntity<>(competition, HttpStatus.OK);
    }

    /**
     * Updates an existing competition by its ID.
     * @PUT /api/competitions/{competitionId}
     * @param "competitionId" The ID of the Competition to be updated.
     * @param "competitionDetails" The updated competition object.
     * @return ResponseEntity with the updated Competition and HttpStatus.OK, or HttpStatus>NOT_FOUND if not found.
     */
    @PutMapping("/{competitionId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')") // Only ORGANIZER or ADMIN can update
    public ResponseEntity<Competition> updateCompetition(@PathVariable Long competitionId, @RequestBody @Valid Competition competitionDetails){
            Competition updatedCompetition = competitionService.updateCompetition(competitionId, competitionDetails);
            return new ResponseEntity<>(updatedCompetition, HttpStatus.OK);
    }

    /**
     * Deletes a competition by its ID.
     * @DELETE /api/competitions/{competitionId}
     * @param "competitionId" The ID of the Competition to be deleted.
     * @return ResponseEntity with HttpStatus.NO_CONTENT on successful deletion, or HttpStatus.NOT_FOUND if not found.
     */
    @DeleteMapping("/{competitionId}")
    @PreAuthorize("hasRole('ADMIN')") // Only ADMIN can delete
    public ResponseEntity<HttpStatus> deleteCompetition(@PathVariable Long competitionId){
            competitionService.deleteCompetition(competitionId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
