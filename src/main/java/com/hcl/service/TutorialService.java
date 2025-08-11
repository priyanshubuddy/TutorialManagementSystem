package com.hcl.service;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
 
import com.hcl.entity.Tutorial;
import com.hcl.repository.TutorialRepository;
 
@Service
public class TutorialService {
	
	@Autowired
	private TutorialRepository tutorialRepository;
	
	public Tutorial addTutorial(Tutorial tutorial) {
		return tutorialRepository.save(tutorial);
	}

	public Tutorial getById(long id) {
		return tutorialRepository.findById(id).get();
	}
}
 
 