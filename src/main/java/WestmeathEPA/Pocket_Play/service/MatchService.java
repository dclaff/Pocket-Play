package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.enums.MatchStatus;
import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.model.Match;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchScoreRequest;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchStatusRequest;
import WestmeathEPA.Pocket_Play.repository.CompetitionRepository;
import WestmeathEPA.Pocket_Play.repository.MatchRepository;
import WestmeathEPA.Pocket_Play.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final CompetitionRepository competitionRepository;
    private final UserRepository userRepository;

    @Autowired
    public MatchService(MatchRepository matchRepository, CompetitionRepository competitionRepository,
                        UserRepository userRepository){
        this.matchRepository = matchRepository;
        this.competitionRepository = competitionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new match for a specific competition.
     * @param "match" The match object to be created.
     * @param "competitionId" The id of the competition that the match belongs to.
     * @return The created match.
     * @throws "ResourceNotFoundException" if the specified competition or players do not exist.
     * @throws "IllegalArgumentExceotion" if a match with the same players and date already exist for that competition,
     * or if score/status consistency rules are violated.
     */
    public Match createMatch(Match match, Long competitionId){
        //1. Validate Competition existence
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with id: " + competitionId));
        match.setCompetition(competition);

        //2. Validate PlayerOne and PlayerTwo existence
        User playerOne = userRepository.findById(match.getPlayerOne().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Player One not found with id: " + match.getPlayerOne().getId()));
        match.setPlayerOne(playerOne);

        User playerTwo = userRepository.findById(match.getPlayerTwo().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Player Two not found with id: " + match.getPlayerTwo().getId()));
        match.setPlayerTwo(playerTwo);

        //3. Validate for duplicate matches
        //Check for both player orders (PlayerOne vs PlayerTwo AND PlayerTwo vs PlayerOne)
        boolean existsDuplicate = matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(
                    competitionId, match.getRoundNumber(), playerOne.getId(), playerTwo.getId());

        if(!existsDuplicate){
            existsDuplicate = matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(
                    competitionId, match.getRoundNumber(), playerTwo.getId(), playerOne.getId());
        }

        if(existsDuplicate){
            throw new IllegalArgumentException("This match already exists.");
        }

        //4. Validate Winner (if provided)
        if(match.getWinner() != null && match.getWinner().getId() != null){
            User winner = userRepository.findById(match.getWinner().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Winner not found with id: " + match.getWinner().getId()));
            if(!winner.equals(playerOne) && !winner.equals(playerTwo)){
                throw new IllegalArgumentException("Winner must be one of the participating players.");
            }
            match.setWinner(winner);
        }

        // TODO: Manage validation for matches that can end in a tie with no winner

        //5. Apply score and winner consistency rules based on match status AND competition type
        applyMatchStatusRules(match);

        return matchRepository.save(match);
    }

    /**
     * Retrieves a match by its ID.
     * @param "id" The ID of the match to retrieve.
     * @return The match found.
     * @throws "ResourceNotFoundException" if the match is not found.
     */
    public Match findMatchById(Long id){
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + id));
    }

    /**
     * Retrieves all matches.
     * @return A list of all matches.
     */
    public List<Match> findAllMatches(){
        return matchRepository.findAll();
    }

    /**
     * Retrieves all matches for a specific competition ID.
     * @param "competitionId" The ID of the competition.
     * @return A list of matches belonging to the specified competition.
     * @throws "ResourceNotFoundException" if the competition does not exist.
     */
    public List<Match> findMatchesByCompetitionId(Long competitionId){
        if(!competitionRepository.existsById(competitionId)){
            throw new ResourceNotFoundException("Competition not found with id: " + competitionId);
        }
        return matchRepository.findByCompetitionId(competitionId);
    }

    /**
     * Retrieves all matches for a specific competition name.
     * @param "competitionName" The name of the competition.
     * @return A list of matches belonging to the specified competition.
     * @throws "ResourceNotFoundException" if the competition does not exist.
     */
    public List<Match> findMatchesByCompetitionName(String competitionName){
        if(!competitionRepository.existsByName(competitionName)){
            throw new ResourceNotFoundException("Competition not found with name: " + competitionName);
        }
        return matchRepository.findByCompetitionName(competitionName);
    }

    /**
     * Retrieves matches by a specific round number within a competition.
     * @param "competitionId" The ID of the competition.
     * @param "roundNumber" The round number.
     * @return A list of matches for the specified round and competition.
     * @throws "ResourceNotFoundException" if the competition does not exist.
     */
    public List<Match> findMatchesByCompetitionIdAndRoundNumber(Long competitionId, int roundNumber){
        if(!competitionRepository.existsById(competitionId)){
            throw new ResourceNotFoundException("Competition not found with id: " + competitionId);
        }
        return matchRepository.findByCompetitionIdAndRoundNumber(competitionId, roundNumber);
    }

    /**
     * Retrieves matches by a specific round number within a competition.
     * @param "competitionName" The name of the competition.
     * @param "roundNumber" The round number.
     * @return A list of matches for the specified round and competition.
     * @throws "ResourceNotFoundException" if the competition does not exist.
     */
    public List<Match> findMatchesByCompetitionNameAndRoundNumber(String competitionName, int roundNumber){
        if(!competitionRepository.existsByName(competitionName)){
            throw new ResourceNotFoundException("Competition not found with name: " + competitionName);
        }
        return matchRepository.findByCompetitionNameAndRoundNumber(competitionName, roundNumber);
    }

    /**
     * Finds matches where a specific player is involved (either as Player One or Player Two).
     * @param "playerId" The ID of the player to search for.
     * @return A list of matches involving the specified player.
     * @throws "ResourceNotFoundException" if player does not exist.
     */
    public List<Match> findMatchesByPlayerId(Long playerId){
        if(!userRepository.existsById(playerId)){
            throw new ResourceNotFoundException("Player not found with id: " + playerId);
        }
        return matchRepository.findByPlayerOneIdOrPlayerTwoId(playerId, playerId);
    }

    /**
     * Updates an existing match.
     * @param "id" the ID of the match to update.
     * @param "matchDetails" The match object with updated details.
     * @return The updated match.
     * @throws "ResourceNotFoundException" if the match to update is not found,
     * or any referenced entities (competition, players, winner) are not found.
     * @throws "IllegalArgumentException" if scores/status consistency rules are violated or winner is invalid.
     */
    public Match updateMatch(Long id, Match matchDetails){
        Match existingMatch = matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + id));

        //Update Competition if changed (and validate new competition)
        //Note: Changing competition for an existing match might have broader implications depending on competiton rules.
        if(matchDetails.getCompetition() != null && matchDetails.getCompetition().getId() != null &&
        !existingMatch.getCompetition().getId().equals(matchDetails.getCompetition().getId())){
            Competition newCompetition = competitionRepository.findById(matchDetails.getCompetition().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("New Competition not found with id: " + matchDetails.getCompetition().getId()));
            existingMatch.setCompetition(newCompetition);
        }

        //Update Players if changed (and validate existence)
        if(matchDetails.getPlayerOne() != null && matchDetails.getPlayerOne().getId() != null &&
        !existingMatch.getPlayerOne().getId().equals(matchDetails.getPlayerOne().getId())){
            User newPlayerOne = userRepository.findById(matchDetails.getPlayerOne().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("New Player One not found with id: " + matchDetails.getPlayerOne().getId()));
            existingMatch.setPlayerOne(newPlayerOne);
        }

        if (matchDetails.getPlayerTwo() != null && matchDetails.getPlayerTwo().getId() != null &&
                !existingMatch.getPlayerTwo().getId().equals(matchDetails.getPlayerTwo().getId())) {
            User newPlayerTwo = userRepository.findById(matchDetails.getPlayerTwo().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("New Player Two not found with id: " + matchDetails.getPlayerTwo().getId()));
            existingMatch.setPlayerTwo(newPlayerTwo);
        }

        //Update Winner if changed (and validate existence and participation)
        if(matchDetails.getWinner() != null && matchDetails.getWinner().getId() != null){
            User newWinner = userRepository.findById(matchDetails.getWinner().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("New Winner not found with id: " + matchDetails.getWinner().getId()));
            if(!newWinner.equals(existingMatch.getPlayerOne()) && !newWinner.equals(existingMatch.getPlayerTwo())){
                throw new IllegalArgumentException("Winner must be one of the participating players.");
            }
            existingMatch.setWinner(newWinner);
        } else if (matchDetails.getWinner() == null) { //If winner is explicitly set to null
            existingMatch.setWinner(null);
        }

        //Update other fields
        existingMatch.setMatchDateTime(matchDetails.getMatchDateTime());
        existingMatch.setRoundNumber(matchDetails.getRoundNumber());
        existingMatch.setScorePlayerOne(matchDetails.getScorePlayerOne());
        existingMatch.setScorePlayerTwo(matchDetails.getScorePlayerTwo());
        existingMatch.setStatus(matchDetails.getStatus());

        //Apply score and winner consistency rules for updated match
        applyMatchStatusRules(existingMatch);

        return matchRepository.save(existingMatch);
    }

    /**
     * Updates the score of a specific match.
     * @param matchId The ID of the match to update.
     * @param scoreRequest The DTO containing the new scores.
     * @return The updated Match object.
     */
    public Match updateMatchScore(Long matchId, UpdateMatchScoreRequest scoreRequest){
        // 1. Find the existing match
        Match match = findMatchById(matchId);

        // 2. Apply Business Logic: Prevent score changes on finished or forfeited matches
        if (match.getStatus() != MatchStatus.IN_PROGRESS){
            throw new IllegalArgumentException("Match must be in progress for score to be updated. Current status: " + match.getStatus().toString());
        }

        // 3. Update the scores
        match.setScorePlayerOne(scoreRequest.getScorePlayerOne());
        match.setScorePlayerTwo(scoreRequest.getScorePlayerTwo());

        // 4. Save and return the updated match
        return matchRepository.save(match);
    }

    /**
     * Updates the status of a specific match.
     * @param matchId The ID of the match to update.
     * @param statusRequest The DTO containing the new status.
     * @return The updated Match object.
     */
    public Match updateMatchStatus(Long matchId, UpdateMatchStatusRequest statusRequest){
        // 1. Find the match to update
        Match match = findMatchById(matchId);
        MatchStatus newStatus = statusRequest.getStatus();

        // 2. Update the status
        match.setStatus(newStatus);

        // 3. If the match is finished, determine outcome/winner
        if (newStatus == MatchStatus.FINISHED){
            Integer score1 = match.getScorePlayerOne();
            Integer score2 = match.getScorePlayerTwo();

            if (score1 != null && score2 != null) {
                if (score1 > score2){
                    match.setWinner(match.getPlayerOne());
                } else if (score1 < score2) {
                    match.setWinner(match.getPlayerTwo());
                } else {
                    // Handle draws - for knockout this might be an issue, but for now we set winner to null
                    match.setWinner(null);
                }
            } else {
                // If scores are null when finishing a match, winner should be null
                match.setWinner(null);
            }
        } else {
            // If match status is reopened/altered, clear the winner
            match.setWinner(null);
        }
        return matchRepository.save(match);
    }

    /**
     * Deletes a match by its ID.
     * @param "id" The ID of the match to delete.
     * @throws "ResourceNotFoundException" if the match to delete if not found.
     */
    public void deleteMatch(Long id){
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + id));
        matchRepository.delete(match);
    }

    /**
     * Helper method to apply score and winner consistency rules based on match status.
     * @param "match" The match object to validate.
     * @throws "IllegalArgumentException" if consistency rules are violated.
     */
    private void applyMatchStatusRules(Match match){
        if(match.getStatus() == null){
            throw new IllegalArgumentException("Match status cannot be null.");
        }

        if (match.getCompetition() == null || match.getCompetition().getType() == null) {
            throw new IllegalArgumentException("Match must be associated with a competition and competition type.");
        }

        CompetitionType competitionType = match.getCompetition().getType();

        switch(match.getStatus()){
            case SCHEDULED:
            case POSTPONED:
                //Scores and winner must be null for scheduled or postponed matches
                if(match.getScorePlayerOne() != null || match.getScorePlayerTwo() != null){
                    throw new IllegalArgumentException("Scores must be null for SCHEDULED or POSTPONED matches.");
                }
                if(match.getWinner() != null){
                    throw new IllegalArgumentException("Winner cannot be set for SCHEDULED or POSTPONED matches.");
                }
                break;
            case IN_PROGRESS:
                //Scores can be null (0-0 start) or non-null (1-0, 2-1 etc.).
                //Winner must be null for in-progress matches.
                if(match.getWinner() != null){
                    throw new IllegalArgumentException("Winner cannot be set for IN_PROGRESS matches.");
                }
                break;
            case FINISHED:
                //Scores must be non-null for finished matches
                if(match.getScorePlayerOne() == null || match.getScorePlayerTwo() == null){
                    throw new IllegalArgumentException("Scores cannot be null for both players for FINISHED matches.");
                }

                //Conditional winner check based on competition type
                //In ROUND_ROBIN, draws are possible.
                if(competitionType == CompetitionType.ROUND_ROBIN){
                    //Winner can be null if scores are tied.
                    if(match.getScorePlayerOne().equals(match.getScorePlayerTwo())){
                        //Draw match, winner should be null.
                        if (match.getWinner() != null) {
                            throw new IllegalArgumentException("Winner must be null for draw matches.");
                        }
                    }
                    else{
                        //Not a draw, winner must be set
                        if(match.getWinner() == null){
                            throw new IllegalArgumentException("Winner must be set for FINISHED match.");
                        }
                    }
                } else if (competitionType == CompetitionType.KNOCKOUT) {
                    //In KNOCKOUT competitions, a winner is required (no draws).
                    if(match.getWinner() == null){
                        throw new IllegalArgumentException("Winner must be set for FINISHED matches.");
                    }
                    //Additionally, for KNOCKOUT, scores cannot be tied.
                    if(match.getScorePlayerOne().equals(match.getScorePlayerTwo())){
                        throw new IllegalArgumentException("Scores cannot be tied in KNOCKOUT competitions for FINISHED matches.");
                    }
                }
                else{
                    //Fallback for other competition types that might be added later, requiring a winner
                    if(match.getWinner() == null){
                        throw new IllegalArgumentException("Winner must be set for FINISHED matches.");
                    }
                }
                break;
            case FORFEIT:
                //Scores can be null or set (e.g. a default forfeit score like 6-0).
                //Winner must be set for FORFEITED matches.
                if(match.getWinner() == null){
                    throw new IllegalArgumentException("Winner must be set for FORFEITED matches,");
                }
                break;
            default:
                throw new IllegalArgumentException("Unhandled match status: " + match.getStatus());
        }
    }
}
