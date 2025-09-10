package com.globalfashion.service.impl;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.globalfashion.entity.User;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.UserService;

/**
 * 用户服务实现类
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    
    private final UserRepository userRepository;
    
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public User createUser(User user) {
        log.info("创建用户: {}", user.getUsername());
        
        // 验证用户名唯一性
        if (StringUtils.hasText(user.getUsername()) && userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("用户名已存在: " + user.getUsername());
        }
        
        // 验证邮箱唯一性
        if (StringUtils.hasText(user.getEmail()) && userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("邮箱已存在: " + user.getEmail());
        }
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(User.UserStatus.ACTIVE);
        }
        if (user.getUserType() == null) {
            user.setUserType(User.UserType.INDIVIDUAL);
        }
        if (user.getLoginCount() == null) {
            user.setLoginCount(0);
        }
        if (user.getEmailVerified() == null) {
            user.setEmailVerified(false);
        }
        if (user.getPhoneVerified() == null) {
            user.setPhoneVerified(false);
        }
        if (user.getTwoFactorEnabled() == null) {
            user.setTwoFactorEnabled(false);
        }
        
        return userRepository.save(user);
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    @Override
    public User updateUser(User user) {
        log.info("更新用户: {}", user.getId());
        
        // 验证用户是否存在
        Optional<User> existingUser = userRepository.findById(user.getId());
        if (existingUser.isEmpty()) {
            throw new IllegalArgumentException("用户不存在: " + user.getId());
        }
        
        // 验证用户名唯一性（排除当前用户）
        if (StringUtils.hasText(user.getUsername())) {
            Optional<User> duplicateUsername = userRepository.findByUsernameAndIdNot(user.getUsername(), user.getId());
            if (duplicateUsername.isPresent()) {
                throw new IllegalArgumentException("用户名已存在: " + user.getUsername());
            }
        }
        
        // 验证邮箱唯一性（排除当前用户）
        if (StringUtils.hasText(user.getEmail())) {
            Optional<User> duplicateEmail = userRepository.findByEmailAndIdNot(user.getEmail(), user.getId());
            if (duplicateEmail.isPresent()) {
                throw new IllegalArgumentException("邮箱已存在: " + user.getEmail());
            }
        }
        
        return userRepository.save(user);
    }
    
    @Override
    public void deleteUser(Long id) {
        log.info("删除用户: {}", id);
        userRepository.deleteById(id);
    }
    
    @Override
    public List<User> findActiveUsers() {
        return userRepository.findActiveUsers(org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE)).getContent();
    }
    
    @Override
    public Page<User> findActiveUsers(Pageable pageable) {
        return userRepository.findActiveUsers(pageable);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    // 新增业务方法
    
    /**
     * 根据用户名或邮箱查找用户
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }
    
    /**
     * 根据分页查找活跃用户
     */
    @Transactional(readOnly = true)
    public Page<User> findActiveUsersPage(Pageable pageable) {
        return userRepository.findActiveUsers(pageable);
    }
    
    /**
     * 更新用户登录信息
     */
    @Transactional
    public void updateLoginInfo(Long userId, String loginIp) {
        log.info("更新用户登录信息: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.updateLoginInfo(loginIp);
            userRepository.save(user);
        }
    }
    
    /**
     * 验证用户邮箱
     */
    @Transactional
    public void verifyEmail(Long userId) {
        log.info("验证用户邮箱: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.verifyEmail();
            userRepository.save(user);
        }
    }
    
    /**
     * 验证用户手机
     */
    @Transactional
    public void verifyPhone(Long userId) {
        log.info("验证用户手机: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.verifyPhone();
            userRepository.save(user);
        }
    }
    
    /**
     * 禁用用户
     */
    @Transactional
    public void disableUser(Long userId) {
        log.info("禁用用户: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.disable();
            userRepository.save(user);
        }
    }
    
    /**
     * 启用用户
     */
    @Transactional
    public void enableUser(Long userId) {
        log.info("启用用户: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.enable();
            userRepository.save(user);
        }
    }
    
    /**
     * 锁定用户
     */
    @Transactional
    public void lockUser(Long userId) {
        log.info("锁定用户: {}", userId);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.lock();
            userRepository.save(user);
        }
    }
    
    /**
     * 统计活跃用户数量
     */
    @Transactional(readOnly = true)
    public Long countActiveUsers() {
        return userRepository.countActiveUsers();
    }
    
    /**
     * 批量更新用户状态
     */
    @Transactional
    public int batchUpdateStatus(List<Long> userIds, User.UserStatus status) {
        log.info("批量更新用户状态: {}, 状态: {}", userIds.size(), status);
        return userRepository.batchUpdateStatus(userIds, status);
    }
}
