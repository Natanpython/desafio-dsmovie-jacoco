package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.ScoreFactory;
import com.devsuperior.dsmovie.utils.CustomUserUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ScoreServiceTests {

    @InjectMocks
    private ScoreService service;

    @Mock
    private ScoreRepository repository;

    @Mock
    private UserService userService;

    @Mock
    private MovieRepository movieRepository;

    private MovieEntity movie;
    private UserEntity user;
    private ScoreDTO existingMovieScore, nonExistingMovieScore;
    ;

    @BeforeEach
    void setUp() throws Exception {

        ScoreEntity score = ScoreFactory.createScoreEntity();
        movie = score.getId().getMovie();
        user = score.getId().getUser();

        existingMovieScore = new ScoreDTO(movie.getId(), score.getValue());
        nonExistingMovieScore = new ScoreDTO(99L, score.getValue());

        Mockito.when(userService.authenticated()).thenReturn(user);

		Mockito.when(movieRepository.findById(nonExistingMovieScore.getMovieId()))
				.thenReturn(Optional.empty());

    }


    @Test
    public void saveScoreShouldReturnMovieDTO() {

        Mockito.when(movieRepository.findById(movie.getId())).thenReturn(Optional.of(movie));
        Mockito.when(repository.saveAndFlush(Mockito.any(ScoreEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(movieRepository.save(movie)).thenReturn(movie);

        MovieDTO result = service.saveScore(existingMovieScore);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(movie.getId(), result.getId());
        Assertions.assertEquals(4.5, result.getScore(), 0.001);
        Assertions.assertEquals(1, result.getCount());
    }

    @Test
    public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {

        Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> service.saveScore(nonExistingMovieScore)
        );

        Mockito.verify(repository, Mockito.never())
                .saveAndFlush(Mockito.any(ScoreEntity.class));

    }
}
