package dto;

import entity.enums.DeliveryStatus;
import exceptions.BadDataException;
import exceptions.MissingParameterException;
import java.time.Instant;

public record UpdateDeliveryStatusRequest(Long deliveryId, DeliveryStatus status, Instant pickup, Instant arrival, Double price) {
  public UpdateDeliveryStatusRequest {
    if (status == null ) {
      throw new MissingParameterException("Status can not be null");
    }

    if ( deliveryId == null ) {
      throw new MissingParameterException("Delivery id can not be null");
    }

    if ( status == DeliveryStatus.ACCEPTED ) {
      if ( pickup == null || arrival == null ) {
        throw new MissingParameterException("Updating the status to Accepted requires pickup an arrival dates");
      }

      if ( pickup.isAfter(arrival) ) {
        throw new BadDataException("Pickup time can not be after arrival time");
      }

      if ( price == null ) {
        throw new MissingParameterException("Accepted deliveries must have a price");
      }
    }
  }
}
