package dto;

import entity.Cargo;
import java.util.Objects;

public record DeliveryCreateDto(Long companyId, Long clientId, Cargo cargo) {
  public DeliveryCreateDto {
    Objects.requireNonNull(companyId, "Company mandatory");
    Objects.requireNonNull(clientId, "Client mandatory");
    Objects.requireNonNull(cargo, "Cargo mandatory");
  }
}
