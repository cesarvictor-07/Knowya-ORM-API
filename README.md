# Documentación ORM Knowya

## 1. Descripción del sistema y sus funcionalidades

La aplicación de Knowya, existe con el objetivo de conocer gente y entablar amistades con usuarios que coincidan contigo, las funcionalidades que permiten hacerlo (sin contar el crear tu usuario) se basan en mostrar interés en los usuarios que salen en la aplicación, en el caso de que ese otro usuario muestre interés en tu usuario hay un match y se crea un chat entre los dos para poder hablar y conocerse, más adelante se podrá retirar ese interés, si llegase a ser necesario también se podrá comunicar con un gestor de soporte por algún error que ocurra o para reportar a algún usuario por comportamiento indebido u otras razones.

## 3. Modelo de datos

### 3.1 Diagrama Entidad/Relación

El esquema Entidad/Relación de Knowya muestra las entidades principales con sus relaciones:

**Entidades:**

- **Usuario:** Usuario en Knowya, con nombre de usuario (username), correo electrónico (email), descripción (descripcion), contraseña (password) y su identificador id_user.
- **Soporte:** Usuario de soporte de Knowya, con nombre (nombre), correo electrónico (email), teléfono (telefono) y su identificador id_support.

<img width="916" height="365" alt="image" src="https://github.com/user-attachments/assets/d5a38526-8d38-4d2e-a370-f2b6b7f6fa45" />


**Relaciones:**

- **Usuario-Soporte:** Relación en la que ningún o muchos usuarios pueden contactar con el soporte, a la vez que un usuario de soporte puede responder y tratar con uno o muchos usuarios, llegando a la cardinalidad de (N:M) y así dando fruto a atributos de la relación como la consulta en sí, el estado y la fecha de la consulta.

- **Usuario-Usuario:** Relación en la que un usuario puede interactuar con muchos usuarios (mostrando interés) al igual que otro usuario puede interactuar con muchos otros usuarios, llegando a la cardinalidad de (N:M) con atributos de la relación como el estado y la fecha de una interacción.

### 3.2 Diagrama UML

En el diagrama UML ya podemos observar el resto de entidades que provienen de las relaciones vistas en el Entidad/Relación, transformadas en clases que forman el modelo de datos de Knowya:

**Clases:**

- **Usuario:** Usuario con atributos idUser, userName, email, descripcion y password.
- **Soporte:** Usuario de soporte con atributos idSupport, nombre, email y telefono.
- **ConsultaSoporte:** Clase intermedia que proviene de la relación muchos a muchos de Usuario y Soporte, con atributos idConsulta, asunto, descripcion, estado y fecha_consulta.
- **Interaccion:** Clase que representa una interacción de un usuario a otro (sale de la relación muchos a muchos), con atributos idInteraccion, estado y fechaInteraccion.
- **Chat:** Clase representante de un chat entre usuarios (sale de la relación), con atributos idChat y activo. La clase tiene una dependencia con Interaccion donde si una de las 2 interacciones que definen un chat se encuentran en estado retirado, el chat estará en estado inactivo.
- **Mensaje:** Clase que compone a Chat con atributos idMensaje, contenido y fechaEnvio, si no existe Chat no puede existir Mensaje.

<img width="677" height="572" alt="image" src="https://github.com/user-attachments/assets/af1f9dc7-b1b6-4e81-9250-37443bc5dc23" />


**Relaciones:**

- **Usuario-Soporte:** Relación en la que ningún o muchos usuarios pueden contactar con el soporte, a la vez que un usuario de soporte puede responder y tratar con uno o muchos usuarios, llegando a la cardinalidad de (N:M) y así dando fruto a atributos de la relación como el asunto y la descripcion de esta, el estado y la fecha de la consulta.

- **Usuario-Usuario:** Relación en la que un usuario puede interactuar con muchos usuarios (mostrando interés) al igual que otro usuario puede interactuar con muchos otros usuarios, llegando a la cardinalidad de (N:M) con atributos de la relación como el estado y la fecha de una interacción.

- **Chat-Mensaje:** Relación que demuestra la composición de un chat por mensaje, en la que un chat puede estar compuesto por muchos mensajes pero esos mensajes pertenecen a ese chat, llegando a la cardinalidad de (1:N).

### 3.3 Modelo relacional

En el diagrama relacional podemos ver las tablas que se crearán en la base de datos, con todas sus columnas que guardaran el tipo de dato establecido, además de su necesidad al añadir un registro, como claves primarias y foráneas o atributos que no pueden ser nulos, los nombres de las columnas se mantienen exactamente igual en la base de datos:

**Tablas:**

- **Usuario:** Describe a un usuario, con las columnas definiendo su clave primaria y atributos con sus restricciones de nulidad como es el ejemplo de username, email y password.
- **Interaccion:** Describe una interacción entre usuarios, con las claves foráneas que hacen referencia a el usuario que realizó la interacción y el usuario al cual está dirigida.
- **Chat:** Describe un chat entre usuarios, con sus claves foráneas haciendo referencia a cada usuario que forma parte de dicho chat.
- **ConsultaSoporte:** Describe el flujo entre usuarios y el soporte, teniendo las claves foráneas que hacen referencia tanto al usuario como al soporte.
- **Soporte:** Define a un usuario de Soporte con sus columnas establecidas y sus restricciones de nulidad.
- **Mensaje:** Muestra la relación de datos que se guardan sobre el mensaje, con las claves foráneas siendo el identificador del usuario que mandó el mensaje y el identificador del chat al que pertenece ese mensaje.

<img width="936" height="488" alt="image" src="https://github.com/user-attachments/assets/40bec9b5-8aa4-4d40-9a25-87154e31695a" />


## 4. ORM

El modelo ORM está compuesto por seis entidades:

| Entidad | Tabla asociada | Descripción |
|---|---|---|
| Usuario | `usuario` | Almacena la información de los usuarios registrados. |
| Soporte | `soporte` | Almacena los datos de los gestores de soporte. |
| Interaccion | `interaccion` | Registra las interacciones entre dos usuarios. |
| Chat | `chat` | Representa las conversaciones entre dos usuarios. |
| Mensaje | `mensaje` | Almacena los mensajes enviados dentro de los chats. |
| ConsultaSoporte | `consulta_soporte` | Registra las consultas realizadas por los usuarios al soporte. |

Todas estas entidades usan `@Entity` y `@Table` para indicar su tabla correspondiente y el que es una Entidad persistente, añadido a esto, todos los Ids usan un autoincrementado mediante `@GeneratedValue(strategy = GenerationType.IDENTITY)`.

**Relaciones:**

- **Usuario - Interaccion:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Un usuario puede realizar múltiples interacciones y también recibirlas de otros usuarios. Cada interacción identifica al usuario que la origina y al usuario destinatario.
- **Usuario - Chat:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Un usuario puede participar en distintos chats, ocupando el papel de usuario 1 o usuario 2.
- **Chat - Mensaje:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Un chat puede contener múltiples mensajes, mientras que cada mensaje pertenece a un único chat.
- **Usuario - Mensaje:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Cada usuario puede enviar múltiples mensajes y cada mensaje identifica a su remitente.
- **Usuario - ConsultaSoporte:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Un usuario puede realizar varias consultas de soporte.
- **Soporte - ConsultaSoporte:** relación de uno a muchos (`@OneToMany` / `@ManyToOne`). Un gestor de soporte puede estar asociado a distintas consultas.

## 5. Reglas de negocio

Tras ver las entidades y sus atributos, las relaciones, reglas y restricciones establecidas según el negocio propuesto son las siguientes:

- Un usuario puede mostrar interés en otro usuario, ese interés se mantendrá registrado y en el caso de quitar el interés cambiará el estado de esta a retirada, no podrá mostrar interés otra vez en ese usuario a no ser que la esa interacción esté en estado retirado; además de no poder mostrar interés en sí mismo.
- Cuando dos usuarios coinciden y existe un interés activo entre ellos, se creará un chat entre esos dos usuarios, que estará activo, pudiendo mandar mensajes, en el momento que uno de los usuarios de ese chat retire su interés el chat pasará a estar en estado inactivo, en el cual se puede entrar y mirar mensajes pero no mandar nuevos.
- Los registros como chats, mensajes y demás información de un usuario se borrará en el caso de que el usuario decida eliminar su cuenta.

## 6. Tecnologías, requisitos, configuración y ejecución

Las tecnologías usadas para realizar esta parte del proyecto de Knowya han sido, Xampp Mysql potenciado por MariaDB para la base de datos, Spring Boot (4.1.2), Spring Data JPA e Hibernate para la creación del ORM backend en general, teniendo como IDE el IntellIJ idea, lenguaje principal java 21 con Maven y las dependencias, como Spring Security, Jakarta Validation, MariaDB JDBC.

## 7. Manual de instalación

[Descargar manual de instalación](knowya/documentation/Manual%20de%20instalaci%C3%B3n%20-%20Knowya.pdf?raw=1)

## 8. Manual de usuario

[Descargar manual de usuario](knowya/documentation/Manual%20de%20usuario%20-%20Knowya.pdf?raw=1)