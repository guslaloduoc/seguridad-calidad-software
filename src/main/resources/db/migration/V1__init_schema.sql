-- V1: Initial Schema Creation for Recetas App
-- Creates the dificultad ENUM type and receta table

-- Create dificultad ENUM type if it doesn't exist
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'dificultad') THEN
    CREATE TYPE dificultad AS ENUM ('FACIL','MEDIA','DIFICIL');
  END IF;
END $$;

-- Create receta table
CREATE TABLE IF NOT EXISTS receta (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  tipo VARCHAR(60) NOT NULL,
  ingredientes TEXT NOT NULL,
  pais VARCHAR(60) NOT NULL,
  dificultad dificultad NOT NULL,
  tiempo_min INT NOT NULL CHECK (tiempo_min > 0),
  popular BOOLEAN NOT NULL DEFAULT FALSE,
  fecha_publicacion DATE NOT NULL,
  imagen_url VARCHAR(255),
  CONSTRAINT receta_nombre_check CHECK (LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT receta_tipo_check CHECK (LENGTH(TRIM(tipo)) > 0)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_receta_popular ON receta(popular);
CREATE INDEX IF NOT EXISTS idx_receta_nombre ON receta(LOWER(nombre));
CREATE INDEX IF NOT EXISTS idx_receta_tipo ON receta(tipo);
CREATE INDEX IF NOT EXISTS idx_receta_pais ON receta(pais);
CREATE INDEX IF NOT EXISTS idx_receta_fecha_publicacion ON receta(fecha_publicacion DESC);

-- Add comments for documentation
COMMENT ON TABLE receta IS 'Tabla principal de recetas con información detallada';
COMMENT ON COLUMN receta.nombre IS 'Nombre de la receta';
COMMENT ON COLUMN receta.tipo IS 'Tipo de comida (ej: Postre, Plato Principal, Entrada)';
COMMENT ON COLUMN receta.ingredientes IS 'Lista de ingredientes necesarios';
COMMENT ON COLUMN receta.pais IS 'País de origen de la receta';
COMMENT ON COLUMN receta.dificultad IS 'Nivel de dificultad: FACIL, MEDIA o DIFICIL';
COMMENT ON COLUMN receta.tiempo_min IS 'Tiempo de preparación en minutos';
COMMENT ON COLUMN receta.popular IS 'Indica si la receta es popular (destacada)';
COMMENT ON COLUMN receta.fecha_publicacion IS 'Fecha de publicación de la receta';
COMMENT ON COLUMN receta.imagen_url IS 'URL de la imagen representativa';
