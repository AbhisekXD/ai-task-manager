package com.abhisek.ai_task_manager.domain.repository;

import com.abhisek.ai_task_manager.domain.entity.Task;
import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TaskSpecifications {

    private TaskSpecifications() {
        // Utility class
    }

    public static Specification<Task> withFilters(TaskStatus status, TaskPriority priority, String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
