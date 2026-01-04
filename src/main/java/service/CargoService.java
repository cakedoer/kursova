package service;

import dao.CargoDao;
import entity.Cargo;
import entity.Vehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class CargoService {
  private final CargoDao cargoDao;

  public Cargo createVehicle(Cargo cargo) {
    cargoDao.save(cargo);
    log.info("Vehicle created");
    return cargo;
  }
}
