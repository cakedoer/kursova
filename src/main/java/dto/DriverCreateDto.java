package dto;


import java.util.Objects;

public record DriverCreateDto(String name, Long companyId) {
  public DriverCreateDto {
    Objects.requireNonNull(name, "name must not be null");
    Objects.requireNonNull(companyId, "companyId must not be null");
  }
}
