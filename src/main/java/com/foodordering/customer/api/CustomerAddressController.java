package com.foodordering.customer.api;

import com.foodordering.customer.api.dto.AddressRequest;
import com.foodordering.customer.api.dto.AddressResponse;
import com.foodordering.customer.api.mapper.CustomerAddressApiMapper;
import com.foodordering.customer.application.CustomerAddressService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.CUSTOMER_ADDRESSES)
@Tag(name = "Customer addresses")
public class CustomerAddressController {

    private final CustomerAddressService addressService;
    private final CustomerAddressApiMapper mapper;

    public CustomerAddressController(CustomerAddressService addressService, CustomerAddressApiMapper mapper) {
        this.addressService = addressService;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List the current customer's addresses")
    public ApiResponse<List<AddressResponse>> list(Principal principal) {
        List<AddressResponse> addresses = addressService.listAddresses(principal.getName())
                .stream()
                .map(mapper::toResponse)
                .toList();
        return ApiResponse.success("Customer addresses", addresses);
    }

    @PostMapping
    @Operation(summary = "Create an address for the current customer")
    public ResponseEntity<ApiResponse<AddressResponse>> create(
            Principal principal,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressResponse response = mapper.toResponse(addressService.createAddress(
                principal.getName(),
                request.recipientName(),
                request.phoneNumber(),
                request.streetAddress(),
                request.ward(),
                request.district(),
                request.city(),
                request.latitude(),
                request.longitude()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address created", response));
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update one of the current customer's addresses")
    public ApiResponse<AddressResponse> update(
            Principal principal,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request
    ) {
        return ApiResponse.success(
                "Address updated",
                mapper.toResponse(addressService.updateAddress(
                        principal.getName(),
                        addressId,
                        request.recipientName(),
                        request.phoneNumber(),
                        request.streetAddress(),
                        request.ward(),
                        request.district(),
                        request.city(),
                        request.latitude(),
                        request.longitude()
                ))
        );
    }

    @DeleteMapping("/{addressId}")
    @Operation(summary = "Delete one of the current customer's addresses")
    public ApiResponse<Void> delete(Principal principal, @PathVariable Long addressId) {
        addressService.deleteAddress(principal.getName(), addressId);
        return ApiResponse.success("Address deleted", null);
    }

    @PatchMapping("/{addressId}/default")
    @Operation(summary = "Set one of the current customer's addresses as default")
    public ApiResponse<AddressResponse> setDefault(Principal principal, @PathVariable Long addressId) {
        return ApiResponse.success(
                "Default address updated",
                mapper.toResponse(addressService.setDefaultAddress(principal.getName(), addressId))
        );
    }
}
