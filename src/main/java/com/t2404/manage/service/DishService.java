package com.t2404.manage.service;

import com.t2404.manage.entity.Dish;
import com.t2404.manage.entity.DishStatus;
import com.t2404.manage.repository.CategoryRepository;
import com.t2404.manage.repository.DishRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

@Service
public class DishService {
    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public Page<Dish> findAll(String keyword, Long categoryId, String status, Double minPrice, Double maxPrice, String sortBy, String sortDir, int page, int limit) {
        Specification<Dish> spec = (root, query, criteriaBuilder) -> {
            // lưu danh sách lọc
            List<Predicate> predicates = new ArrayList<>();
            // xử lý logic để thêm trường cần lọc.
            if (keyword != null && !keyword.isEmpty()) {
                predicates.add(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                                "%" + keyword.toLowerCase() + "%")
                );
            }
            if (categoryId != null) {
                predicates.add(
                        criteriaBuilder.equal(root.get("categoryId"),
                                categoryId));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(
                        criteriaBuilder.equal(root.get("status"),
                                status));
            }
            if (minPrice != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(root.get("price"),
                                minPrice));
            }
            if (maxPrice != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(root.get("price"),
                                maxPrice));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        // Xử lý sắp xếp
        Sort sort = Sort.by(sortBy != null ? sortBy : "id");
        sort = "asc".equalsIgnoreCase(sortDir) ? sort.ascending() : sort.descending();
        // Phân trang
        Pageable pageable = PageRequest.of(page, limit, sort);
        return dishRepository.findAll(spec, pageable);
    }

    public Dish save(Dish dish) {
        return dishRepository.save(dish);
    }

    // 🔹 Lấy chi tiết món ăn
    public Optional<Dish> getById(Long id) {
        return dishRepository.findById(id)
                .filter(dish -> dish.getStatus() != DishStatus.DELETED);
    }

    // 🔹 Thêm món ăn
    public Dish create(Dish dish) {
        dish.setStatus(DishStatus.ON_SALE);
        return dishRepository.save(dish);
    }

    // 🔹 Cập nhật món ăn
    public Optional<Dish> update(Long id, Dish updatedDish) {
        return dishRepository.findById(id).map(dish -> {
            dish.setName(updatedDish.getName());
            dish.setDescription(updatedDish.getDescription());
            dish.setPrice(updatedDish.getPrice());
            dish.setCategory(updatedDish.getCategory());
            dish.setStatus(updatedDish.getStatus());
            return dishRepository.save(dish);
        });
    }

    // 🔹 Xóa mềm (soft delete)
    public boolean softDelete(Long id) {
        return dishRepository.findById(id).map(dish -> {
            dish.setStatus(DishStatus.DELETED);
            dishRepository.save(dish);
            return true;
        }).orElse(false);
    }

}
