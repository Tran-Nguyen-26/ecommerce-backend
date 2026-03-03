package com.ttn.ecommerce.modules.user.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.user.application.dto.AddressRequest;
import com.ttn.ecommerce.modules.user.application.dto.AddressResponse;
import com.ttn.ecommerce.modules.user.domain.UserAddress;
import com.ttn.ecommerce.modules.user.infrastructure.UserAddressJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

// modules/user/application/AddressService.java
@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {

    private final UserAddressJpaRepository addressRepository;

    // ── Lấy danh sách địa chỉ ────────────────────────────
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(UUID userId) {
        return addressRepository.findAllByUserId(userId)
            .stream()
            .map(AddressResponse::from)
            .toList();
    }

    // ── Thêm địa chỉ mới ─────────────────────────────────
    public AddressResponse createAddress(UUID userId,
                                         AddressRequest request) {
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setProvince(request.province());
        address.setDistrict(request.district());
        address.setWard(request.ward());
        address.setStreet(request.street());

        // Nếu chưa có địa chỉ nào → tự động set default
        boolean hasExisting = !addressRepository
            .findAllByUserId(userId).isEmpty();
        address.setDefault(!hasExisting);

        return AddressResponse.from(addressRepository.save(address));
    }

    // ── Cập nhật địa chỉ ─────────────────────────────────
    public AddressResponse updateAddress(UUID userId, UUID addressId,
                                         AddressRequest request) {
        UserAddress address = addressRepository
            .findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new BusinessException(
                ErrorCode.ADDRESS_NOT_FOUND));

        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setProvince(request.province());
        address.setDistrict(request.district());
        address.setWard(request.ward());
        address.setStreet(request.street());

        return AddressResponse.from(addressRepository.save(address));
    }

    // ── Xóa địa chỉ ──────────────────────────────────────
    public void deleteAddress(UUID userId, UUID addressId) {
        UserAddress address = addressRepository
            .findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new BusinessException(
                ErrorCode.ADDRESS_NOT_FOUND));

        addressRepository.delete(address);

        // Nếu xóa địa chỉ default → set địa chỉ đầu tiên còn lại làm default
        if (address.isDefault()) {
            addressRepository.findAllByUserId(userId)
                .stream()
                .findFirst()
                .ifPresent(first -> {
                    first.setDefault(true);
                    addressRepository.save(first);
                });
        }
    }

    // ── Đặt làm địa chỉ mặc định ─────────────────────────
    public AddressResponse setDefault(UUID userId, UUID addressId) {
        // Bỏ default của tất cả địa chỉ hiện tại
        addressRepository.findAllByUserId(userId)
            .forEach(a -> {
                a.setDefault(false);
                addressRepository.save(a);
            });

        // Set default cho địa chỉ được chọn
        UserAddress address = addressRepository
            .findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new BusinessException(
                ErrorCode.ADDRESS_NOT_FOUND));

        address.setDefault(true);
        return AddressResponse.from(addressRepository.save(address));
    }
}