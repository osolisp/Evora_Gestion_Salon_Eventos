/*
  Base de datos de Evora (salon de eventos)
  Ojo: borra la base evora si ya existe
*/
set names utf8mb4;
drop database if exists evora;
drop user if exists usuario_evora;
drop user if exists usuario_reportes;

CREATE database evora
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

create user 'usuario_evora'@'%' identified by 'Usuar1o_Evora.';
create user 'usuario_reportes'@'%' identified by 'Usuar1o_Reportes.';

grant select, insert, update, delete on evora.* to 'usuario_evora'@'%';
grant select on evora.* to 'usuario_reportes'@'%';
flush privileges;

use evora;

-- Tablas

-- Datos generales del salon
CREATE TABLE constante (
  id_constante INT NOT NULL AUTO_INCREMENT,
  atributo VARCHAR(50) NOT NULL,
  valor VARCHAR(1000) NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_constante),
  UNIQUE (atributo))
  ENGINE = InnoDB;

create table rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  rol varchar(25) NOT NULL unique,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  primary key (id_rol))
  ENGINE = InnoDB;

CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  correo VARCHAR(75) NOT NULL UNIQUE,
  password varchar(255) NOT NULL,
  nombre VARCHAR(40) NOT NULL,
  apellidos VARCHAR(60) NOT NULL,
  telefono VARCHAR(25) NULL,
  ruta_imagen varchar(1024),
  activo boolean NOT NULL DEFAULT TRUE,
  -- para activar la cuenta o cambiar la contrasena
  token VARCHAR(64) NULL,
  token_expira DATETIME NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario),
  index ndx_usuario_token (token))
  ENGINE = InnoDB;

create table usuario_rol (
  id_usuario int not null,
  id_rol INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario, id_rol),
  foreign key fk_usuarioRol_usuario (id_usuario) references usuario(id_usuario),
  foreign key fk_usuarioRol_rol (id_rol) references rol(id_rol))
  ENGINE = InnoDB;

-- Rutas del sitio y que rol puede entrar a cada una
CREATE TABLE ruta (
  id_ruta INT AUTO_INCREMENT NOT NULL,
  ruta VARCHAR(255) NOT NULL,
  id_rol INT NULL,
  requiere_rol boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_ruta),
  CHECK ((requiere_rol = TRUE AND id_rol IS NOT NULL) OR (requiere_rol = FALSE AND id_rol IS NULL)),
  foreign key fk_ruta_rol (id_rol) references rol(id_rol))
  ENGINE = InnoDB;

-- Servicios
create table servicio (
  id_servicio INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  descripcion text,
  precio decimal(12,2) NOT NULL CHECK (precio >= 0),
  ruta_imagen varchar(1024),
  activo boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_servicio),
  unique (nombre))
  ENGINE = InnoDB;

-- Paquetes
create table paquete (
  id_paquete INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  descripcion text,
  precio decimal(12,2) NOT NULL CHECK (precio >= 0),
  ruta_imagen varchar(1024),
  activo boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_paquete),
  unique (nombre))
  ENGINE = InnoDB;

create table paquete_servicio (
  id_paquete INT NOT NULL,
  id_servicio INT NOT NULL,
  PRIMARY KEY (id_paquete, id_servicio),
  foreign key fk_ps_paquete (id_paquete) references paquete(id_paquete),
  foreign key fk_ps_servicio (id_servicio) references servicio(id_servicio))
  ENGINE = InnoDB;

-- Reservaciones
create table reservacion (
  id_reservacion INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  id_paquete INT NULL,
  fecha_evento DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  tipo_evento VARCHAR(20) NOT NULL CHECK (tipo_evento IN ('BODA','GRADUACION','CUMPLEANOS','CORPORATIVO','OTRO')),
  cantidad_invitados INT UNSIGNED NOT NULL CHECK (cantidad_invitados > 0),
  observaciones text,
  total DECIMAL(12,2) NOT NULL CHECK (total >= 0),
  estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','CONFIRMADA','COMPLETADA','CANCELADA')),
  -- para que no haya dos eventos el mismo dia
  fecha_ocupada DATE GENERATED ALWAYS AS
    (CASE WHEN estado IN ('PENDIENTE','CONFIRMADA','COMPLETADA') THEN fecha_evento ELSE NULL END) STORED,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_reservacion),
  UNIQUE KEY uk_reservacion_fecha_ocupada (fecha_ocupada),
  index ndx_reservacion_usuario (id_usuario),
  index ndx_reservacion_fecha (fecha_evento),
  CHECK (hora_fin > hora_inicio),
  foreign key fk_reservacion_usuario (id_usuario) references usuario(id_usuario),
  foreign key fk_reservacion_paquete (id_paquete) references paquete(id_paquete))
  ENGINE = InnoDB;

-- Servicios extra de cada reservacion
create table reservacion_servicio (
  id_reservacion INT NOT NULL,
  id_servicio INT NOT NULL,
  PRIMARY KEY (id_reservacion, id_servicio),
  foreign key fk_rs_reservacion (id_reservacion) references reservacion(id_reservacion),
  foreign key fk_rs_servicio (id_servicio) references servicio(id_servicio))
  ENGINE = InnoDB;

create table pago (
  id_pago INT NOT NULL AUTO_INCREMENT,
  id_reservacion INT NOT NULL,
  monto DECIMAL(12,2) NOT NULL CHECK (monto > 0),
  fecha_pago DATE NOT NULL,
  metodo VARCHAR(15) NOT NULL CHECK (metodo IN ('EFECTIVO','TRANSFERENCIA','TARJETA')),
  referencia VARCHAR(100),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_pago),
  index ndx_pago_reservacion (id_reservacion),
  foreign key fk_pago_reservacion (id_reservacion) references reservacion(id_reservacion))
  ENGINE = InnoDB;

create table cotizacion (
  id_cotizacion INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  id_paquete INT NULL,
  fecha_evento DATE NOT NULL,
  tipo_evento VARCHAR(20) NOT NULL CHECK (tipo_evento IN ('BODA','GRADUACION','CUMPLEANOS','CORPORATIVO','OTRO')),
  cantidad_invitados INT UNSIGNED NOT NULL CHECK (cantidad_invitados > 0),
  observaciones text,
  precio DECIMAL(12,2) NOT NULL CHECK (precio >= 0),
  respuesta text,
  estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','RESPONDIDA')),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_cotizacion),
  index ndx_cotizacion_usuario (id_usuario),
  foreign key fk_cotizacion_usuario (id_usuario) references usuario(id_usuario),
  foreign key fk_cotizacion_paquete (id_paquete) references paquete(id_paquete))
  ENGINE = InnoDB;

create table cotizacion_servicio (
  id_cotizacion INT NOT NULL,
  id_servicio INT NOT NULL,
  PRIMARY KEY (id_cotizacion, id_servicio),
  foreign key fk_cs_cotizacion (id_cotizacion) references cotizacion(id_cotizacion),
  foreign key fk_cs_servicio (id_servicio) references servicio(id_servicio))
  ENGINE = InnoDB;

-- Datos de ejemplo

insert into rol (rol) values ('ADMIN'), ('ENCARGADO'), ('CLIENTE');

-- Usuarios de prueba
--   admin@evora.com      Admin123!
--   encargado@evora.com  Encargado123!
--   cliente@evora.com, laura@evora.com, diego@evora.com   Cliente123!
INSERT INTO usuario (id_usuario, correo, password, nombre, apellidos, telefono) VALUES
(1, 'admin@evora.com',     '$2a$10$fhYFm.QcIarEKt4JGwLeUOPA6h5yIfu/gUaD2BN9XYK9f1Eu8Qkei', 'Andrea',  'Vargas Solano', '8888-0001'),
(2, 'encargado@evora.com', '$2a$10$/ANd6WAVrb9Za9ySbOJaIeWCmtiZDlqpPiGwrRfkXaU3KCcQn4FY6', 'Mariana', 'Rojas Cordero', '8888-0002'),
(3, 'cliente@evora.com',   '$2a$10$dc0ScNJr9K5jcWZyOjsVkODvDas3MO/YRxktvp0vL/mxtaQ9LOXeS', 'Carlos',  'Mora Jiménez',  '8888-0003'),
(4, 'laura@evora.com',     '$2a$10$dc0ScNJr9K5jcWZyOjsVkODvDas3MO/YRxktvp0vL/mxtaQ9LOXeS', 'Laura',   'Chaves Ureña',  '8888-0004'),
(5, 'diego@evora.com',     '$2a$10$dc0ScNJr9K5jcWZyOjsVkODvDas3MO/YRxktvp0vL/mxtaQ9LOXeS', 'Diego',   'Salas Araya',   '8888-0005');

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u
 JOIN rol r ON r.rol = CASE u.id_usuario WHEN 1 THEN 'ADMIN' WHEN 2 THEN 'ENCARGADO' ELSE 'CLIENTE' END;

INSERT INTO constante (atributo, valor) VALUES
('salon.nombre', 'Salón Évora'),
('salon.descripcion', 'Évora es un salón de eventos elegante y versátil, ideal para bodas, graduaciones, cumpleaños y reuniones corporativas. Cuenta con áreas amplias, iluminación ajustable y atención personalizada de principio a fin.'),
('salon.ubicacion', 'San Pedro de Montes de Oca, San José, Costa Rica'),
('salon.capacidad', '300'),
('salon.caracteristicas', 'Aire acondicionado;Parqueo para 120 vehículos;Cocina industrial;Pista de baile;Terraza al aire libre;Acceso para personas con discapacidad;Planta eléctrica de respaldo'),
('salon.horario', 'Lunes a domingo, de 8:00 a.m. a 2:00 a.m.'),
('salon.telefono', '2222-0000'),
('salon.correo', 'info@evora.cr'),
('salon.precio_base', '250000'),
('app.url', 'http://localhost:8080');

INSERT INTO servicio (nombre, descripcion, precio, ruta_imagen, activo) VALUES
('Mobiliario básico', 'Mesas redondas, sillas tiffany y mantelería blanca para todos los invitados.', 120000, null, true),
('Alimentación (buffet)', 'Buffet de tres tiempos con bebidas no alcohólicas durante el evento.', 450000, null, true),
('Decoración floral', 'Centros de mesa, arco floral y ambientación de entrada.', 180000, null, true),
('Sonido y DJ', 'Equipo de sonido profesional, DJ y luces para pista de baile.', 150000, null, true),
('Fotografía y video', 'Cobertura fotográfica y video resumen del evento.', 220000, null, true),
('Barra de cócteles', 'Barra libre de cócteles con dos bartenders por cuatro horas.', 200000, null, true),
('Coordinación del evento', 'Coordinadora de eventos presente durante el montaje y todo el evento.', 90000, null, true),
('Servicio de valet parking', 'Servicio de parqueo asistido.', 60000, null, false);

INSERT INTO paquete (nombre, descripcion, precio, ruta_imagen, activo) VALUES
('Paquete Esencial', 'Ideal para celebraciones íntimas: mobiliario completo y coordinación del evento.', 190000, null, true),
('Paquete Celebración', 'Lo necesario para una fiesta completa: mobiliario, alimentación y sonido con DJ.', 650000, null, true),
('Paquete Gala Évora', 'La experiencia completa para bodas y eventos de gala: mobiliario, buffet, decoración floral, sonido, fotografía y coordinación.', 1050000, null, true);

INSERT INTO paquete_servicio (id_paquete, id_servicio) VALUES
(1,1),(1,7),
(2,1),(2,2),(2,4),
(3,1),(3,2),(3,3),(3,4),(3,5),(3,7);

-- Rutas publicas
INSERT INTO ruta (ruta, id_rol, requiere_rol) VALUES
('/', NULL, false), ('/index', NULL, false), ('/salon', NULL, false), ('/paquetes', NULL, false),
('/calendario', NULL, false), ('/registro/**', NULL, false), ('/errores/**', NULL, false), ('/imagenes/**', NULL, false);

-- Admin
INSERT INTO ruta (ruta, id_rol, requiere_rol)
SELECT r.ruta, ro.id_rol, true FROM
 (SELECT '/servicio/**' ruta UNION SELECT '/paquete/**' UNION SELECT '/usuario/**' UNION SELECT '/constante/**') r
 JOIN rol ro ON ro.rol = 'ADMIN';

-- Admin y encargado
INSERT INTO ruta (ruta, id_rol, requiere_rol)
SELECT r.ruta, ro.id_rol, true FROM
 (SELECT '/reservacion/calendario' ruta UNION SELECT '/reservacion/listado' UNION SELECT '/reservacion/confirmar'
  UNION SELECT '/reservacion/estado' UNION SELECT '/reservacion/actualizar' UNION SELECT '/reservacion/consultas/**'
  UNION SELECT '/pago/**' UNION SELECT '/cotizacion/listado' UNION SELECT '/cotizacion/responder' UNION SELECT '/reportes/**') r
 JOIN rol ro ON ro.rol IN ('ADMIN', 'ENCARGADO');

-- Cliente
INSERT INTO ruta (ruta, id_rol, requiere_rol)
SELECT r.ruta, ro.id_rol, true FROM
 (SELECT '/cotizacion/nueva' ruta UNION SELECT '/cotizacion/guardar' UNION SELECT '/cotizacion/mis'
  UNION SELECT '/reservacion/nueva' UNION SELECT '/reservacion/solicitar' UNION SELECT '/reservacion/mis'
  UNION SELECT '/reservacion/cancelar') r
 JOIN rol ro ON ro.rol = 'CLIENTE';

-- Las otras rutas solo piden iniciar sesion

-- Reservaciones, pagos y cotizaciones de prueba
-- Las fechas salen a partir de hoy

INSERT INTO reservacion (id_reservacion, id_usuario, id_paquete, fecha_evento, hora_inicio, hora_fin,
  tipo_evento, cantidad_invitados, observaciones, total, estado) VALUES
(1, 3, 3,    CURDATE() - INTERVAL 60 DAY,  '15:00', '23:00', 'BODA',        180, 'Ceremonia en la terraza.', 1500000, 'COMPLETADA'),
(2, 4, 2,    CURDATE() - INTERVAL 20 DAY,  '14:00', '20:00', 'CUMPLEANOS',   90, null,                        900000, 'COMPLETADA'),
(3, 3, 1,    CURDATE() + INTERVAL 15 DAY,  '09:00', '16:00', 'CORPORATIVO',  60, 'Se requiere proyector.',    590000, 'CONFIRMADA'),
(4, 5, 3,    CURDATE() + INTERVAL 45 DAY,  '16:00', '23:30', 'BODA',        220, null,                       1300000, 'CONFIRMADA'),
(5, 4, null, CURDATE() + INTERVAL 70 DAY,  '17:00', '22:00', 'GRADUACION',  120, null,                        520000, 'PENDIENTE'),
(6, 5, 2,    CURDATE() + INTERVAL 100 DAY, '18:00', '23:00', 'OTRO',         80, 'Aniversario de bodas.',    1080000, 'PENDIENTE'),
(7, 3, 2,    CURDATE() + INTERVAL 30 DAY,  '13:00', '19:00', 'CUMPLEANOS',  100, 'Cancelada por el cliente.', 900000, 'CANCELADA');

INSERT INTO reservacion_servicio (id_reservacion, id_servicio) VALUES
(1,6), (3,4), (5,1), (5,4), (6,3);

INSERT INTO pago (id_reservacion, monto, fecha_pago, metodo, referencia) VALUES
(1,  600000, CURDATE() - INTERVAL 90 DAY, 'TRANSFERENCIA', 'TRF-0001'),
(1,  900000, CURDATE() - INTERVAL 62 DAY, 'TARJETA',       'VCH-0002'),
(2,  400000, CURDATE() - INTERVAL 40 DAY, 'EFECTIVO',      null),
(2,  500000, CURDATE() - INTERVAL 21 DAY, 'TRANSFERENCIA', 'TRF-0003'),
(3,  300000, CURDATE() - INTERVAL 5 DAY,  'TARJETA',       'VCH-0004'),
(4,  650000, CURDATE() - INTERVAL 2 DAY,  'TRANSFERENCIA', 'TRF-0005');

INSERT INTO cotizacion (id_cotizacion, id_usuario, id_paquete, fecha_evento, tipo_evento,
  cantidad_invitados, observaciones, precio, respuesta, estado) VALUES
(1, 3, 2,    CURDATE() + INTERVAL 120 DAY, 'CUMPLEANOS',  70, 'Fiesta de 50 anos.',  900000, null, 'PENDIENTE'),
(2, 4, 3,    CURDATE() + INTERVAL 150 DAY, 'BODA',       200, null,                 1450000, 'Le ofrecemos un descuento en la barra de cocteles.', 'RESPONDIDA'),
(3, 5, null, CURDATE() + INTERVAL 90 DAY,  'CORPORATIVO', 50, 'Solo alimentacion.',  700000, null, 'PENDIENTE');

INSERT INTO cotizacion_servicio (id_cotizacion, id_servicio) VALUES
(2,6), (3,2);
