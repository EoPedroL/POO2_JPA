package org.poo2_jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.poo2_jpa.model.Usuario;

public class Main {
    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("un-jpa");
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Usuario usuario = new Usuario();
        usuario.setNome("pedro lucas p. pacheco");
        usuario.setEmail("pedrolpp@gmail.com");
        usuario.setSenha("123456");
        em.persist(usuario);
        em.getTransaction().commit();
        em.close();
    }
}
