package entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "cargo")
@Data
public class Cargo {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  private Integer cargoSize;
  private Integer passengerCount;

  private Boolean isFlammable;
  private Boolean isAnimals;
  private Boolean isFood;

  @OneToOne(cascade = CascadeType.ALL)
  private Company companyId;
}
