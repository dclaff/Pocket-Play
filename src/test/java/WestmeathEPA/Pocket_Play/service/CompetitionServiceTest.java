package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.repository.CompetitionRepository;
import WestmeathEPA.Pocket_Play.enums.CompetitionType; // Import CompetitionType
import WestmeathEPA.Pocket_Play.enums.CompetitionStatus; // Import CompetitionStatus

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompetitionService Unit Tests")
class CompetitionServiceTest {

    @Mock
    private CompetitionRepository competitionRepository;

    @InjectMocks
    private CompetitionService competitionService;

    private Competition testCompetition;
    private Competition anotherCompetition;

    @BeforeEach
    void setUp() {
        testCompetition = new Competition();
        testCompetition.setId(1L);
        testCompetition.setName("Local Championship");
        // Removed .setDescription()
        testCompetition.setType(CompetitionType.ROUND_ROBIN); // Set type
        testCompetition.setStatus(CompetitionStatus.ACTIVE); // Set status
        testCompetition.setStartDate(LocalDateTime.of(2025, 1, 1, 9, 0));
        testCompetition.setEndDate(LocalDateTime.of(2025, 12, 31, 17, 0));
        // createdAt and updatedAt are handled by @CreatedDate/@LastModifiedDate

        anotherCompetition = new Competition();
        anotherCompetition.setId(2L);
        anotherCompetition.setName("National League");
        // Removed .setDescription()
        anotherCompetition.setType(CompetitionType.KNOCKOUT); // Set type
        anotherCompetition.setStatus(CompetitionStatus.PLANNED); // Set status
        anotherCompetition.setStartDate(LocalDateTime.of(2025, 3, 1, 10, 0));
        anotherCompetition.setEndDate(LocalDateTime.of(2025, 11, 30, 18, 0));
    }

    @Test
    @DisplayName("Should create a new competition successfully")
    void shouldCreateCompetitionSuccessfully() {
        // Given
        when(competitionRepository.existsByName(testCompetition.getName())).thenReturn(false);
        when(competitionRepository.save(any(Competition.class))).thenReturn(testCompetition);

        // When
        Competition createdCompetition = competitionService.createCompetition(testCompetition);

        // Then
        assertThat(createdCompetition).isNotNull();
        assertThat(createdCompetition.getName()).isEqualTo("Local Championship");
        // Assert type and status as well
        assertThat(createdCompetition.getType()).isEqualTo(CompetitionType.ROUND_ROBIN);
        assertThat(createdCompetition.getStatus()).isEqualTo(CompetitionStatus.ACTIVE);

        verify(competitionRepository, times(1)).existsByName(testCompetition.getName());
        verify(competitionRepository, times(1)).save(testCompetition);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when creating competition with existing name")
    void shouldThrowExceptionWhenCreatingCompetitionWithExistingName() {
        // Given
        when(competitionRepository.existsByName(testCompetition.getName())).thenReturn(true);

        // When & Then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            competitionService.createCompetition(testCompetition);
        });

        assertThat(thrown.getMessage()).isEqualTo("Competition with name 'Local Championship' already exists.");
        verify(competitionRepository, times(1)).existsByName(testCompetition.getName());
        verify(competitionRepository, never()).save(any(Competition.class)); // Ensure save was not called
    }

    @Test
    @DisplayName("Should find competition by ID successfully")
    void shouldFindCompetitionByIdSuccessfully() {
        // Given
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(testCompetition));

        // When
        Competition foundCompetition = competitionService.findCompetitionById(1L);

        // Then
        assertThat(foundCompetition).isNotNull();
        assertThat(foundCompetition.getId()).isEqualTo(1L);
        assertThat(foundCompetition.getName()).isEqualTo("Local Championship");
        verify(competitionRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when finding non-existent competition by ID")
    void shouldThrowExceptionWhenFindingNonExistentCompetitionById() {
        // Given
        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            competitionService.findCompetitionById(99L);
        });

        assertThat(thrown.getMessage()).isEqualTo("Competition with id: 99 not found.");
        verify(competitionRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should find competition by name successfully")
    void shouldFindCompetitionByNameSuccessfully() {
        // Given
        when(competitionRepository.findByName("Local Championship")).thenReturn(Optional.of(testCompetition));

        // When
        Competition foundCompetition = competitionService.findCompetitionByName("Local Championship");

        // Then
        assertThat(foundCompetition).isNotNull();
        assertThat(foundCompetition.getName()).isEqualTo("Local Championship");
        verify(competitionRepository, times(1)).findByName("Local Championship");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when finding non-existent competition by name")
    void shouldThrowExceptionWhenFindingNonExistentCompetitionByName() {
        // Given
        when(competitionRepository.findByName("NonExistent")).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            competitionService.findCompetitionByName("NonExistent");
        });

        assertThat(thrown.getMessage()).isEqualTo("Competition not found with name: NonExistent");
        verify(competitionRepository, times(1)).findByName("NonExistent");
    }

    @Test
    @DisplayName("Should find all competitions successfully")
    void shouldFindAllCompetitionsSuccessfully() {
        // Given
        List<Competition> competitions = Arrays.asList(testCompetition, anotherCompetition);
        when(competitionRepository.findAll()).thenReturn(competitions);

        // When
        List<Competition> foundCompetitions = competitionService.findAllCompetitions();

        // Then
        assertThat(foundCompetitions).isNotNull();
        assertThat(foundCompetitions).hasSize(2);
        assertThat(foundCompetitions).containsExactlyInAnyOrder(testCompetition, anotherCompetition);
        verify(competitionRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no competitions exist")
    void shouldReturnEmptyListWhenNoCompetitionsExist() {
        // Given
        when(competitionRepository.findAll()).thenReturn(List.of());

        // When
        List<Competition> foundCompetitions = competitionService.findAllCompetitions();

        // Then
        assertThat(foundCompetitions).isNotNull();
        assertThat(foundCompetitions).isEmpty();
        verify(competitionRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update an existing competition successfully")
    void shouldUpdateCompetitionSuccessfully() {
        // Given
        Competition updatedDetails = new Competition();
        updatedDetails.setName("New Local Championship Name");
        // Removed .setDescription()
        updatedDetails.setType(CompetitionType.KNOCKOUT);     // Set updated type
        updatedDetails.setStatus(CompetitionStatus.FINISHED); // Set updated status
        updatedDetails.setStartDate(LocalDateTime.of(2025, 1, 1, 9, 0)); // Keep same start date
        updatedDetails.setEndDate(LocalDateTime.of(2026, 12, 31, 17, 0)); // Update end date

        // Mock the findById to return the existing competition
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(testCompetition));
        // Mock save to return the updated competition
        when(competitionRepository.save(any(Competition.class))).thenReturn(testCompetition);

        // When
        Competition result = competitionService.updateCompetition(1L, updatedDetails);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(updatedDetails.getName());
        assertThat(result.getType()).isEqualTo(updatedDetails.getType());         // Assert updated type
        assertThat(result.getStatus()).isEqualTo(updatedDetails.getStatus());     // Assert updated status
        assertThat(result.getEndDate()).isEqualTo(updatedDetails.getEndDate());
        // Verify findById was called to get the existing competition
        verify(competitionRepository, times(1)).findById(1L);
        // Verify save was called with the updated competition object
        verify(competitionRepository, times(1)).save(testCompetition);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent competition")
    void shouldThrowExceptionWhenUpdatingNonExistentCompetition() {
        // Given
        Competition updatedDetails = new Competition();
        updatedDetails.setName("Non Existent Name");
        // Removed .setDescription()
        // Added type and status even though it's non-existent (good practice for complete DTO)
        updatedDetails.setType(CompetitionType.ROUND_ROBIN);
        updatedDetails.setStatus(CompetitionStatus.ACTIVE);

        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            competitionService.updateCompetition(99L, updatedDetails);
        });

        assertThat(thrown.getMessage()).isEqualTo("Competition with id number: 99 not found");
        verify(competitionRepository, times(1)).findById(99L);
        verify(competitionRepository, never()).save(any(Competition.class)); // Ensure save was not called
    }

    @Test
    @DisplayName("Should delete competition by ID successfully")
    void shouldDeleteCompetitionSuccessfully() {
        // Given
        when(competitionRepository.findById(1L)).thenReturn(Optional.of(testCompetition));
        doNothing().when(competitionRepository).delete(testCompetition); // Mock void method

        // When
        competitionService.deleteCompetition(1L);

        // Then
        verify(competitionRepository, times(1)).findById(1L);
        verify(competitionRepository, times(1)).delete(testCompetition);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent competition")
    void shouldThrowExceptionWhenDeletingNonExistentCompetition() {
        // Given
        when(competitionRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            competitionService.deleteCompetition(99L);
        });

        assertThat(thrown.getMessage()).isEqualTo("Competition not found with id: 99");
        verify(competitionRepository, times(1)).findById(99L);
        verify(competitionRepository, never()).delete(any(Competition.class)); // Ensure delete was not called
    }
}