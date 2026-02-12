package service;

import dao.CargoDao;
import entity.Cargo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class CargoService {
  private final CargoDao cargoDao;

  public Cargo create(Cargo cargo) {
    cargoDao.save(cargo);
    log.info("Vehicle created");
    return cargo;
  }

  public List<Cargo> findAll() {
    return cargoDao.findAll();
  }
}
