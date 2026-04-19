package com.blog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.entity.Tag;

/**
 * 标签仓储。
 * 提供标签名称查找和全部标签排序查询。
 */
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByNameIgnoreCase(String name);
    List<Tag> findAllByOrderByNameAsc();
}
