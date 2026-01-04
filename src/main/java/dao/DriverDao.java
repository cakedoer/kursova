package dao;

import entity.Driver;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class DriverDao {

  private static final Logger log = LoggerFactory.getLogger(DriverDao.class);

  public Driver save(Driver driver) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      session.persist(driver);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving driver {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return driver;
  }

  public Optional<Driver> findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return Optional.of(session.find(Driver.class, id));
    } catch (Exception e) {
      log.error("Error while finding driver by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

  public List<Driver> findByCompanyId(Long companyId) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

      String hql = "FROM Driver d WHERE d.company.id = :companyId";

      return session.createQuery(hql, Driver.class)
              .setParameter("companyId", companyId)
              .getResultList();

    } catch (Exception e) {
      log.error("Error while finding drivers by company id {}: {}", companyId, e.getMessage());
      return Collections.emptyList();
    }
  }

  public void update(Driver driver) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      session.merge(driver);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while updating driver: {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

}
