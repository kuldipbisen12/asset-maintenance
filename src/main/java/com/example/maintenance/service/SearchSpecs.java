package com.example.maintenance.service;

import com.example.maintenance.domain.*;
import com.example.maintenance.dto.SearchTaskRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.util.*;

public final class SearchSpecs {
	private SearchSpecs() {
	}

	public static Specification<Task> tasks(SearchTaskRequest q, AppUser current){ return (root,query,cb)->{ List<Predicate> ps=new ArrayList<>(); if(q!=null){ if(q.code()!=null&&!q.code().isBlank()) ps.add(cb.equal(root.get("taskCode"), q.code())); if(q.title()!=null&&!q.title().isBlank()) ps.add(cb.like(cb.lower(root.get("title")), "%"+q.title().toLowerCase()+"%")); if(q.status()!=null) ps.add(cb.equal(root.get("status"), q.status())); if(q.priority()!=null) ps.add(cb.equal(root.get("priority"), q.priority())); if(q.reporter()!=null) ps.add(cb.equal(root.get("reporter").get("username"), q.reporter())); if(q.assignee()!=null) ps.add(cb.equal(root.get("assignee").get("username"), q.assignee())); if(q.from()!=null) ps.add(cb.greaterThanOrEqualTo(root.get("createdAt"), q.from())); if(q.to()!=null) ps.add(cb.lessThanOrEqualTo(root.get("createdAt"), q.to())); } if(current.getRole()==Role.USER){ ps.add(cb.equal(root.get("reporter").get("id"), current.getId())); } else if(current.getRole()==Role.TECHNICIAN){ ps.add(cb.equal(root.get("assignee").get("id"), current.getId())); } return cb.and(ps.toArray(new Predicate[0])); }; }
