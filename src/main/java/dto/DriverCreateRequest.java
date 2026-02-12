package dto;


import java.util.Objects;

public record DriverCreateRequest(String name, Long companyId) {
  public DriverCreateRequest {
    Objects.requireNonNull(name, "name must not be null");
    Objects.requireNonNull(companyId, "companyId must not be null");
  }
}
