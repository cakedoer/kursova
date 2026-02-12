package service;

import dao.DriverDao;
import dto.DriverCreateRequest;
import dto.DriverCreateResponse;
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

  public DriverCreateResponse createDriver(DriverCreateRequest driverCreateRequest) {
    Driver driver = new Driver();
    driver.setCompany(Company.referenceFromId(driverCreateRequest.companyId()));
    driver.setName(driverCreateRequest.name());

    driverDao.save(driver);

    log.info("Driver created {}", driverCreateRequest.name());
    return new DriverCreateResponse(driver.getId(), driver.getName());
  }

  public void setDriverLicense(Long driverId, DriverLicense driverLicense) {
    var driver = driverDao.findById(driverId).orElseThrow(() -> new RuntimeException("Driver not found"));
    driver.setDriverLicense(driverLicense);
    driverDao.update(driver);
  }


}


