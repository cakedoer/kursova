package service;

import dao.VehicleDao;
import entity.Vehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class VehicleService {
  private final VehicleDao vehicleDao;
  
  public Vehicle createVehicle(Vehicle vehicle) {
    vehicleDao.save(vehicle);
    log.info("Vehicle created");
    return vehicle;
  }
  
  
}


