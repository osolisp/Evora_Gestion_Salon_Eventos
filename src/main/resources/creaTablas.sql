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

-- --- Tablas ---

-- Constantes de la aplicacion (informacion del salon, precio base, capacidad)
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
  activo boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario))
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

-- Servicios complementarios (mobiliario, alimentacion, decoracion, sonido...)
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

-- Paquetes para eventos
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

-- Reservaciones (cada una es un evento). Un salon = un evento por fecha.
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
  -- Fecha "ocupada": solo tiene valor si la reservacion bloquea la fecha. Al ser UNIQUE,
  -- la BD impide dos eventos activos el mismo dia (aun con solicitudes simultaneas).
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

-- Servicios adicionales contratados en la reservacion (ademas de los del paquete)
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

-- --- Datos de ejemplo ---

insert into rol (rol) values ('ADMIN'), ('ENCARGADO'), ('CLIENTE');

-- Los usuarios de demostracion (admin@evora.com, encargado@evora.com, cliente@evora.com)
-- los crea la aplicacion al arrancar (ver DatosDemo.java) para guardar la clave cifrada con BCrypt.

INSERT INTO constante (atributo, valor) VALUES
('salon.nombre', 'Salón Évora'),
('salon.descripcion', 'Évora es un salón de eventos elegante y versátil, ideal para bodas, graduaciones, cumpleaños y reuniones corporativas. Cuenta con áreas amplias, iluminación ajustable y atención personalizada de principio a fin.'),
('salon.ubicacion', 'San Pedro de Montes de Oca, San José, Costa Rica'),
('salon.capacidad', '300'),
('salon.caracteristicas', 'Aire acondicionado;Parqueo para 120 vehículos;Cocina industrial;Pista de baile;Terraza al aire libre;Acceso para personas con discapacidad;Planta eléctrica de respaldo'),
('salon.horario', 'Lunes a domingo, de 8:00 a.m. a 2:00 a.m.'),
('salon.telefono', '2222-0000'),
('salon.correo', 'info@evora.cr'),
('salon.precio_base', '250000');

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
