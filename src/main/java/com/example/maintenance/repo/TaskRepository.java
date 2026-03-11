package com.example.maintenance.repo;

import com.example.maintenance.domain.Task;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
	Optional<Task> findByTaskCode(String taskCode);
}
