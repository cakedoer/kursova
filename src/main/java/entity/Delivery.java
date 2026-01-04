package entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.sql.Date;
import lombok.Data;

@Entity
@Table(name = "delivery")
@Data
public class Delivery {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @OneToOne(cascade = CascadeType.ALL)
  private Cargo cargo;

  @ManyToOne
  private Driver driver;

  @ManyToOne
  private Vehicle vehicle;

  @ManyToOne
  private Client client;

  @ManyToOne
  private Company company;

  private Double price;

  private String startingAddress;
  private String destinationAddress;

  private Date startDate;

  private Date endDate;


}
