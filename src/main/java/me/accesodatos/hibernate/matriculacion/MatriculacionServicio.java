/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package me.accesodatos.hibernate.matriculacion;

import jakarta.persistence.*;
import java.util.List;
import me.accesodatos.hibernate.modelo.Alumno;
import me.accesodatos.hibernate.modelo.Matricula;
import me.accesodatos.hibernate.modelo.Modulo;

/**
 *
 * @author fperez
 */
public class MatriculacionServicio {

    private static final System.Logger LOG = System.getLogger(MatriculacionServicio.class.getName());

    private String nombrePU;

    public void setNombrePU(String nombrePU) {
        this.nombrePU = nombrePU;
    }

    public String getNombrePU() {
        return this.nombrePU;
    }

    public MatriculacionServicio(String nombrePU) {
        this.nombrePU = nombrePU;
    }

    public Alumno buscarAlumnoPorCorreo(String correoElectronicoAlumno) {

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU); EntityManager em = emf.createEntityManager();) {

            TypedQuery<Alumno> query = em.createQuery(
                    "SELECT a FROM Alumno a WHERE a.correoElectronicoAlumno = :correoElectronicoAlumno",
                    Alumno.class
            );
            query.setParameter("correoElectronicoAlumno", correoElectronicoAlumno);

            List<Alumno> resultado = query.getResultList();

            return resultado.isEmpty() ? null : resultado.get(0);

        } catch (Exception e) {
            System.err.printf("Error durante el proceso de busqueda del alumno con correo: %s\n", correoElectronicoAlumno);
            e.printStackTrace();
            return null;
        }

    }

    public Modulo buscarModuloPorCodigo(String codModulo) {

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU); EntityManager em = emf.createEntityManager();) {

            TypedQuery<Modulo> query = em.createQuery(
                    "SELECT a FROM Modulo a WHERE a.codModulo = :codModulo", Modulo.class);
            query.setParameter("codModulo", codModulo);

            List<Modulo> resultado = query.getResultList();

            return resultado.isEmpty() ? null : resultado.get(0);

        } catch (Exception e) {
            System.err.printf("Error durante el proceso de busqueda del alumno con correo: %s\n", codModulo);
            e.printStackTrace();
            return null;
        }

    }

    public void matriculacion(Modulo moduloFP, Alumno alumno) {

        EntityTransaction tx = null;

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(this.nombrePU); EntityManager em = emf.createEntityManager();) {
            tx = em.getTransaction();
            tx.begin();

            Matricula nuevaMatricula = new Matricula(moduloFP, alumno);
            em.persist(nuevaMatricula);
            tx.commit();
        } catch (Exception e) {
            // Rollback en caso de error mientras la transacción siga activa
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error durante el proceso de ingesta de la matrícula:");
            e.printStackTrace();
        }
    }

    /**
     * UD3 Act01 - Devuelve todas las matriculas (tabla matriculas) con su
     * alumno y su modulo, ordenadas por alumno y codigo de modulo.
     */
    public List<Matricula> listarMatriculas() {

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU); EntityManager em = emf.createEntityManager();) {

            TypedQuery<Matricula> query = em.createQuery(
                    "SELECT m FROM Matricula m "
                    + "JOIN FETCH m.alumno a "
                    + "JOIN FETCH m.moduloFP mo "
                    + "ORDER BY a.apellidos, a.nombre, mo.codModulo",
                    Matricula.class
            );
            return query.getResultList();

        } catch (Exception e) {
            System.err.println("Error durante el listado de matriculas:");
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    /**
     * UD3 Act01 - Numero de registros que hay en la tabla matriculas.
     */
    public long contarMatriculas() {

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU); EntityManager em = emf.createEntityManager();) {

            return em.createQuery("SELECT COUNT(m) FROM Matricula m", Long.class)
                    .getSingleResult();

        } catch (Exception e) {
            System.err.println("Error al contar las matriculas:");
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * UD3 Act01 - Indica si un modulo ya tiene una matricula. La relacion
     * Matricula-Modulo es @OneToOne, por lo que Hibernate crea la columna
     * moduloId como UNIQUE: un modulo solo puede aparecer una vez.
     */
    public boolean moduloYaMatriculado(Modulo modulo) {

        try (
                EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU); EntityManager em = emf.createEntityManager();) {

            Long total = em.createQuery(
                    "SELECT COUNT(m) FROM Matricula m WHERE m.moduloFP.codModulo = :cod", Long.class)
                    .setParameter("cod", modulo.getCodModulo())
                    .getSingleResult();
            return total > 0;

        } catch (Exception e) {
            System.err.println("Error al comprobar el modulo:");
            e.printStackTrace();
            return true; // ante la duda, no se intenta matricular
        }
    }

}
