package dto;

import entity.Cargo;
import exceptions.MissingParameterException;

import java.util.Objects;

public record DeliveryCreateRequest(Long companyId, Long clientId, Cargo cargo) {
  public DeliveryCreateRequest {
    if (clientId == null) {
      throw new MissingParameterException("Client Id is mandatory");
    }

    if (companyId == null) {
      throw new MissingParameterException("Company Id is mandatory");
    }

    if (cargo == null) {
      throw  new MissingParameterException("Cargo is mandatory!");
    }
  }
}
