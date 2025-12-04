package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Collections;

public class DAO<E> {
   private static EntityManagerFactory emf;
   private EntityManager em;
   private Class<E> classe;

   // ✅ MÉTODO SEGURO PARA CRIAR CONEXÃO
   private static synchronized EntityManagerFactory getEmf() {
      if (emf == null) {
         try {
            emf = Persistence.createEntityManagerFactory("Mel_Di_Fiori");
            System.out.println("✅ EntityManagerFactory criado com sucesso!");
         } catch (Exception e) {
            System.err.println("❌ ERRO: Não foi possível conectar ao banco: " + e.getMessage());
            emf = null;
         }
      }
      return emf;
   }

   public DAO() {
      this(null);
   }

   public DAO(Class<E> classe) {
      this.classe = classe;
      EntityManagerFactory factory = getEmf();
      if (factory != null) {
         this.em = factory.createEntityManager();
      } else {
         this.em = null;
         System.err.println("⚠️  Modo offline - Sem conexão com banco");
      }
   }

   // ✅ VERIFICA SE TEM CONEXÃO
   private boolean temConexao() {
      if (em == null) {
         System.err.println("⚠️  Operação cancelada - Sem conexão com banco");
         return false;
      }
      return true;
   }

   // ======================= MÉTODOS DE TRANSAÇÃO =======================
   public DAO<E> abrirTransacao() {
      if (!temConexao()) return this;
      if (!em.getTransaction().isActive()) {
         em.getTransaction().begin();
      }
      return this;
   }

   public DAO<E> fecharTransacao() {
      if (!temConexao()) return this;
      if (em.getTransaction().isActive()) {
         em.getTransaction().commit();
      }
      return this;
   }

   public DAO<E> incluirE(E entidade) {
      if (!temConexao()) return this;
      em.persist(entidade);
      return this;
   }

   public DAO<E> incluirTransacional(E entidade) {
      if (!temConexao()) return this;
      try {
         return this.abrirTransacao().incluirE(entidade).fecharTransacao();
      } catch (Exception e) {
         if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
         }
         System.err.println("❌ Erro ao incluir: " + e.getMessage());
         return this;
      }
   }

   // ======================= MÉTODOS DE CONSULTA =======================
   public List<E> obterTodos(int quantidade, int deslocamento) {
      if (!temConexao() || this.classe == null) {
         return Collections.emptyList();
      }
      
      try {
         String jpql = "select e from " + this.classe.getName() + " e";
         TypedQuery<E> query = this.em.createQuery(jpql, this.classe);
         query.setMaxResults(quantidade);
         query.setFirstResult(deslocamento);
         return query.getResultList();
      } catch (Exception e) {
         System.err.println("❌ Erro ao obter todos: " + e.getMessage());
         return Collections.emptyList();
      }
   }

   public E obterPorID(Object id) {
      if (!temConexao() || this.classe == null) {
         return null;
      }
      
      try {
         return this.em.find(this.classe, id);
      } catch (Exception e) {
         System.err.println("❌ Erro ao obter por ID: " + e.getMessage());
         return null;
      }
   }

   public List<E> listarTodos() {
      return obterTodos(100, 0);
   }

   // ======================= OUTROS MÉTODOS =======================
   public List<E> consultar(String jpql, Object parametro) {
      if (!temConexao()) return Collections.emptyList();
      
      try {
         TypedQuery<E> query = this.em.createQuery(jpql, this.classe);
         query.setParameter(1, parametro);
         return query.getResultList();
      } catch (Exception e) {
         System.err.println("❌ Erro na consulta: " + e.getMessage());
         return Collections.emptyList();
      }
   }

   public void fecharEm() {
      if (em != null && em.isOpen()) {
         em.close();
      }
   }
}