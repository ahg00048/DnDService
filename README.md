### autor:
##### ahg00048@red.ujaen.es

---

## BACK-END

Es una aplicación creada siguiendo el patrón de microservicios y presenta las siguientes funcionalidades:

- Almacenamiento y gestión de usuarios.

- Almacenamiento y gestion de imagenes.

- Almacenamiento y gestión de fichas de personajes del juego de rol DnD.

- Logíca de salas y tablero de juego para el juego de rol DnD, y la persistencia de dichos tableros.

Se ha utilizado como framework de seguridad OAuth 2.0 y tomado como principio el de confianza cero (zero trust). 

### api-gateway

Servicio que funciona como pilar central de comunicación con los clientes, esta creado con un paradigma reactivo y cumple multiples funciones.

- Limita el número de peticiones por IP utilizando un algorítmo de *buckets*, hace uso de Redis para almacenar dicha información.

- Enruta las peticiones a los microservicios especificados, haciendo uso un distribuidor de carga, para enrutar a aquellas instancias de microservicios con menor carga de trabajo.

- Utiliza OAuth 2.0 combinado con OpenID para la autenticación y autorización, siendo keycloak el provedor de identidad y servidor de autorización. la api-gateway funciona como cliente OAuth, mientras que los microservicios cumplen el rol de servidores de recursos. Por ello, cuando se realiza una petición a la api, la gateway redirige al usuario al servidor de autorización (keycloak en este caso), una vez autorizado se envia un codigo al cliente OAuth (api-gateway), con el que obtener tokens de accessos (en forma de JWT) para acceder a los servidores de recursos de manera segura (los microservicios, los cuales necesitan un JWT valido para acceder a sus APIs).  

- Utiliza un relay para cambiar la cookie de sesión por el token de acceso, mencionado en la sección anterior, antes de enrutar la petición a los microservicios inferiores.

### registry-service

Servicio encargado del registro del todos los microservicios de la aplicación para hacerlos visibles entre sí, y así facilitar su comunicación.

### microservice-user

Microservicio encargado de la eliminación y muestra de cuentas de usuario, solo tiene proposito administrativo, hace uso del broker de mensajería RabbitMQ para informar al resto de microservicios cuando un usuario ha sido eliminado, para así borrar el resto de entidades de otros dominios que esten relacionadas con el usuario eliminado.

No hace uso de ninguna base de datos, ya que los usuarios son gestionados por keycloak, el provedor de identidad autoalojado que se ha utilizado para la applicación, por ende, solo se ha utilizado un cliente rest para hacer llamadas a la ADMIN Rest API de este servicio.

### microservice-lobby

Microservicio encargado de la gestión de salas de juego para los jugadores y del almacenamiento y persistencia de los tableros. Al igual que el anterior, hace uso de RabbitMQ como cola de mensajeria para la eliminación de los tableros de aquellos usuarios que han sido borrados del sistema, o para desasignarlos de salas en funcionamiento.

Utiliza mongoDB y Redis para la persistencia. 

MongoDB es utilizado para el almacenamiento de los tableros que, debido a las características de esta entidad, es más sencilla de mapear y manejar en un DBMS no relacional. 

Redis, un DBMS basado solo en memoria, ha sido usado para la gestión de las salas de juego por tener menor latencia que las bases de datos tradicionales basadas en disco, a su vez, también ha sido utilizada para el uso de bloqueos o *locks* distribuidos, ya que al tener como consideración el uso de multiples instancias del mísmo tipo de microservicio y el número de acciones que comparten dichas salas por multiples clientes de manera concurrente, es necesario el manejo de dicha logíca protegiendola de problemas de concurrencia. 

En este microservicio se ha utilizado una estrategía de bloque pesimista, utilizando bloqueos distribuidos a través de Redis como se ha mencionado.

Para la comunicación con los clientes, hay una API Rest para la persistencia de los tableros, y la creación, conexión y desconexión de las salas. Mientras que para las operaciones que se pueden hacer dentro de las salas, como mover, añadir, eliminar, seleccionar ficha, así también como para recibir una actualización a tiempo real del estado de la sala, se hace uso de websockets utilizando el protocolo STOMP por encíma, en la que los clientes pueden mandar comandos para modificar el estado de la sala.

### microservice-image

Microservicio encargado del almacenamiento y obtención de las imagenes de los usuarios. Al igual que los anteriores hace uso de RabbitMQ como cola de mensajeria para la eliminación de las imagenes de aquellos usuarios que han sido borrados del sistema, o para informar al resto de microservicios de la eliminación de una imagen a través de la cola de mensajería.

Utiliza mongoDB y MinIO para almacenar las imagenes de los usuarios, en mongoDB solo se almacenan metadatos como el id, ruta y el id de usario de la imagen, mientras que en MinIO (un software de terceros autoalojado que permite el almacen de objetos como imagenes, y perfectamente compatible con AWS S3) se encarga de almacenar la imagen en sí.

En este microservicio se ha utilizado una estrategía de bloqueo pesimísta, utilizando bloqueos distribuidos a través de Redis, por la importancia de las operaciones de escritura y lectura de las imagenes, al haber sido delegadas al servicio externo de MinIO.

### microservice-characterSheet

Microservicio encargado del almacenamiento y obtención de las fichas de personaje de los usuarios. Al igual que los anteriores hace uso de RabbitMQ como cola de mensajeria para la eliminación de las fichas de aquellos usuarios que han sido borrados del sistema, o para desasignar aquellas imagenes que hayan sido borradas.

Utiliza mongoDB como DBMS por la facilidad que tiene para mapear este tipo de entidad compleja, su poca complicación en etapas de desarrollo, y por la falta de relaciones que tiene, ya que este domínio solo presenta esta sola entidad.

En este microservicio se ha utilizado una estrategía de bloqueo optimísta para evitar problemas de concurrencia sobre la consistencia de los datos, de ahí que se pueda apreciar un atributo *version* en la entidad.

---

### Contenerización

Con el objeto de poder instalar la aplicación sin necesidad de manejar y manipular las dependencias necesarias de manera mánual, se ha creado un archivo de configuración para docker compose que ofrece la instalación completa de la app a través del siguiente comando (se supone que se encuentra en el directorio raíz del repositorio): 

```
docker compese -f ./backend/entire-config-compose.yml up
```

Como otra también para solo los servicios de terceros en los que depende la aplicación (mongodb, redis, minIO, rabbitMQ, keycloak).

```
docker compese -f ./backend/partial-config-compose.yml up
```

Antes de poder ejecutar estos comandos es necesario la aportación de una licencia gratuita de AiStor MinIO, accesible en su [página](https://www.min.io/pricing) , que tendra que ser colocada en el siguiente directorio **./backend/imageConfigs/minIO**, con el nombre de archivo **minio.license**.

*nota*: Se ha encontrado una falla que todavía no ha podido ser reparada en el contenedor de rabbitMQ, este ocasionalmente puede fallar en la instalación del plugin STOMP, en caso afirmativo reinicie este contenedor en específico (puede comprobarse en los registros del contenedor, o en la propia [interfaz web de rabbitmq](http://localhost:15672/) accesible con el usuario y contraseña *guest*).

---