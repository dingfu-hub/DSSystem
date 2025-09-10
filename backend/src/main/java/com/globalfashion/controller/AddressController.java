package com.globalfashion.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreateAddressRequest;
import com.globalfashion.dto.request.UpdateAddressRequest;
import com.globalfashion.dto.response.AddressResponse;
import com.globalfashion.service.AddressService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 收货地址控制器
 *
 * @author GlobalFashion
 */
@Tag(name = "收货地址管理", description = "收货地址相关接口")
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@Slf4j
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "获取用户地址列表", description = "获取当前用户的所有收货地址")
    @GetMapping
    public ApiResult<List<AddressResponse>> getUserAddresses(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        List<AddressResponse> addresses = addressService.getUserAddresses(userId);
        return ApiResult.success(addresses);
    }

    @Operation(summary = "获取地址详情", description = "根据地址ID获取地址详细信息")
    @GetMapping("/{addressId}")
    public ApiResult<AddressResponse> getAddressById(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址ID", required = true) @PathVariable Long addressId) {
        AddressResponse address = addressService.getAddressById(userId, addressId);
        return ApiResult.success(address);
    }

    @Operation(summary = "创建收货地址", description = "为用户创建新的收货地址")
    @PostMapping
    public ApiResult<AddressResponse> createAddress(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址创建请求", required = true) @Valid @RequestBody CreateAddressRequest request) {
        AddressResponse address = addressService.createAddress(userId, request);
        return ApiResult.success(address);
    }

    @Operation(summary = "更新收货地址", description = "更新指定的收货地址信息")
    @PutMapping("/{addressId}")
    public ApiResult<AddressResponse> updateAddress(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址ID", required = true) @PathVariable Long addressId,
            @Parameter(description = "地址更新请求", required = true) @Valid @RequestBody UpdateAddressRequest request) {
        AddressResponse address = addressService.updateAddress(userId, addressId, request);
        return ApiResult.success(address);
    }

    @Operation(summary = "删除收货地址", description = "删除指定的收货地址")
    @DeleteMapping("/{addressId}")
    public ApiResult<Void> deleteAddress(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址ID", required = true) @PathVariable Long addressId) {
        addressService.deleteAddress(userId, addressId);
        return ApiResult.success();
    }

    @Operation(summary = "设置默认地址", description = "将指定地址设置为默认收货地址")
    @PutMapping("/{addressId}/default")
    public ApiResult<Void> setDefaultAddress(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址ID", required = true) @PathVariable Long addressId) {
        addressService.setDefaultAddress(userId, addressId);
        return ApiResult.success();
    }

    @Operation(summary = "获取默认地址", description = "获取用户的默认收货地址")
    @GetMapping("/default")
    public ApiResult<AddressResponse> getDefaultAddress(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        AddressResponse address = addressService.getDefaultAddress(userId);
        return ApiResult.success(address);
    }

    @Operation(summary = "根据标签获取地址", description = "根据地址标签获取用户的地址列表")
    @GetMapping("/by-label")
    public ApiResult<List<AddressResponse>> getAddressesByLabel(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "地址标签", required = true) @RequestParam String label) {
        List<AddressResponse> addresses = addressService.getAddressesByLabel(userId, label);
        return ApiResult.success(addresses);
    }

    @Operation(summary = "获取地址数量", description = "获取用户的收货地址数量")
    @GetMapping("/count")
    public ApiResult<Integer> getUserAddressCount(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        Integer count = addressService.getUserAddressCount(userId);
        return ApiResult.success(count);
    }

    @Operation(summary = "根据地区获取地址", description = "根据省市区获取用户的地址列表")
    @GetMapping("/by-region")
    public ApiResult<List<AddressResponse>> getAddressesByRegion(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "省份编码", required = true) @RequestParam String provinceCode,
            @Parameter(description = "城市编码", required = true) @RequestParam String cityCode,
            @Parameter(description = "区县编码", required = true) @RequestParam String districtCode) {
        List<AddressResponse> addresses = addressService.getAddressesByRegion(userId, provinceCode, cityCode, districtCode);
        return ApiResult.success(addresses);
    }

    @Operation(summary = "删除所有地址", description = "删除用户的所有收货地址")
    @DeleteMapping("/all")
    public ApiResult<Void> deleteAllUserAddresses(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        addressService.deleteAllUserAddresses(userId);
        return ApiResult.success();
    }
}
