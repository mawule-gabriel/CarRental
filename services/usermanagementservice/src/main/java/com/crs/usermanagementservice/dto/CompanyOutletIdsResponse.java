package com.crs.usermanagementservice.dto;

import java.util.List;

public record CompanyOutletIdsResponse(
        List<Long> outletIds
) {
}
