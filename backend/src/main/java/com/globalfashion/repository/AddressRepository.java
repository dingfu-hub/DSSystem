package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Address;

/**
 * 收货地址Repository接口
 *
 * @author GlobalFashion
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    /**
     * 根据用户ID查找所有激活的地址
     */
    @Query("SELECT a FROM Address a WHERE a.userId = :userId AND a.isActive = true ORDER BY a.isDefault DESC, a.updatedAt DESC")
    List<Address> findByUserIdAndIsActiveTrueOrderByIsDefaultDescUpdatedAtDesc(@Param("userId") Long userId);

    /**
     * 根据用户ID和地址ID查找激活的地址
     */
    @Query("SELECT a FROM Address a WHERE a.id = :id AND a.userId = :userId AND a.isActive = true")
    Optional<Address> findByIdAndUserIdAndIsActiveTrue(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 根据用户ID查找默认地址
     */
    @Query("SELECT a FROM Address a WHERE a.userId = :userId AND a.isDefault = true AND a.isActive = true")
    Optional<Address> findDefaultByUserId(@Param("userId") Long userId);

    /**
     * 检查用户是否已有默认地址
     */
    @Query("SELECT COUNT(a) > 0 FROM Address a WHERE a.userId = :userId AND a.isDefault = true AND a.isActive = true")
    boolean existsDefaultByUserId(@Param("userId") Long userId);

    /**
     * 取消用户的所有默认地址设置
     */
    @Modifying
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.userId = :userId AND a.isActive = true")
    void unsetAllDefaultByUserId(@Param("userId") Long userId);

    /**
     * 软删除地址
     */
    @Modifying
    @Query("UPDATE Address a SET a.isActive = false WHERE a.id = :id AND a.userId = :userId")
    void softDeleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 统计用户的激活地址数量
     */
    @Query("SELECT COUNT(a) FROM Address a WHERE a.userId = :userId AND a.isActive = true")
    Integer countByUserIdAndIsActiveTrue(@Param("userId") Long userId);

    /**
     * 检查用户是否拥有指定地址
     */
    @Query("SELECT COUNT(a) > 0 FROM Address a WHERE a.id = :id AND a.userId = :userId AND a.isActive = true")
    boolean existsByIdAndUserIdAndIsActiveTrue(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 批量软删除用户的所有地址
     */
    @Modifying
    @Query("UPDATE Address a SET a.isActive = false WHERE a.userId = :userId")
    void softDeleteAllByUserId(@Param("userId") Long userId);

    /**
     * 根据地址标签查找用户地址
     */
    @Query("SELECT a FROM Address a WHERE a.userId = :userId AND a.label = :label AND a.isActive = true ORDER BY a.updatedAt DESC")
    List<Address> findByUserIdAndLabelAndIsActiveTrue(@Param("userId") Long userId, @Param("label") String label);

    /**
     * 查找用户在指定省市区的地址
     */
    @Query("SELECT a FROM Address a WHERE a.userId = :userId AND a.provinceCode = :provinceCode AND a.cityCode = :cityCode AND a.districtCode = :districtCode AND a.isActive = true ORDER BY a.updatedAt DESC")
    List<Address> findByUserIdAndRegionAndIsActiveTrue(
            @Param("userId") Long userId,
            @Param("provinceCode") String provinceCode,
            @Param("cityCode") String cityCode,
            @Param("districtCode") String districtCode
    );
}
