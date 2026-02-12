package dao;

import entity.Client;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class ClientDao {

  private static final Logger log = LoggerFactory.getLogger(ClientDao.class);

  public Client save(Client client) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      session.persist(client);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving cargo {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return client;
  }

  public List<Client> findAll() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Client", Client.class).getResultList();
    } catch (Exception e) {
      log.error("Error while retrieving all clients: {}", e.getMessage());
      return Collections.emptyList();
    }
  }


  public Optional<Client>findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return Optional.ofNullable(session.find(Client.class, id));
    } catch (Exception e) {
      log.error("Error while finding client by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

  public void update(Client client) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      session.merge(client);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while updating client: {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

}
