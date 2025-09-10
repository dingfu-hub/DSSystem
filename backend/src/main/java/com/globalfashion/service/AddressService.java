package com.globalfashion.service;

import java.util.List;

import com.globalfashion.dto.request.CreateAddressRequest;
import com.globalfashion.dto.request.UpdateAddressRequest;
import com.globalfashion.dto.response.AddressResponse;
import com.globalfashion.entity.Address;

/**
 * 收货地址服务接口
 *
 * @author GlobalFashion
 */
public interface AddressService {

    /**
     * 获取用户的所有地址
     */
    List<AddressResponse> getUserAddresses(Long userId);

    /**
     * 根据ID获取地址信息（返回DTO）
     */
    AddressResponse getAddressById(Long userId, Long addressId);

    /**
     * 根据ID获取地址实体（内部使用）
     */
    Address getAddressEntityById(Long userId, Long addressId);

    /**
     * 创建新地址
     */
    AddressResponse createAddress(Long userId, CreateAddressRequest request);

    /**
     * 更新地址信息
     */
    AddressResponse updateAddress(Long userId, Long addressId, UpdateAddressRequest request);

    /**
     * 删除地址
     */
    void deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);

    /**
     * 获取用户的默认地址
     */
    AddressResponse getDefaultAddress(Long userId);

    /**
     * 根据标签获取地址列表
     */
    List<AddressResponse> getAddressesByLabel(Long userId, String label);

    /**
     * 获取用户地址数量
     */
    Integer getUserAddressCount(Long userId);

    /**
     * 检查用户是否拥有指定地址
     */
    boolean isUserAddress(Long userId, Long addressId);

    /**
     * 批量删除用户的所有地址
     */
    void deleteAllUserAddresses(Long userId);

    /**
     * 根据省市区获取用户地址
     */
    List<AddressResponse> getAddressesByRegion(Long userId, String provinceCode, String cityCode, String districtCode);
}
