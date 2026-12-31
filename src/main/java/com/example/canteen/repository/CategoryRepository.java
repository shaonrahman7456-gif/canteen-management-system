package com.example.canteen.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.canteen.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    java.util.Locale.Category save(java.util.Locale.Category category);
}
