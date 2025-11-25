package com.crs.carrentalservice.event;

import com.crs.carrentalservice.entity.VehicleBooking;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class BookingCompleteEvent extends ApplicationEvent {
    private final transient VehicleBooking vehicleBooking;
    private String paymentMethod;

    public BookingCompleteEvent(VehicleBooking vehicleBooking, String paymentMethod) {
        super(vehicleBooking);
        this.vehicleBooking = vehicleBooking;
        this.paymentMethod = paymentMethod;
    }
}
