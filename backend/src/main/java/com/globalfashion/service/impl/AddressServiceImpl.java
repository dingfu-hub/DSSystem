package com.globalfashion.service.impl;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.dto.request.CreateAddressRequest;
import com.globalfashion.dto.request.UpdateAddressRequest;
import com.globalfashion.dto.response.AddressResponse;
import com.globalfashion.entity.Address;
import com.globalfashion.repository.AddressRepository;
import com.globalfashion.service.AddressService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 收货地址服务实现类
 *
 * @author GlobalFashion
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(Long userId) {
        List<Address> addresses = addressRepository.findByUserIdAndIsActiveTrueOrderByIsDefaultDescUpdatedAtDesc(userId);
        return addresses.stream()
                .map(this::convertToAddressResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long userId, Long addressId) {
        Address address = getAddressEntityById(userId, addressId);
        return convertToAddressResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public Address getAddressEntityById(Long userId, Long addressId) {
        return addressRepository.findByIdAndUserIdAndIsActiveTrue(addressId, userId)
                .orElseThrow(() -> new DataNotFoundException("地址不存在或无权限访问"));
    }

    @Override
    @Transactional
    public AddressResponse createAddress(Long userId, CreateAddressRequest request) {
        // 检查是否需要设置为默认地址
        boolean shouldSetDefault = request.getIsDefault() != null && request.getIsDefault();

        // 如果当前用户没有任何地址，则自动设为默认地址
        if (!shouldSetDefault && getUserAddressCount(userId) == 0) {
            shouldSetDefault = true;
        }

        // 如果设置为默认地址，需要先取消其他默认地址
        if (shouldSetDefault) {
            addressRepository.unsetAllDefaultByUserId(userId);
        }

        // 创建新地址
        Address address = new Address()
                .setUserId(userId)
                .setReceiverName(request.getReceiverName())
                .setReceiverPhone(request.getReceiverPhone())
                .setProvinceCode(request.getProvinceCode())
                .setProvinceName(request.getProvinceName())
                .setCityCode(request.getCityCode())
                .setCityName(request.getCityName())
                .setDistrictCode(request.getDistrictCode())
                .setDistrictName(request.getDistrictName())
                .setDetailAddress(request.getDetailAddress())
                .setPostalCode(request.getPostalCode())
                .setLabel(request.getLabel())
                .setIsDefault(shouldSetDefault)
                .setIsActive(true);

        address = addressRepository.save(address);
        log.info("用户 {} 创建了新地址: {}", userId, address.getId());

        return convertToAddressResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, UpdateAddressRequest request) {
        Address address = getAddressEntityById(userId, addressId);

        // 检查是否需要设置为默认地址
        boolean shouldSetDefault = request.getIsDefault() != null && request.getIsDefault();

        // 如果设置为默认地址，需要先取消其他默认地址
        if (shouldSetDefault && !Boolean.TRUE.equals(address.getIsDefault())) {
            addressRepository.unsetAllDefaultByUserId(userId);
        }

        // 更新地址信息
        address.setReceiverName(request.getReceiverName())
                .setReceiverPhone(request.getReceiverPhone())
                .setProvinceCode(request.getProvinceCode())
                .setProvinceName(request.getProvinceName())
                .setCityCode(request.getCityCode())
                .setCityName(request.getCityName())
                .setDistrictCode(request.getDistrictCode())
                .setDistrictName(request.getDistrictName())
                .setDetailAddress(request.getDetailAddress())
                .setPostalCode(request.getPostalCode())
                .setLabel(request.getLabel());

        if (request.getIsDefault() != null) {
            address.setIsDefault(shouldSetDefault);
        }

        address = addressRepository.save(address);
        log.info("用户 {} 更新了地址: {}", userId, addressId);

        return convertToAddressResponse(address);
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = getAddressEntityById(userId, addressId);

        // 如果删除的是默认地址，需要检查是否还有其他地址可以设为默认
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            List<Address> otherAddresses = addressRepository.findByUserIdAndIsActiveTrueOrderByIsDefaultDescUpdatedAtDesc(userId)
                    .stream()
                    .filter(addr -> !addr.getId().equals(addressId))
                    .toList();

            if (!otherAddresses.isEmpty()) {
                // 将最新的地址设为默认地址
                Address newDefaultAddress = otherAddresses.get(0);
                newDefaultAddress.setIsDefault(true);
                addressRepository.save(newDefaultAddress);
                log.info("用户 {} 的地址 {} 被设为新的默认地址", userId, newDefaultAddress.getId());
            }
        }

        // 软删除地址
        addressRepository.softDeleteByIdAndUserId(addressId, userId);
        log.info("用户 {} 删除了地址: {}", userId, addressId);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        // 验证地址是否存在且属于当前用户
        Address address = getAddressEntityById(userId, addressId);

        // 如果已经是默认地址，直接返回
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            return;
        }

        // 取消其他默认地址
        addressRepository.unsetAllDefaultByUserId(userId);

        // 设置新的默认地址
        address.setIsDefault(true);
        addressRepository.save(address);
        log.info("用户 {} 设置地址 {} 为默认地址", userId, addressId);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getDefaultAddress(Long userId) {
        Address address = addressRepository.findDefaultByUserId(userId)
                .orElseThrow(() -> new DataNotFoundException("用户没有默认地址"));
        return convertToAddressResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddressesByLabel(Long userId, String label) {
        List<Address> addresses = addressRepository.findByUserIdAndLabelAndIsActiveTrue(userId, label);
        return addresses.stream()
                .map(this::convertToAddressResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getUserAddressCount(Long userId) {
        return addressRepository.countByUserIdAndIsActiveTrue(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserAddress(Long userId, Long addressId) {
        return addressRepository.existsByIdAndUserIdAndIsActiveTrue(addressId, userId);
    }

    @Override
    @Transactional
    public void deleteAllUserAddresses(Long userId) {
        addressRepository.softDeleteAllByUserId(userId);
        log.info("用户 {} 的所有地址已被删除", userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddressesByRegion(Long userId, String provinceCode, String cityCode, String districtCode) {
        List<Address> addresses = addressRepository.findByUserIdAndRegionAndIsActiveTrue(userId, provinceCode, cityCode, districtCode);
        return addresses.stream()
                .map(this::convertToAddressResponse)
                .toList();
    }

    /**
     * 转换为地址响应DTO
     */
    private AddressResponse convertToAddressResponse(Address address) {
        AddressResponse response = new AddressResponse();
        BeanUtils.copyProperties(address, response);
        response.setFullAddress();
        return response;
    }
}
