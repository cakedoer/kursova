package service;

import dao.CargoDao;
import dao.ClientDao;
import dao.CompanyDao;
import dao.DeliveryDao;
import dao.DriverDao;
import dao.VehicleDao;
import dto.DeliveryCreateRequest;
import dto.UpdateDeliveryStatusRequest;
import entity.Cargo;
import entity.Client;
import entity.Company;
import entity.Delivery;
import entity.Driver;
import entity.DriverLicense;
import entity.Vehicle;
import entity.enums.DeliveryPaymentStatus;
import entity.enums.DeliveryStatus;
import exceptions.BusinessError;
import exceptions.MissingEntityException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import exceptions.NoEligibleDriverException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DeliveryService {
  private final DeliveryDao deliveryDao;
  private final CompanyDao companyDao;
  private final ClientDao clientDao;
  private final DriverDao driverDao;
  private final VehicleDao vehicleDao;
  private final CargoDao cargoDao;

  public Delivery createDelivery(DeliveryCreateRequest deliveryRequest) {
    Delivery delivery = new Delivery();
    delivery.setCargo(deliveryRequest.cargo());

    delivery.setClient(
        clientDao
            .findById(deliveryRequest.clientId())
            .orElseThrow(() -> new MissingEntityException(deliveryRequest.clientId(), Client.class)));

    delivery.setCompany(
        companyDao
            .findById(deliveryRequest.companyId())
            .orElseThrow(() -> new MissingEntityException(deliveryRequest.companyId(), Company.class)));

    var driverVehicleCombo = getEligibleDriverTruckCombo(delivery);

    delivery.setDriver(driverVehicleCombo.getDriver());
    delivery.setVehicle(driverVehicleCombo.getVehicle());

    delivery.setCreateDate(Instant.now());
    delivery.setPickupDate(Instant.now().plus(3, ChronoUnit.DAYS));
    delivery.setStatus(DeliveryStatus.CREATED);

    delivery.getCargo().setId(null);
    var delivery2 = deliveryDao.save(delivery);

    log.info("!!!!!!!!!!!!!!!!!!!Delivery created!!!!!!!!!!!!!!");
    return delivery2;
  }

  // Represents data coming from outside the system e.g. deserialization
  public UpdateDeliveryStatusRequest acceptDelivery(Long id, Instant start, Instant end, Double price) {
    return updateDeliveryStatus(new UpdateDeliveryStatusRequest(id, DeliveryStatus.ACCEPTED, start, end, price));
  }

  private UpdateDeliveryStatusRequest updateDeliveryStatus(UpdateDeliveryStatusRequest request) {

    var delivery =
        deliveryDao.findById(request.deliveryId()).orElseThrow(
                () -> new MissingEntityException(request.deliveryId(), request.getClass()));


    delivery.setStatus(request.status());

    if ( request.status().equals(DeliveryStatus.ACCEPTED)) {
      delivery.setPickupDate(request.pickup());
      delivery.setEndDate(request.arrival());
      delivery.setPrice(request.price());
      delivery.setPaymentStatus(DeliveryPaymentStatus.PENDING);
    }

    deliveryDao.update(delivery);

    log.info("Delivery status updated successfully");
    return request;
  }


  private DriverTruckTuple getEligibleDriverTruckCombo(Delivery delivery) {
    log.info("Delivery for company {}", delivery.getCompany().getId());

    Cargo cargo = delivery.getCargo();

    List<Driver> allCompanyDrivers = driverDao.findByCompanyId(delivery.getCompany().getId());

    if (allCompanyDrivers == null || allCompanyDrivers.isEmpty()) {
      throw new BusinessError("No drivers!");
    }

    log.debug("Company ALL drivers {}", allCompanyDrivers.size());

    List<Driver> eligibleDrivers =
        allCompanyDrivers.stream()
            .filter(d -> d.getDriverLicense() != null)
            .filter(d -> isDriverEligibleForCargo(d.getDriverLicense(), cargo))
            .toList();

    log.info("Company eligible drivers {}", eligibleDrivers.size());

    List<Vehicle> allCompanyVehicles = vehicleDao.findByCompanyId(delivery.getCompany().getId());

    Map<Driver, List<Vehicle>> possibleCombinations = new HashMap<>();

    for ( var driver : eligibleDrivers ) {
      List<Vehicle> eligibleVehicles = allCompanyVehicles.stream()
              .filter(v -> isVehicleEligibleForCargo(v, cargo))
              .filter(v -> isVehicleAllowedForDriver(v, driver.getDriverLicense()))
              .toList();

      if (!eligibleVehicles.isEmpty()) {
        possibleCombinations.put(driver, eligibleVehicles);
      }
    }

    if (possibleCombinations.isEmpty()) {
      throw new NoEligibleDriverException("This company can not pick up the delivery");
    }

    // Theoretically sort

    var resultDriver = possibleCombinations.entrySet().iterator().next();
    return new DriverTruckTuple(resultDriver.getKey(), resultDriver.getValue().get(0));
  }

  private boolean isVehicleEligibleForCargo(Vehicle vehicle, Cargo cargo) {

    if (cargo.getCargoSize() > vehicle.getMaxCargoLoad()) {
      log.info("Exceeded vehicle carog {}/{}", cargo.getCargoSize(), vehicle.getMaxCargoLoad());
      return false;
    }

    if ( cargo.getPassengerCount() > vehicle.getMaxPassengers()) {
      log.info("Exceeded vehicle max passenger count {}/{}", cargo.getPassengerCount(), vehicle.getMaxPassengers());
      return false;
    }

    return true;
  }

  private boolean isVehicleAllowedForDriver(Vehicle vehicle, DriverLicense driverLicense ) {

    // TODO :)

    return true;
  }

  private boolean isDriverEligibleForCargo(DriverLicense driverLicense, Cargo cargo) {

    if (cargo.getIsAnimals() && !driverLicense.getAllowedAnimals()) {
      log.info("Driver not allowed to drive animals");
      return false;
    }

    if (cargo.getIsFood() && !driverLicense.getAllowedFood()) {
      log.info("Driver not allowed to drive food");
      return false;
    }

    if (cargo.getIsFlammable() && !driverLicense.getAllowedFlammable()) {
      log.info("Driver not allowed to drive flammable");
      return false;
    }

    if (cargo.getPassengerCount() > driverLicense.getMaxAllowedPassengers()) {
      log.info("Driver not allowed to drive {} passengers", cargo.getPassengerCount());
      return false;
    }

    if (cargo.getCargoSize() > driverLicense.getMaxAllowedCargo()) {
      log.info("Driver not allowed to drive cargo this big {}", cargo.getCargoSize());
      return false;
    }

    return true;
  }

  @Data
  @RequiredArgsConstructor
  private static class DriverTruckTuple {
    private final Driver driver;
    private final Vehicle vehicle;
  }
}
