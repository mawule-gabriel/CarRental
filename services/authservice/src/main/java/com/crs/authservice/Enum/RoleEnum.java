package com.crs.authservice.Enum;


import lombok.Getter;

@Getter
public enum RoleEnum {

    SUPER_ADMIN("SUPERADMIN"),
    BUSINESS_ADMIN("BUSINESSADMIN"),
    FLEET_MANAGER("FLEETMANAGER"),
    CUSTOMER_REP("CUSTOMER_SERVICE_REP"),
    FINANCE_STAFF("FINANCESTAFF"),
    CUSTOMER("CUSTOMER")
    ;
    private final String name;

    RoleEnum(String  name) {
         this.name= name;
    }


}

