package com.hcl.entity;

import java.util.*;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tutorial_details")
public class TutorialDetails {
	
	@Id
	private Long id;
	
	@Column
	private Date createdOn;
	
	@Column
	private String createdBy;
	
	@OneToOne(fetch = FetchType.LAZY)
	@MapsId
	@JoinColumn(name = "tutorial_id")
	private Tutorial tutorial;
	
	public TutorialDetails() {
		super();
	}
}
