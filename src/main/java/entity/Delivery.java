package entity;

import entity.enums.DeliveryPaymentStatus;
import entity.enums.DeliveryStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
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

  @ManyToOne(cascade = CascadeType.ALL)
  private Company company;

  @Enumerated(EnumType.STRING)
  @Column(name = "delivery_status")
  private DeliveryStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_status")
  private DeliveryPaymentStatus paymentStatus;

  private Double price;

  private String startingAddress;
  private String destinationAddress;

  private Instant createDate;
  private Instant pickupDate;
  private Instant endDate;
}
