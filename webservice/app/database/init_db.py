import os
import sqlite3
from flask import current_app


def init_db():
    connection = sqlite3.connect(current_app.config["DATABASE"])
    schema_path = os.path.join(os.path.dirname(__file__), "schema.sql")

    with open(schema_path, encoding="utf-8") as file:
        connection.executescript(file.read())

    connection.close()