/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package me.accesodatos.hibernate.matriculacion;

import me.accesodatos.hibernate.modelo.Alumno;
import me.accesodatos.hibernate.modelo.Modulo;

/**
 *
 * @author fperez
 * UD3 Act01: la simulacion genera hasta MAX_MATRICULAS registros en la tabla
 * matriculas, con varios alumnos y modulos distintos.
 */
public class SimulacionMatriculacion {

    // Numero maximo de registros permitidos en la tabla matriculas
    private static final int MAX_MATRICULAS = 5;

    // Pares {correo del alumno, codigo del modulo} a matricular.
    // Hay mas candidatos que el maximo para demostrar que se respeta el limite.
    // Cada modulo aparece una sola vez porque la relacion Matricula-Modulo es @OneToOne.
    private static final String[][] MATRICULAS_A_SIMULAR = {
        {"carlos.mendoza@example.com", "0486"},  // Acceso a datos
        {"carlos.mendoza@example.com", "0488"},  // Desarrollo de interfaces
        {"pablo.ruiz@example.com",     "0489"},  // Programacion multimedia y disp. moviles
        {"elena.torres@example.com",   "0490"},  // Programacion de servicios y procesos
        {"sofia.navarro@example.com",  "0491"},  // Sistemas de gestion empresarial
        {"diego.romero@example.com",   "0494"}   // Empresa e iniciativa emprendedora (no deberia entrar)
    };

    public static void simulacionMatriculacion(String nombre_pu) {

        MatriculacionServicio ms = new MatriculacionServicio(nombre_pu);

        long existentes = ms.contarMatriculas();
        if (existentes < 0) {
            System.out.println("No se ha podido consultar la tabla matriculas.");
            return;
        }

        System.out.printf("%n --- Simulación de matriculación (máximo %d registros) ---%n", MAX_MATRICULAS);
        System.out.printf("Registros existentes en matriculas: %d%n%n", existentes);

        int creadas = 0;
        for (String[] par : MATRICULAS_A_SIMULAR) {

            if (existentes + creadas >= MAX_MATRICULAS) {
                System.out.printf("%nLímite de %d matrículas alcanzado. No se generan más registros.%n", MAX_MATRICULAS);
                break;
            }

            String correo = par[0];
            String codModulo = par[1];

            Alumno alumno = ms.buscarAlumnoPorCorreo(correo);
            if (alumno == null) {
                System.out.printf("  [OMITIDO] No existe el alumno %s (¿has ingestado alumnos.csv?)%n", correo);
                continue;
            }

            Modulo modulo = ms.buscarModuloPorCodigo(codModulo);
            if (modulo == null) {
                System.out.printf("  [OMITIDO] No existe el módulo %s (¿has ingestado modulos.csv?)%n", codModulo);
                continue;
            }

            if (ms.moduloYaMatriculado(modulo)) {
                System.out.printf("  [OMITIDO] El módulo %s ya tiene una matrícula%n", codModulo);
                continue;
            }

            ms.matriculacion(modulo, alumno);
            creadas++;
            System.out.printf("  [OK] %s %s -> %s%n", alumno.getNombre(), alumno.getApellidos(), modulo);
        }

        System.out.printf("%nMatrículas creadas en esta ejecución: %d%n", creadas);
        System.out.printf("Total de registros en matriculas: %d%n%n", ms.contarMatriculas());
    }

}
