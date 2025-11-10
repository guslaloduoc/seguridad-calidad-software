# Evidencias OWASP ZAP

Este directorio contiene los reportes generados por OWASP ZAP durante el análisis de seguridad.

## Estructura

```
zap-evidence/
├── README.md (este archivo)
├── zap_recetas.html (reporte de escaneo de /recetas)
└── zap_buscar.html (reporte de escaneo de /buscar)
```

## Generar Reportes

Para generar los reportes de ZAP, ejecuta los siguientes comandos desde el directorio raíz del proyecto:

### Windows

```cmd
docker run --rm -t -u zap -v "%cd%:/zap/wrk" owasp/zap2docker-stable ^
  zap-baseline.py -t http://host.docker.internal:8080/recetas -r zap-evidence/zap_recetas.html

docker run --rm -t -u zap -v "%cd%:/zap/wrk" owasp/zap2docker-stable ^
  zap-baseline.py -t http://host.docker.internal:8080/buscar -r zap-evidence/zap_buscar.html
```

### Linux/Mac

```bash
docker run --rm -t -u zap -v "$PWD:/zap/wrk" owasp/zap2docker-stable \
  zap-baseline.py -t http://host.docker.internal:8080/recetas -r zap-evidence/zap_recetas.html

docker run --rm -t -u zap -v "$PWD:/zap/wrk" owasp/zap2docker-stable \
  zap-baseline.py -t http://host.docker.internal:8080/buscar -r zap-evidence/zap_buscar.html
```

## Interpretación de Resultados

Los reportes HTML generados contienen:

- **Resumen de hallazgos** por nivel de riesgo (Alto, Medio, Bajo, Informativo)
- **Detalles de cada vulnerabilidad** detectada
- **Recomendaciones de mitigación**
- **Referencias a CWE y OWASP**

## Notas

- Asegúrate de que la aplicación esté ejecutándose antes de iniciar el escaneo
- Los escaneos pueden tardar varios minutos
- Para análisis más profundos, considera usar ZAP Full Scan (con autenticación)
