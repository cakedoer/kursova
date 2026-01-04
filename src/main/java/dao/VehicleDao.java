package dao;

import entity.Driver;
import entity.Vehicle;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class VehicleDao {

  private static final Logger log = LoggerFactory.getLogger(VehicleDao.class);

  public Vehicle save(Vehicle vehicle) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      session.persist(vehicle);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving vehicle {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return vehicle;
  }

  public Optional<Vehicle> findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return Optional.of(session.find(Vehicle.class, id));
    } catch (Exception e) {
      log.error("Error while finding driver by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

  public List<Vehicle> findByCompanyId(Long companyId) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

      String hql = "FROM Vehicle d WHERE d.company.id = :companyId";

      return session.createQuery(hql, Vehicle.class)
              .setParameter("companyId", companyId)
              .getResultList();

    } catch (Exception e) {
      log.error("Error while finding vehicles by company id {}: {}", companyId, e.getMessage());
      return Collections.emptyList();
    }
  }

  public void update(Vehicle driver) {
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
