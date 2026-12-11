# 🎓 Gestión de Matriculaciones — Java & JPA/Hibernate

![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-7.4.17.Final-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-11.4-003545?style=for-the-badge&logo=mariadb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

Aplicación de consola en **Java** para la gestión integral de **alumnos, módulos profesionales y matriculaciones** de un centro educativo mediante **Jakarta Persistence (JPA) / Hibernate ORM** y base de datos **MariaDB** desplegada en contenedores Docker.

---

## ✨ Funcionalidades implementadas

* **📥 Ingesta masiva desde CSV:** Carga automática de alumnos (`datos/alumnos.csv`, ampliado a **8 registros**) y módulos (`datos/modulos.csv`) respetando las restricciones de integridad y unicidad.
* **🎲 Simulación de matriculación inteligente:** Generación automatizada de hasta un **máximo de 5 matrículas válidas**, controlando las restricciones `@OneToOne` entre `Matricula` y `Modulo` y evitando duplicidades.
* **📋 Listado formateado por consola (`Opción 21`):** Consulta optimizada mediante **JPQL** con `JOIN FETCH` y ordenación por apellidos, nombre y código de módulo, presentada en formato tabla.
* **🧹 Gestión y limpieza de tablas:** Operaciones individuales para vaciar registros o reiniciar esquemas manteniendo la integridad referencial.

---

## 🗂️ Estructura del proyecto

```text
jpa-hibernate-main/
├── datos/
│   ├── alumnos.csv                  # Listado de 8 alumnos (3 originales + 5 añadidos)
│   └── modulos.csv                  # Catálogo de módulos profesionales
├── docker-compose/
│   └── docker-compose.yml           # Servicios MariaDB 11.4 + phpMyAdmin
├── src/main/
│   ├── java/me/accesodatos/hibernate/
│   │   ├── controlador/
│   │   │   └── Controlador.java             # Orquestación de operaciones e ingesta
│   │   ├── matriculacion/
│   │   │   ├── MatriculacionServicio.java   # Consultas JPQL y persistencia de matrículas
│   │   │   └── SimulacionMatriculacion.java # Lógica de simulación (límite 5 registros)
│   │   ├── modelo/
│   │   │   ├── Alumno.java                  # Entidad JPA -> tabla 'alumnos'
│   │   │   ├── Modulo.java                  # Entidad JPA -> tabla 'modulos'
│   │   │   └── Matricula.java               # Entidad JPA -> tabla 'matriculas'
│   │   ├── utilidades/
│   │   │   ├── ImportarDatosAlumnos.java    # Lector y validador de alumnos.csv
│   │   │   └── ImportarDatosModulos.java    # Lector y validador de modulos.csv
│   │   └── Hibernate.java                   # Clase principal y menú interactivo
│   └── resources/META-INF/
│       └── persistence.xml                  # Unidad de persistencia 'hibernate_pu'
└── pom.xml                                  # Dependencias Maven (Hibernate, MariaDB)
