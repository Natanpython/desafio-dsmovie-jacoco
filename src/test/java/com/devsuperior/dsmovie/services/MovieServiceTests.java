package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import jakarta.persistence.EntityNotFoundException;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class MovieServiceTests {
	
	@InjectMocks
	private MovieService service;

	@Mock
	private MovieRepository repository;

	private Long existiMovie, nonExistMovie;
	private MovieEntity movie;
	private MovieDTO movieDTO;

	private String productName;
	private PageImpl<MovieEntity> page;

	private Long dependentMovieId;

	@BeforeEach
	void setUp() throws Exception{

		existiMovie = 1L;
		nonExistMovie = 2L;
		dependentMovieId = 3L;

		productName = "Test Movie";
		movie = MovieFactory.createMovieEntity();

		movieDTO = new MovieDTO(movie);

		page = new PageImpl<>(List.of(movie));

		//get Paginado
		Mockito.when(repository.searchByTitle(any(),(Pageable) any() )).thenReturn(page);

		//get
		Mockito.when(repository.findById(existiMovie)).thenReturn(Optional.of(movie));
		Mockito.when(repository.findById(nonExistMovie)).thenReturn(Optional.empty());

		//insert
		Mockito.when(repository.save(any())).thenReturn(movie);

		//update
		Mockito.when(repository.getReferenceById(existiMovie)).thenReturn(movie);
		Mockito.when(repository.getReferenceById(nonExistMovie)).thenThrow(EntityNotFoundException.class);

		//delet
		Mockito.when(repository.existsById(existiMovie)).thenReturn(true);
		Mockito.when(repository.existsById(nonExistMovie)).thenReturn(false);
		Mockito.when(repository.existsById(dependentMovieId)).thenReturn(true);
		Mockito.doNothing().when(repository).deleteById(existiMovie);
		Mockito.doThrow(DataIntegrityViolationException.class).when(repository).deleteById(dependentMovieId);



	}
	
	@Test
	public void findAllShouldReturnPagedMovieDTO() {

		Pageable pageable = PageRequest.of(0, 12);

		Page<MovieDTO> result = service.findAll(productName, pageable);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getSize(), 1);
		Assertions.assertEquals(result.iterator().next().getTitle(), productName);
	}
	
	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {

		MovieDTO result = service.findById(existiMovie);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getId(), existiMovie);
		Assertions.assertEquals(result.getTitle(), movie.getTitle());

	}
	
	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {

		Assertions.assertThrows(ResourceNotFoundException.class, () ->{
			service.findById(nonExistMovie);
		});
	}
	
	@Test
	public void insertShouldReturnMovieDTO() {

		MovieDTO result = service.insert(movieDTO);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getId(), movie.getId());
		Assertions.assertEquals(result.getTitle(), movie.getTitle());

	}
	
	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {

		MovieDTO result = service.update(existiMovie, movieDTO);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getId(), movie.getId());
		Assertions.assertEquals(result.getTitle(), movie.getTitle());
	}
	
	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {

		Assertions.assertThrows(ResourceNotFoundException.class, () ->{
			service.update(nonExistMovie, movieDTO);
		});
	}
	
	@Test
	public void deleteShouldDoNothingWhenIdExists() {

		Assertions.assertDoesNotThrow(() -> {
			service.delete(existiMovie);
		});

	}
	
	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class, ()->{
			service.delete(nonExistMovie);
		});
	}
	
	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		Assertions.assertThrows(DatabaseException.class, () ->{
			service.delete(dependentMovieId);
		});
	}
}
