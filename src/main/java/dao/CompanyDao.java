package dao;

import entity.Company;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class CompanyDao {

  private static final Logger log = LoggerFactory.getLogger(CompanyDao.class);

  public Company save(Company company) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      session.persist(company);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving company {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return company;
  }

  public Optional<Company> findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return Optional.of(session.find(Company.class, id));
    } catch (Exception e) {
      log.error("Error while finding company by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

  public void deleteCompanyById(Long id) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

      transaction = session.beginTransaction();

      session.remove(session.find(Company.class, id));

      transaction.commit();

      log.info("Company {} deleted", id);
    } catch (Exception e) {
      log.error("Error while deleting company by id {}: {}", id, e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }

    }
  }

}
