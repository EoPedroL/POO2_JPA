package org.poo2_jpa.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import org.poo2_jpa.model.Despesas;

import java.util.List;

public class DespesasDAO {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("un-jpa");

    public void salvar(Despesas despesas) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(despesas);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<Despesas> listarTodas() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("FROM Despesas", Despesas.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void atualizar(Despesas despesas) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(despesas);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void excluir(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Despesas despesas = em.find(Despesas.class, id);
            if (despesas != null) {
                em.remove(despesas);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public double calcularTotalDespesas() {
        EntityManager em = emf.createEntityManager();
        try {
            // CERTO (no plural, igual sua classe)
            TypedQuery<Double> query = em.createQuery("SELECT SUM(d.valor) FROM Despesas d", Double.class);
            Double total = query.getSingleResult();
            return total != null ? total : 0.0;
        } finally {
            em.close();
        }
    }
}