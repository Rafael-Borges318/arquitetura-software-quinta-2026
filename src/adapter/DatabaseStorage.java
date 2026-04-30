package adapter;

import domain.EntityInterface;
import domain.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.ArrayList;
import java.util.UUID;

public class DatabaseStorage implements PersistInterface {
    private SessionFactory sessionFactory;

    public DatabaseStorage() {
        try {
            // Build the SessionFactory from hibernate.cfg.xml
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");
            this.sessionFactory = configuration.buildSessionFactory();
            System.out.println("Conexão Hibernate configurada com sucesso.");
        } catch (Exception e) {
            throw new RuntimeException("Falha ao configurar Hibernate", e);
        }
    }

    @Override
    public void save(EntityInterface entity) {
        if (!(entity instanceof Product)) {
            throw new IllegalArgumentException(
                    "Entidade não suportada: " + entity.getClass().getName());
        }
        
        // Ensure UUID is present, although Hibernate might generate if missing, 
        // we set it manually to preserve existing behavior.
        Product product = (Product) entity;
        if (product.getUUID() == null) {
            // Because UUID is private and doesn't have a setter in Product, 
            // if we need to generate one, we'd have to use reflection or change the model.
            // But usually the service layer creates it.
            // For now, Hibernate will save it with the UUID that was passed.
        }

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.merge(product); // Merge to handle both insert and update
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Falha ao salvar produto", e);
        }
    }

    @Override
    public void delete(EntityInterface entity) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.remove(session.contains(entity) ? entity : session.merge(entity));
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Falha ao apagar produto", e);
        }
    }

    @Override
    public ArrayList<EntityInterface> listAll() {
        try (Session session = sessionFactory.openSession()) {
            return new ArrayList<>(session.createQuery("from Product", Product.class).list());
        } catch (Exception e) {
            throw new RuntimeException("Falha ao listar produtos", e);
        }
    }

    @Override
    public EntityInterface findOneById(UUID id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Product.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao buscar produto", e);
        }
    }

    @Override
    public EntityInterface findOneByid(UUID id) {
        return findOneById(id);
    }

    public void close() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}