"""Genera makuchi_tidb.sql (estructura + datos de prueba) para TiDB Cloud Starter a partir de los scripts MySQL.

Cambios: la intercalación utf8mb4_spanish_ci se reemplaza por utf8mb4_0900_ai_ci (TiDB no la tiene) y cada
tabla usa AUTO_ID_CACHE=1 para que los id se asignen en orden 1, 2, 3, como en MySQL.
Uso: python3 base-datos/nube/generar_tidb.py
"""
from pathlib import Path

base = Path(__file__).resolve().parent.parent
estructura = (base / "01_estructura.sql").read_text(encoding="utf-8")
datos = (base / "03_datos_prueba.sql").read_text(encoding="utf-8")

estructura = estructura.replace("utf8mb4_spanish_ci", "utf8mb4_0900_ai_ci")
estructura = estructura.replace(") ENGINE=InnoDB;", ") ENGINE=InnoDB AUTO_ID_CACHE=1;")

encabezado = ("-- makuchi_tidb.sql – Base de datos de MAKUCHI para TiDB Cloud Starter (compatible con MySQL).\n"
              "-- Archivo generado con generar_tidb.py; no lo edite a mano.\n\n")
(base / "nube" / "makuchi_tidb.sql").write_text(encabezado + estructura + "\n" + datos, encoding="utf-8")
print("makuchi_tidb.sql generado")
