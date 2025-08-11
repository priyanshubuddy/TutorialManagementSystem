package com.hcl.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.hcl.entity.Comment;
import com.hcl.entity.Tutorial;
import com.hcl.exception.ResourceNotFound;
import com.hcl.repository.CommentRepository;
import com.hcl.repository.TutorialRepository;

@RestController
public class CommentController {

	@Autowired
	private TutorialRepository tutorialRepository;

	@Autowired
	private CommentRepository commentRepository;

	@PostMapping("/comment/{id}")
	private ResponseEntity<Comment> addCommentOnTutorial(@PathVariable long id, @RequestBody Comment comment) {
		Tutorial _tutorial = tutorialRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFound("No tutorial found with ID: " + id));

		Comment _comment = new Comment();

		_comment.setTutorial(_tutorial);
		_comment.setComment(comment.getComment());
		commentRepository.save(_comment);

		_tutorial.getComment().add(_comment);
		tutorialRepository.save(_tutorial);

		return new ResponseEntity<Comment>(_comment, HttpStatus.OK);
	}

	@GetMapping("/comment")
	public ResponseEntity<List<Comment>> getAllComments() {
		return new ResponseEntity<List<Comment>>(commentRepository.findAll(), HttpStatus.OK);
	}

	@GetMapping("/comment/{tutorialId}")
	public ResponseEntity<List<Comment>> getCommentsForTutorial(@PathVariable Long tutorialId) {
		
		Tutorial _tutorial = tutorialRepository.findById(tutorialId)
				.orElseThrow(() -> new ResourceNotFound("No tutorial found with ID: " + tutorialId));

		return new ResponseEntity<List<Comment>>(commentRepository.findByTutorial(_tutorial), HttpStatus.OK);
	}

}
