package service;

import dao.CargoDao;
import dao.ClientDao;
import dao.CompanyDao;
import dao.DeliveryDao;
import dao.DriverDao;
import dao.VehicleDao;
import dto.DeliveryCreateDto;
import entity.Cargo;
import entity.Delivery;
import entity.Driver;
import entity.DriverLicense;
import entity.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

  public Delivery createDelivery(DeliveryCreateDto deliveryDto) {
    Delivery delivery = new Delivery();
    delivery.setCargo(deliveryDto.cargo());

    delivery.setClient(
        clientDao
            .findById(deliveryDto.clientId())
            .orElseThrow(() -> new RuntimeException("Client not found")));

    delivery.setCompany(
        companyDao
            .findById(deliveryDto.companyId())
            .orElseThrow(() -> new RuntimeException("Client not found")));

    // todo change, quick fix for detached entity
    delivery.setCargo(
        cargoDao.findById(deliveryDto.cargo().getId()).orElseThrow(() -> new RuntimeException("Cargo not found")));

    var driverVehicleCombo = getEligibleDriverTruckCombo(delivery);

    delivery.setDriver(driverVehicleCombo.getDriver());
    delivery.setVehicle(driverVehicleCombo.getVehicle());

    deliveryDao.save(delivery);

    log.info("!!!!!!!!!!!!!!!!!!!Delivery created!!!!!!!!!!!!!!");
    return delivery;
  }

  public DriverTruckTuple getEligibleDriverTruckCombo(Delivery delivery) {
    log.info("Delivery for company {}", delivery.getCompany().getId());

    Cargo cargo = delivery.getCargo();

    List<Driver> allCompanyDrivers = driverDao.findByCompanyId(delivery.getCompany().getId());
    log.info("Company ALL drivers {}", allCompanyDrivers.size());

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
      throw new RuntimeException("This company can not pick up the delivery");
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

    // TODO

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
