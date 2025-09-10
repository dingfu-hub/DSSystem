package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.globalfashion.entity.User;

/**
 * 用户Repository
 * 
 * @author GlobalFashion
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据用户名查找用户（排除指定ID）
     */
    Optional<User> findByUsernameAndIdNot(String username, Long id);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 根据邮箱查找用户（排除指定ID）
     */
    Optional<User> findByEmailAndIdNot(String email, Long id);
    
    /**
     * 根据用户名或邮箱查找用户
     */
    @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
    
    /**
     * 根据手机号查找用户
     */
    Optional<User> findByPhone(String phone);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查手机号是否存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 检查用户名是否存在（排除指定ID）
     */
    boolean existsByUsernameAndIdNot(String username, Long id);
    
    /**
     * 检查邮箱是否存在（排除指定ID）
     */
    boolean existsByEmailAndIdNot(String email, Long id);
    
    /**
     * 检查手机号是否存在（排除指定ID）
     */
    boolean existsByPhoneAndIdNot(String phone, Long id);
    
    /**
     * 根据状态查找用户
     */
    Page<User> findByStatus(User.UserStatus status, Pageable pageable);
    
    /**
     * 根据用户类型查找用户
     */
    Page<User> findByUserType(User.UserType userType, Pageable pageable);
    
    /**
     * 查找活跃用户
     */
    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE' ORDER BY u.createdAt DESC")
    Page<User> findActiveUsers(Pageable pageable);
    
    /**
     * 根据用户名模糊查找
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.fullName LIKE %:keyword% OR u.nickname LIKE %:keyword% OR u.email LIKE %:keyword%")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找最近登录的用户
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NOT NULL ORDER BY u.lastLoginAt DESC")
    Page<User> findRecentlyLoggedInUsers(Pageable pageable);
    
    /**
     * 查找长时间未登录的用户
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NULL OR u.lastLoginAt < :dateTime ORDER BY u.lastLoginAt ASC")
    Page<User> findInactiveUsers(@Param("dateTime") LocalDateTime dateTime, Pageable pageable);
    
    /**
     * 查找已验证邮箱的用户
     */
    @Query("SELECT u FROM User u WHERE u.emailVerified = true")
    Page<User> findEmailVerifiedUsers(Pageable pageable);
    
    /**
     * 查找未验证邮箱的用户
     */
    @Query("SELECT u FROM User u WHERE u.emailVerified = false")
    Page<User> findEmailUnverifiedUsers(Pageable pageable);
    
    /**
     * 查找已验证手机的用户
     */
    @Query("SELECT u FROM User u WHERE u.phoneVerified = true")
    Page<User> findPhoneVerifiedUsers(Pageable pageable);
    
    /**
     * 查找启用了双因子认证的用户
     */
    @Query("SELECT u FROM User u WHERE u.twoFactorEnabled = true")
    Page<User> findTwoFactorEnabledUsers(Pageable pageable);
    
    /**
     * 统计按状态的用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    Long countByStatus(@Param("status") User.UserStatus status);
    
    /**
     * 统计按用户类型的数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.userType = :userType")
    Long countByUserType(@Param("userType") User.UserType userType);
    
    /**
     * 统计活跃用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = 'ACTIVE'")
    Long countActiveUsers();
    
    /**
     * 统计已验证邮箱的用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.emailVerified = true")
    Long countEmailVerifiedUsers();
    
    /**
     * 统计已验证手机的用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.phoneVerified = true")
    Long countPhoneVerifiedUsers();
    
    /**
     * 批量更新用户状态
     */
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id IN :ids")
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") User.UserStatus status);
    
    /**
     * 批量更新用户类型
     */
    @Modifying
    @Query("UPDATE User u SET u.userType = :userType WHERE u.id IN :ids")
    int batchUpdateUserType(@Param("ids") List<Long> ids, @Param("userType") User.UserType userType);
    
    /**
     * 更新最后登录信息
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime, u.lastLoginIp = :loginIp, u.loginCount = u.loginCount + 1 WHERE u.id = :id")
    int updateLoginInfo(@Param("id") Long id, @Param("loginTime") LocalDateTime loginTime, @Param("loginIp") String loginIp);
    
    /**
     * 更新邮箱验证状态
     */
    @Modifying
    @Query("UPDATE User u SET u.emailVerified = :verified WHERE u.id = :id")
    int updateEmailVerificationStatus(@Param("id") Long id, @Param("verified") Boolean verified);
    
    /**
     * 更新手机验证状态
     */
    @Modifying
    @Query("UPDATE User u SET u.phoneVerified = :verified WHERE u.id = :id")
    int updatePhoneVerificationStatus(@Param("id") Long id, @Param("verified") Boolean verified);
    
    /**
     * 更新双因子认证状态
     */
    @Modifying
    @Query("UPDATE User u SET u.twoFactorEnabled = :enabled WHERE u.id = :id")
    int updateTwoFactorAuthStatus(@Param("id") Long id, @Param("enabled") Boolean enabled);
}