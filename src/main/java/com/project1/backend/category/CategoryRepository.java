package com.project1.backend.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long>,
        JpaSpecificationExecutor<Category> {
    boolean existsByName(String name);
    boolean existsBySubNameAndIdNot(String name, Long id);

}
