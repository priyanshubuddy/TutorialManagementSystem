package com.hcl.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hcl.entity.Tutorial;
import com.hcl.exception.ResourceNotFound;
import com.hcl.repository.TutorialRepository;
import com.hcl.service.TutorialService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Tutorial Controller")
public class TutorialController {

	@Autowired
	private TutorialRepository tutorialRepository;

	@Autowired
	private TutorialService tutorialService;

	@PostMapping("/tutorial")
    @Operation(summary = "Create a new tutorial", description = "Adds a new tutorial with title, description, and published status.")
	public ResponseEntity<Tutorial> createTutorial(@RequestBody Tutorial tutorial) {
		Tutorial _tutorial = tutorialRepository.save(
				new Tutorial(tutorial.getId(), tutorial.getTitle(), tutorial.getDescription(), tutorial.isPublished(), new ArrayList<>()));

//		Tutorial _tutorial = tutorialRepository.save(tutorialService.addTutorial(tutorial));

		return new ResponseEntity<>(_tutorial, HttpStatus.CREATED);
//		return ResponseEntity.status(HttpStatus.CREATED).body(_tutorial);
//		return ResponseEntity.ok(_tutorial);
//		return ResponseEntity.of(Optional.of(_tutorial));
//		return new ResponseEntity<Tutorial>(HttpStatus.CREATED);
//		return ResponseEntity.status(HttpStatus.CREATED).body(null);
	}

	@GetMapping("/tutorial/{id}")
    @Operation(summary = "Get tutorial by ID", description = "Fetches a tutorial using its unique ID.")
	public ResponseEntity<Tutorial> getById(@PathVariable long id) {
		Tutorial tutorial = tutorialService.getById(id);
		return new ResponseEntity<Tutorial>(tutorial, HttpStatus.OK);
	}

	@GetMapping("/tutorials/published={isPublished}")
	@Operation(summary = "Get tutorials by published status", description = "Returns a list of tutorials filtered by their published status.")
	public ResponseEntity<?> getByPublished(@PathVariable boolean isPublished) {
		List<Tutorial> tutorials = tutorialRepository.findByPublished(isPublished);
		if (tutorials == null || tutorials.isEmpty()) {
			throw new ResourceNotFound("No tutorials found with published status: " + isPublished);
		}
		return ResponseEntity.ok(tutorials);
	}

	@GetMapping("/tutorials")
    @Operation(summary = "Get all tutorials or filter by title", description = "Returns all tutorials or filters them by title if a query parameter is provided.")
	public ResponseEntity<List<Tutorial>> getAllTutorial(@RequestParam(required = false) String title) {

		List<Tutorial> tutorials = new ArrayList<>();

		if (title == null) {
			tutorialRepository.findAll().forEach(tutorials::add);
		} else {
			tutorialRepository.findByTitleContaining(title).forEach(tutorials::add);
		}

		if (tutorials.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<List<Tutorial>>(tutorials, HttpStatus.OK);
	}

	@PutMapping("/tutorials/{id}")
    @Operation(summary = "Update a tutorial", description = "Updates an existing tutorial by ID. Only non-null fields are updated.")
	public ResponseEntity<Tutorial> updateTutorial(@PathVariable("id") long id, @RequestBody Tutorial tutorial)
			throws ResourceNotFound {
		Tutorial _tutorial = tutorialRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFound("No tutorial found with ID: " + id));

		if (tutorial.getTitle() != null)
			_tutorial.setTitle(tutorial.getTitle());
		if (tutorial.getDescription() != null)
			_tutorial.setDescription(tutorial.getDescription());
		_tutorial.setPublished(tutorial.isPublished());

		tutorialRepository.save(_tutorial);
		return ResponseEntity.ok(_tutorial);
	}

	@DeleteMapping("/tutorials")
    @Operation(summary = "Delete all tutorials", description = "Deletes all tutorials from the database.")
	public ResponseEntity<?> deleteAllTutorial() {
		tutorialRepository.deleteAll();
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@DeleteMapping("/tutorials/{id}")
	@Operation(summary = "Delete a tutorial by ID", description = "Deletes the tutorial with the specified ID if it exists.")
	public ResponseEntity<?> deleteById(@PathVariable long id) {
		if (tutorialRepository.existsById(id)) {
			tutorialRepository.deleteById(id);
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

}
