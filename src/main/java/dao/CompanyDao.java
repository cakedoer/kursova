package dao;

import entity.Client;
import entity.Company;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

import java.util.Optional;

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
      log.error("Error while finding cargo by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

}
