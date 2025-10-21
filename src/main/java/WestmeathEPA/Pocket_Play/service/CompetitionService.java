package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.repository.CompetitionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompetitionService {

    private final CompetitionRepository competitionRepository;

    @Autowired
    public CompetitionService(CompetitionRepository competitionRepository){
        this.competitionRepository = competitionRepository;
    }

    /**
     * Creates a new competition
     * @param "competition" The competition object to be created.
     * @return The created competition
     */
    public Competition createCompetition(Competition competition){
        //1. Validation
        //Check to see if competition with same name already exists
        if(competitionRepository.existsByName(competition.getName())){
            throw new IllegalArgumentException("Competition with name '" + competition.getName() + "' already exists.");
        }
        //2. Save competition
        //Dates are set by @PrePersist/@PreUpdate
        return competitionRepository.save(competition);
    }

    /**
     * Retrieves a competition by its ID.
     * @param "id" The ID of the competition to be retrieved.
     * @return The competition found.
     * @throws "ResourceNotFoundException" if the competition is not found.
     */
    public Competition findCompetitionById(Long id){
        return competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition with id: " + id + " not found."));
    }

    /**
     * Retrieves a competition by its name.
     * @param "name" The name of the competition to retrieve.
     * @return The competition found.
     * @throws "ResourceNotFoundException" if the competition is not found.
     */
    public Competition findCompetitionByName(String name){
        return competitionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with name: " + name));
    }

    /**
     * Retrieves all competitions.
     * @return A list of all competitions.
     */
    public List<Competition> findAllCompetitions(){
        return competitionRepository.findAll();
    }

    /**
     * Updates an existing competition.
     * @param "id" The ID of the competition to be updated.
     * @param "competitionDetails" The competition object with updated details.
     * @return The updated competition.
     * @throws "ResourceNotFoundException" if the competition update is not found.
     */
    public Competition updateCompetition(Long id, Competition competitionDetails){
        //Validate that competition exists
        Competition competition = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition with id number: " + id + " not found"));

        //Update fields individually, can implement custom update method later
        competition.setName(competitionDetails.getName());
        competition.setType(competitionDetails.getType());
        competition.setStatus(competitionDetails.getStatus());
        competition.setStartDate(competitionDetails.getStartDate());
        competition.setEndDate(competitionDetails.getEndDate());
        //createdAt/updatedAt is set by @PrePersist/@PreUpdate and should not be set manually.

        return competitionRepository.save(competition);
    }

    /**
     * Deletes a competition by its ID.
     * @param "id" The ID of the competition to delete.
     * @throws "ResourceNotFoundException" if the competition to delete is not found.
     */
    public void deleteCompetition(Long id) {
        Competition competition = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with id: " + id));
        competitionRepository.delete(competition);
    }
}
