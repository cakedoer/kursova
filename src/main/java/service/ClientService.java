package service;

import dao.ClientDao;
import entity.Client;
import entity.Vehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ClientService {
  private final ClientDao clientDao;

  public Client createClient(Client client) {
    clientDao.save(client);
    log.info("Client created");
    return client;
  }

}
