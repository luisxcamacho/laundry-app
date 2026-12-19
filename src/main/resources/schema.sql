PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS cliente (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre    TEXT NOT NULL,
    telefono  TEXT,
    direccion TEXT,
    colonia   TEXT
);

CREATE TABLE IF NOT EXISTS servicio (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre         TEXT NOT NULL,
    unidad         TEXT NOT NULL, -- 'kg' o 'pz'
    precio_default REAL NOT NULL
);

CREATE TABLE IF NOT EXISTS nota (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    folio                   TEXT NOT NULL, -- NO es UNIQUE porque los blocks se reciclan (A-1..Z-100)
    cliente_id              INTEGER NOT NULL,
    fecha_recepcion         TEXT NOT NULL, -- 'YYYY-MM-DD HH:MM'
    fecha_entrega_prometida TEXT NOT NULL, -- 'YYYY-MM-DD HH:MM'
    fecha_entrega_real      TEXT,          -- NULL mientras esté PENDIENTE
    estado                  TEXT NOT NULL CHECK (estado IN ('PENDIENTE', 'ENTREGADA')),
    total                   REAL NOT NULL,
    a_cuenta                REAL NOT NULL DEFAULT 0,
    resta                   REAL NOT NULL,
    atendio                 TEXT,
    observaciones           TEXT,          -- detergente, suavizante, prendas que destiñen, etc.
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

CREATE TABLE IF NOT EXISTS detalle_nota (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    nota_id         INTEGER NOT NULL,
    concepto        TEXT NOT NULL, -- texto libre/copiado para no alterar notas viejas si cambia el precio
    cantidad        REAL NOT NULL, -- acepta decimales (ej. 4.125 kg)
    precio_unitario REAL NOT NULL,
    subtotal        REAL NOT NULL,
    FOREIGN KEY (nota_id) REFERENCES nota(id) ON DELETE CASCADE
);

-- Índices ligeros para que las búsquedas en el Atom D425 sean instantáneas
CREATE INDEX IF NOT EXISTS idx_nota_folio ON nota(folio);
CREATE INDEX IF NOT EXISTS idx_nota_estado ON nota(estado);
CREATE INDEX IF NOT EXISTS idx_cliente_nombre ON cliente(nombre);

-- Catálogo inicial de prueba (ajusta los precios reales después)
INSERT INTO servicio (nombre, unidad, precio_default) VALUES
    ('Lavado', 'kg', 18.00),
    ('Planchado', 'pz', 12.00),
    ('Edredón', 'pz', 80.00),
    ('Cobija', 'pz', 60.00),
    ('Tenis', 'par', 50.00);