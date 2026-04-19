package com.blog.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blog.entity.Comment;
import com.blog.entity.CommentLike;
import com.blog.entity.User;
import com.blog.repository.CommentLikeRepository;
import com.blog.repository.CommentRepository;
import com.blog.repository.UserRepository;

@Service
/**
 * 评论点赞服务。
 * 负责评论点赞、取消点赞和评论点赞状态查询。
 */
public class CommentLikeService {
    @Autowired
    private CommentLikeRepository commentLikeRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void likeComment(Long userId, Long commentId) {
        if (commentLikeRepository.existsByUserIdAndCommentId(userId, commentId)) {
            throw new RuntimeException("已经点赞过了");
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        CommentLike like = new CommentLike(user, comment);
        commentLikeRepository.save(like);
    }

    @Transactional
    public void unlikeComment(Long userId, Long commentId) {
        if (!commentLikeRepository.existsByUserIdAndCommentId(userId, commentId)) {
            throw new RuntimeException("还未点赞");
        }
        commentLikeRepository.deleteByUserIdAndCommentId(userId, commentId);
    }

    public boolean isLiked(Long userId, Long commentId) {
        return commentLikeRepository.existsByUserIdAndCommentId(userId, commentId);
    }

    public long getLikeCount(Long commentId) {
        return commentLikeRepository.countByCommentId(commentId);
    }
}
