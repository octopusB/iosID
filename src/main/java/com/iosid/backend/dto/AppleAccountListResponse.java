package com.iosid.backend.dto;

import java.util.List;

public class AppleAccountListResponse {

    private List<AppleAccountResponse> items;
    private AccessResponse access;
    private long totalCount;
    private long normalCount;

    public AppleAccountListResponse(List<AppleAccountResponse> items, AccessResponse access, long totalCount, long normalCount) {
        this.items = items;
        this.access = access;
        this.totalCount = totalCount;
        this.normalCount = normalCount;
    }

    public List<AppleAccountResponse> getItems() {
        return items;
    }

    public AccessResponse getAccess() {
        return access;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public long getNormalCount() {
        return normalCount;
    }
}
