package service;

import dao.ClientDao;
import entity.Client;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class ClientService {

  public List<Client> getAllClients() {
    return clientDao.findAll();
  }

  private final ClientDao clientDao;

  public Client createClient(Client client) {
    clientDao.save(client);
    log.info("Client created");
    return client;
  }
}
