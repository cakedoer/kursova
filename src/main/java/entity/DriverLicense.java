package entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "driver_license")
@Data
@NoArgsConstructor
public class DriverLicense {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  private Integer maxAllowedPassengers;
  private Integer maxAllowedCargo;

  private Boolean allowedFood;
  private Boolean allowedAnimals;
  private Boolean allowedFlammable;
}
