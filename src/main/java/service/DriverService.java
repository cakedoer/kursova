package service;

import dao.DriverDao;
import dto.DriverCreateDto;
import entity.Company;
import entity.Driver;
import entity.DriverLicense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DriverService {
  private static final Logger log = LoggerFactory.getLogger(DriverService.class);
  private final DriverDao driverDao;

  public DriverService(DriverDao dao) {
    driverDao = dao;
  }

  public Driver createDriver(DriverCreateDto driverCreateDto) {
    Driver driver = new Driver();
    driver.setCompany(Company.referenceFromId(driverCreateDto.companyId()));
    driver.setName(driverCreateDto.name());

    driverDao.save(driver);
    log.info("Driver created {}", driverCreateDto.name());
    return driver;
  }

  public void setDriverLicense(Long driverId, DriverLicense driverLicense) {
    var driver = driverDao.findById(driverId).orElseThrow(() -> new RuntimeException("Driver not found"));
    driver.setDriverLicense(driverLicense);
    driverDao.update(driver);
  }


}


