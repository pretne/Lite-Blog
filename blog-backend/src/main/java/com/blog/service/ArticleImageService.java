package com.blog.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.blog.entity.Article;
import com.blog.entity.ArticleImage;
import com.blog.repository.ArticleImageRepository;

@Service
/**
 * 文章图片服务。
 * 负责保存文章图片、生成图片访问地址和按 ID 读取图片内容。
 */
public class ArticleImageService {
    @Autowired
    private ArticleImageRepository articleImageRepository;

    /**
     * 将上传图片保存为数据库记录。
     */
    @Transactional
    public List<ArticleImage> saveImages(Article article, List<MultipartFile> images) {
        if (images == null || images.isEmpty()) {
            return Collections.emptyList();
        }

        List<ArticleImage> saved = new ArrayList<>();
        for (MultipartFile image : images) {
            if (image == null || image.isEmpty()) {
                continue;
            }
            try {
                ArticleImage entity = new ArticleImage(
                        article,
                        image.getOriginalFilename(),
                        image.getContentType(),
                        image.getBytes()
                );
                saved.add(articleImageRepository.save(entity));
            } catch (IOException ex) {
                throw new RuntimeException("图片上传失败: " + ex.getMessage());
            }
        }

        return saved;
    }

    /**
     * 获取文章下所有图片的访问地址。
     */
    public List<String> getImageUrls(Long articleId) {
        List<ArticleImage> images = articleImageRepository.findByArticleIdOrderByCreatedAtAsc(articleId);
        List<String> urls = new ArrayList<>(images.size());
        for (ArticleImage image : images) {
            urls.add(buildImageUrl(image.getId()));
        }
        return urls;
    }

    /**
     * 根据图片 ID 读取图片实体。
     */
    public ArticleImage getImage(Long imageId) {
        return articleImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("图片不存在"));
    }

    /**
     * 拼接图片访问 URL。
     */
    private String buildImageUrl(Long imageId) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/articles/images/")
                .path(String.valueOf(imageId))
                .toUriString();
    }
}
