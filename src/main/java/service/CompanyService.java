package service;

import dao.CompanyDao;
import entity.Company;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class CompanyService {
  private final CompanyDao companyDao;

  public void create(String companyName) {
    Company company = new Company();
    company.setName(companyName);

    companyDao.save(company);
    log.info("Company {} saved", companyName);
  }
}
