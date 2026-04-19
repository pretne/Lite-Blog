package com.blog.service;

import com.blog.dto.UserDTO;
import com.blog.entity.User;
import com.blog.entity.UserFollow;
import com.blog.repository.UserFollowRepository;
import com.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
/**
 * 用户关注服务。
 * 负责关注、取消关注、状态查询和粉丝/关注列表组装。
 */
public class UserFollowService {
    @Autowired
    private UserFollowRepository userFollowRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * 关注指定用户。
     */
    @Transactional
    public void followUser(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }

        if (userFollowRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new RuntimeException("已经关注过了");
        }

        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        User following = userRepository.findById(followingId)
                .orElseThrow(() -> new RuntimeException("被关注用户不存在"));

        UserFollow follow = new UserFollow(follower, following);
        userFollowRepository.save(follow);

        // 创建关注通知
        notificationService.createNotification(followingId, followerId, "follow", null);
    }

    /**
     * 取消关注指定用户。
     */
    @Transactional
    public void unfollowUser(Long followerId, Long followingId) {
        if (!userFollowRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new RuntimeException("还未关注");
        }

        userFollowRepository.deleteByFollowerIdAndFollowingId(followerId, followingId);
    }

    /**
     * 判断是否已经关注。
     */
    public boolean isFollowing(Long followerId, Long followingId) {
        return userFollowRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    /**
     * 获取粉丝数量。
     */
    public long getFollowerCount(Long userId) {
        return userFollowRepository.countByFollowingId(userId);
    }

    /**
     * 获取关注数量。
     */
    public long getFollowingCount(Long userId) {
        return userFollowRepository.countByFollowerId(userId);
    }

    /**
     * 获取粉丝列表。
     */
    public Page<UserDTO> getFollowers(Long userId, Pageable pageable) {
        return userFollowRepository.findByFollowingId(userId, pageable)
                .map(follow -> convertToDTO(follow.getFollower()));
    }

    /**
     * 获取关注列表。
     */
    public Page<UserDTO> getFollowing(Long userId, Pageable pageable) {
        return userFollowRepository.findByFollowerId(userId, pageable)
                .map(follow -> convertToDTO(follow.getFollowing()));
    }

    /**
     * 将用户实体转换为 DTO。
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getNickName(),
                user.getEmail(),
                user.getAvatar(),
                user.getCreatedAt()
        );
    }
}
