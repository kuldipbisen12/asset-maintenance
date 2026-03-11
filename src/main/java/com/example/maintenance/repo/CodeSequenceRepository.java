package com.example.maintenance.repo;

import com.example.maintenance.domain.CodeSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

public interface CodeSequenceRepository extends JpaRepository<CodeSequence, String> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from CodeSequence c where c.name = :name")
	CodeSequence lockByName(String name);
}
