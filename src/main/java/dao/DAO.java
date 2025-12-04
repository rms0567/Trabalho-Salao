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
            System.out.println("✅ EntityManager criado com sucesso!");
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
        em.getTransaction().begin();
        return this;
    }

    public DAO<E> fecharTransacao() {
        if (!temConexao()) return this;
        em.getTransaction().commit();
        return this;
    }

    public DAO<E> incluirE(E entidade) {
        if (!temConexao()) return this;
        em.persist(entidade);
        return this;
    }

    // ✅ MÉTODO QUE ESTAVA FALTANDO!
    public DAO<E> incluirTransacional(E entidade) {
        if (!temConexao()) return this;
        return this.abrirTransacao().incluirE(entidade).fecharTransacao();
    }

    // ======================= MÉTODOS DE CONSULTA =======================
    public List<E> obterTodos(int quantidade, int deslocamento) {
        if (!temConexao() || classe == null) {
            return Collections.emptyList();
        }
        String jpql = "select e from " + classe.getName() + " e";
        TypedQuery<E> query = em.createQuery(jpql, classe);
        query.setMaxResults(quantidade);
        query.setFirstResult(deslocamento);
        return query.getResultList();
    }

    public E obterPorID(Object id) {
        if (!temConexao() || classe == null) {
            return null;
        }
        return em.find(classe, id);
    }

    public List<E> listarTodos() {
        return obterTodos(100, 0);
    }

    // ======================= MÉTODOS DE EXCLUSÃO =======================
    // ✅ MÉTODO QUE ESTAVA FALTANDO!
    public DAO<E> removerPorIdTransacional(Long id) {
        if (!temConexao()) return this;
        try {
            E entidade = em.find(classe, id);
            if (entidade != null) {
                return this.abrirTransacao().incluirE(entidade).fecharTransacao();
            }
        } catch (Exception e) {
            System.err.println("❌ Erro ao remover: " + e.getMessage());
        }
        return this;
    }

    // ======================= MÉTODOS DE ATUALIZAÇÃO =======================
    public DAO<E> atualizar(E entidade) {
        if (!temConexao()) return this;
        em.merge(entidade);
        return this;
    }

    // ✅ MÉTODO QUE ESTAVA FALTANDO!
    public DAO<E> atualizarTransacional(E entidade) {
        if (!temConexao()) return this;
        return this.abrirTransacao().atualizar(entidade).fecharTransacao();
    }

    public void fechar() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}