package com.blog.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blog.dto.CommentDTO;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CommentLikeRepository;
import com.blog.repository.CommentRepository;
import com.blog.repository.UserRepository;

@Service
/**
 * 评论服务。
 * 负责评论创建、查询、删除以及评论 DTO 的组装。
 */
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentLikeRepository commentLikeRepository;

    /**
     * 创建评论，支持回复父评论。
     */
    public CommentDTO createComment(Long articleId, Long userId, String content, Long parentId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        User author = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }

        Comment comment = new Comment(content.trim(), article, author);
        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("父评论不存在"));
            if (!parent.getArticle().getId().equals(articleId)) {
                throw new RuntimeException("父评论与文章不匹配");
            }
            comment.setParentComment(parent);
        }
        comment = commentRepository.save(comment);

        return convertToDTO(comment, userId);
    }

    /**
     * 查询文章下的评论列表。
     */
    public Page<CommentDTO> getCommentsByArticle(Long articleId, Pageable pageable, Long viewerId) {
        return commentRepository.findByArticleIdOrderByCreatedAtAsc(articleId, pageable)
                .map(comment -> convertToDTO(comment, viewerId));
    }

    /**
     * 查询某个用户发布过的评论。
     */
    public Page<CommentDTO> getCommentsByUser(Long userId, Pageable pageable) {
        return commentRepository.findByAuthorId(userId, pageable)
                .map(comment -> convertToDTO(comment, null));
    }

    /**
     * 根据评论 ID 查询单条评论。
     */
    public CommentDTO getCommentById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        return convertToDTO(comment, null);
    }

    /**
     * 删除评论，只允许作者本人删除。
     */
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }
        deleteCommentWithChildren(comment);
    }

    /**
     * 递归删除评论及其所有子评论，同时清理点赞记录。
     */
    private void deleteCommentWithChildren(Comment comment) {
        java.util.List<Comment> children = commentRepository.findByParentCommentId(comment.getId());
        for (Comment child : children) {
            deleteCommentWithChildren(child);
        }
        commentLikeRepository.deleteByCommentId(comment.getId());
        commentRepository.deleteById(comment.getId());
    }

    /**
     * 将评论实体转换为 DTO，并补充回复对象和点赞状态。
     */
    private CommentDTO convertToDTO(Comment comment, Long viewerId) {
        Comment parent = comment.getParentComment();
        Long parentId = parent == null ? null : parent.getId();
        String replyToAuthorName = parent == null ? null : parent.getAuthor().getUsername();
        String replyToAuthorNickName = parent == null ? null : parent.getAuthor().getNickName();
        long likeCount = commentLikeRepository.countByCommentId(comment.getId());
        Boolean isLiked = viewerId == null ? null
                : commentLikeRepository.existsByUserIdAndCommentId(viewerId, comment.getId());

        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getAuthor().getNickName(),
                comment.getArticle().getId(),
                comment.getCreatedAt(),
                parentId,
                replyToAuthorName,
                replyToAuthorNickName,
                likeCount,
                isLiked
        );
    }
}
